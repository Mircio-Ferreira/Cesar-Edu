import { screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { clienteConsultas } from '../../../d5';
import {
  cursoDisponivelDeExemplo,
  json,
  matriculaDeExemplo,
  pesquisa,
  renderizarAplicacao,
  simularBackend,
} from '../teste/apoio';

const SERVIDOR = { usuario: 'ana', autorizacoes: ['SERVIDOR'] };

describe('Trilhas do servidor', () => {
  beforeEach(() => {
    // O roteador de rotas.tsx é criado na importação e pode ter guardado uma sessão anônima.
    clienteConsultas.clear();
  });

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  function backendComCursos(extra: Record<string, () => Response> = {}) {
    return simularBackend({
      '/backend/autenticacao': () => json(SERVIDOR),
      '/backend/cesaredu/matricula-curso/pesquisa': () =>
        json(
          pesquisa([
            matriculaDeExemplo({ curso: '12', cursoTitulo: 'Licitações', percentualConclusao: 50 }),
            matriculaDeExemplo({
              identificador: '2',
              curso: '13',
              cursoTitulo: 'Ética',
              situacao: 'CONCLUIDA',
              percentualConclusao: 100,
            }),
          ]),
        ),
      '/backend/cesaredu/matricula-curso/disponiveis': () =>
        json(pesquisa([cursoDisponivelDeExemplo()])),
      '/backend/cesaredu/progresso-aula/sequencia': () => json({ dias: 3 }),
      '/backend/cesaredu/outra-trilha': () => json([]),
      '/backend/cesaredu/avaliacao-curso/cursos/12/resumo': () => json({ media: 4.66, total: 3 }),
      '/backend/cesaredu/avaliacao-curso/cursos/13/resumo': () => json({ media: 0, total: 0 }),
      '/backend/cesaredu/avaliacao-curso/cursos/20/resumo': () => json({ media: 0, total: 0 }),
      ...extra,
    });
  }

  it('mostra o mural com o último aviso do gestor de cada trilha', async () => {
    backendComCursos({
      '/backend/cesaredu/minha-trilha': () =>
        json([{ trilha: '4', nome: 'atendimento', gestorNome: 'Marina Souza' }]),
      '/backend/cesaredu/aviso/feed': () =>
        json({
          avisos: [
            {
              identificador: '2',
              trilha: '4',
              gestor: '1',
              conteudo: 'Prazo do Módulo 2 estendido.',
              instante: '2026-10-14T13:30:00Z',
              atualizadoEm: null,
              editado: false,
              gestorNome: 'Marina Souza',
            },
          ],
        }),
    });

    renderizarAplicacao('/aluno/trilhas');

    expect(await screen.findByRole('heading', { name: 'Mural de avisos' })).toBeInTheDocument();
    expect(screen.getByText('Marina Souza')).toBeInTheDocument();
    expect(screen.getByText('Gestor da Trilha')).toBeInTheDocument();
    expect(screen.getByText(/Último aviso em 14\/10\/2026/)).toBeInTheDocument();
    expect(screen.getByRole('link', { name: /Marina Souza/ })).toHaveAttribute(
      'href',
      '/aluno/avisos',
    );
  });

  it('não mostra o mural quando o servidor não tem avisos de trilha', async () => {
    backendComCursos({ '/backend/cesaredu/minha-trilha': () => json([]) });

    renderizarAplicacao('/aluno/trilhas');

    expect(await screen.findByRole('heading', { name: 'Licitações' })).toBeInTheDocument();
    expect(screen.queryByRole('heading', { name: 'Mural de avisos' })).not.toBeInTheDocument();
  });

  it('mostra os cursos com progresso, a sequência de estudo e a nota média', async () => {
    backendComCursos();

    renderizarAplicacao('/aluno/trilhas');

    expect(await screen.findByRole('heading', { name: 'Licitações' })).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: 'Ética' })).toBeInTheDocument();
    expect(screen.getByText('Concluído')).toBeInTheDocument();
    expect(screen.getByText('Em andamento', { selector: '.ce-badge' })).toBeInTheDocument();
    expect(screen.getByText('75%')).toBeInTheDocument();
    expect(screen.getByText('1 de 2 cursos concluídos · 1 em andamento')).toBeInTheDocument();
    expect(await screen.findByLabelText('Nota 4,7 de 5')).toBeInTheDocument();
    expect(screen.queryByLabelText('Nota 0,0 de 5')).not.toBeInTheDocument();
    expect(screen.getByText('3')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: /Licitações/ })).toHaveAttribute(
      'href',
      '/aluno/cursos/12',
    );
  });

  it('lista os cursos disponíveis e matricula o aluno ao iniciar um curso', async () => {
    const fetchSimulado = backendComCursos({
      '/backend/cesaredu/matricula-curso/cursos/20/matricular': () =>
        new Response(null, { status: 200 }),
    });
    const usuario = userEvent.setup();

    const roteador = renderizarAplicacao('/aluno/trilhas');
    await usuario.click(await screen.findByRole('button', { name: /Contratos/ }));

    const modal = screen.getByRole('dialog');
    expect(within(modal).getByText('Sobre contratos administrativos')).toBeInTheDocument();
    await usuario.click(within(modal).getByRole('button', { name: 'Iniciar curso' }));

    await vi.waitFor(() => expect(roteador.state.location.pathname).toBe('/aluno/cursos/20'));
    const chamada = fetchSimulado.mock.calls.find(([caminho]) =>
      caminho.endsWith('/cursos/20/matricular'),
    );
    expect(chamada?.[1]?.method).toBe('POST');
  });

  it('mostra o motivo da recusa e deixa o aluno fechar o modal', async () => {
    backendComCursos({
      '/backend/cesaredu/matricula-curso/cursos/20/matricular': () =>
        json({ mensagem: 'O curso não está publicado' }, 409),
    });
    const usuario = userEvent.setup();

    renderizarAplicacao('/aluno/trilhas');
    await usuario.click(await screen.findByRole('button', { name: /Contratos/ }));
    await usuario.click(
      within(screen.getByRole('dialog')).getByRole('button', { name: 'Iniciar curso' }),
    );

    expect(await screen.findByRole('alert')).toHaveTextContent('O curso não está publicado');
    await usuario.click(within(screen.getByRole('dialog')).getByRole('button', { name: 'Sair' }));
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
  });

  it('avisa quando o aluno ainda não iniciou nenhum curso', async () => {
    backendComCursos({
      '/backend/cesaredu/matricula-curso/pesquisa': () => json(pesquisa([])),
      '/backend/cesaredu/matricula-curso/disponiveis': () => json(pesquisa([])),
    });

    renderizarAplicacao('/aluno/trilhas');

    expect(await screen.findByText('Você ainda não iniciou nenhum curso.')).toBeInTheDocument();
    expect(
      await screen.findByText('Não há outros cursos disponíveis no momento.'),
    ).toBeInTheDocument();
  });

  it('mostra o nome do servidor e a trilha dele na barra lateral, e não o identificador', async () => {
    backendComCursos({
      '/backend/autenticacao': () => json({ usuario: '12', nome: 'Ana Beatriz Lima', autorizacoes: ['SERVIDOR'] }),
      '/backend/cesaredu/minha-trilha': () =>
        json([{ trilha: '4', nome: 'atendimento', gestorNome: 'Marina Souza' }]),
    });

    renderizarAplicacao('/aluno/trilhas');

    expect(await screen.findByText('Ana Beatriz Lima')).toBeInTheDocument();
    expect(await screen.findByText('Servidor · Trilha atendimento')).toBeInTheDocument();
    expect(screen.getByText('AL')).toBeInTheDocument();
    expect(screen.queryByText('12')).not.toBeInTheDocument();
  });

  it('mostra o menu do servidor, sem a barra do restante da aplicação, e permite sair', async () => {
    backendComCursos({ '/backend/sair': () => new Response(null, { status: 204 }) });
    const usuario = userEvent.setup();

    const roteador = renderizarAplicacao('/aluno');

    await vi.waitFor(() => expect(roteador.state.location.pathname).toBe('/aluno/trilhas'));
    expect(await screen.findByRole('link', { name: 'Trilhas' })).toHaveClass('on');
    expect(screen.getByText('Servidor')).toBeInTheDocument();
    expect(document.querySelector('.navbar-brand')).toBeNull();
    await usuario.click(screen.getByRole('button', { name: 'Sair' }));
    await vi.waitFor(() => expect(roteador.state.location.pathname).toBe('/'));
  });

  it('manda quem não é servidor de volta para o início', async () => {
    simularBackend({
      '/backend/autenticacao': () => json({ usuario: 'gestor', autorizacoes: ['GESTOR'] }),
    });

    const roteador = renderizarAplicacao('/aluno/trilhas');

    expect(
      await screen.findByRole('heading', { name: 'Bem-vindo ao Cesaredu' }),
    ).toBeInTheDocument();
    expect(roteador.state.location.pathname).toBe('/inicio');
  });

  it('leva o servidor para a área dele ao entrar', async () => {
    simularBackend({
      '/backend/autenticacao': () => json(SERVIDOR),
      '/backend/cesaredu/matricula-curso/pesquisa': () => json(pesquisa([])),
      '/backend/cesaredu/matricula-curso/disponiveis': () => json(pesquisa([])),
      '/backend/cesaredu/progresso-aula/sequencia': () => json({ dias: 0 }),
      '/backend/cesaredu/outra-trilha': () => json([]),
    });

    const roteador = renderizarAplicacao('/');

    expect(await screen.findByRole('heading', { name: 'Trilhas' })).toBeInTheDocument();
    expect(roteador.state.location.pathname).toBe('/aluno/trilhas');
  });
});
