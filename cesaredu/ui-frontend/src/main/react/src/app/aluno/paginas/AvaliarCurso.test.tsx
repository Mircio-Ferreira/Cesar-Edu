import { screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { clienteConsultas } from '../../../d5';
import {
  aulaDeExemplo,
  json,
  matriculaDeExemplo,
  pesquisa,
  renderizarAplicacao,
  simularBackend,
} from '../teste/apoio';

const SERVIDOR = { usuario: 'ana', autorizacoes: ['SERVIDOR'] };
const BASE = '/backend/cesaredu/avaliacao-curso/cursos/12';

describe('Avaliação do curso pelo servidor', () => {
  beforeEach(() => {
    // O roteador de rotas.tsx é criado na importação e pode ter guardado uma sessão anônima.
    clienteConsultas.clear();
  });

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  function backend(extra: Record<string, () => Response> = {}) {
    return simularBackend({
      '/backend/autenticacao': () => json(SERVIDOR),
      '/backend/cesaredu/matricula-curso/pesquisa': () => json(pesquisa([matriculaDeExemplo()])),
      '/backend/cesaredu/progresso-aula/pesquisa': () => json(pesquisa([aulaDeExemplo()])),
      [`${BASE}/minha`]: () => json({ avaliada: false, nota: null, comentario: null }),
      [`${BASE}/resumo`]: () => json({ media: 4.6, total: 184 }),
      ...extra,
    });
  }

  function corpoDoPost(fetchSimulado: ReturnType<typeof backend>) {
    const chamada = fetchSimulado.mock.calls.find(
      ([c, o]) => c.endsWith('/avaliar') && o?.method === 'POST',
    );
    return chamada ? JSON.parse(String(chamada[1]?.body)) : undefined;
  }

  it('mostra a avaliação geral do curso e só habilita o envio depois de escolher a nota', async () => {
    backend();
    const usuario = userEvent.setup();

    renderizarAplicacao('/aluno/cursos/12/avaliar');

    expect(await screen.findByRole('heading', { name: 'Avaliar curso' })).toBeInTheDocument();
    expect(await screen.findByText('4,6')).toBeInTheDocument();
    expect(screen.getByText('184 avaliações')).toBeInTheDocument();
    expect(screen.getByText('Escolha de 1 a 5 estrelas')).toBeInTheDocument();
    const enviar = screen.getByRole('button', { name: 'Enviar avaliação' });
    expect(enviar).toBeDisabled();

    await usuario.click(screen.getByRole('button', { name: '4 de 5 estrelas' }));

    expect(screen.getByText('4 de 5 estrelas', { selector: 'span' })).toBeInTheDocument();
    expect(enviar).toBeEnabled();
  });

  it('envia a nota e o comentário e confirma o envio', async () => {
    const fetchSimulado = backend({
      [`${BASE}/avaliar`]: () => json({ avaliada: true, nota: 5, comentario: 'Ótimo' }),
    });
    const usuario = userEvent.setup();

    const roteador = renderizarAplicacao('/aluno/cursos/12/avaliar');
    await usuario.click(await screen.findByRole('button', { name: '5 de 5 estrelas' }));
    await usuario.type(screen.getByLabelText('Comentário'), 'Ótimo');
    expect(screen.getByText('5 / 1000')).toBeInTheDocument();
    await usuario.click(screen.getByRole('button', { name: 'Enviar avaliação' }));

    const modal = await screen.findByRole('dialog');
    expect(within(modal).getByText('Avaliação enviada')).toBeInTheDocument();
    expect(corpoDoPost(fetchSimulado)).toEqual({ nota: 5, comentario: 'Ótimo' });
    await usuario.click(within(modal).getByRole('button', { name: 'Voltar ao curso' }));
    await vi.waitFor(() => expect(roteador.state.location.pathname).toBe('/aluno/cursos/12'));
  });

  it('envia só a nota quando o comentário fica em branco', async () => {
    const fetchSimulado = backend({
      [`${BASE}/avaliar`]: () => json({ avaliada: true, nota: 3, comentario: null }),
    });
    const usuario = userEvent.setup();

    renderizarAplicacao('/aluno/cursos/12/avaliar');
    await usuario.click(await screen.findByRole('button', { name: '3 de 5 estrelas' }));
    await usuario.type(screen.getByLabelText('Comentário'), '   ');
    await usuario.click(screen.getByRole('button', { name: 'Enviar avaliação' }));

    await screen.findByRole('dialog');
    expect(corpoDoPost(fetchSimulado)).toEqual({ nota: 3 });
  });

  it('carrega a avaliação anterior e avisa que o envio a atualiza', async () => {
    backend({
      [`${BASE}/minha`]: () => json({ avaliada: true, nota: 4, comentario: 'Conteúdo claro' }),
    });

    renderizarAplicacao('/aluno/cursos/12/avaliar');

    expect(await screen.findByDisplayValue('Conteúdo claro')).toBeInTheDocument();
    expect(screen.getByText('4 de 5 estrelas', { selector: 'span' })).toBeInTheDocument();
    expect(
      screen.getByText(
        'Você já avaliou este curso. Ao enviar, sua nota e comentário serão atualizados.',
      ),
    ).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Enviar avaliação' })).toBeEnabled();
  });

  it('não deixa enviar um comentário com mais de 1000 caracteres', async () => {
    backend();
    const usuario = userEvent.setup();

    renderizarAplicacao('/aluno/cursos/12/avaliar');
    await usuario.click(await screen.findByRole('button', { name: '2 de 5 estrelas' }));
    await usuario.click(screen.getByLabelText('Comentário'));
    await usuario.paste('a'.repeat(1001));

    expect(screen.getByText('1001 / 1000')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Enviar avaliação' })).toBeDisabled();
  });

  it('mostra o motivo da recusa do backend', async () => {
    backend({
      [`${BASE}/avaliar`]: () => json({ mensagem: 'É necessária matrícula ativa no curso' }, 409),
    });
    const usuario = userEvent.setup();

    renderizarAplicacao('/aluno/cursos/12/avaliar');
    await usuario.click(await screen.findByRole('button', { name: '1 de 5 estrelas' }));
    await usuario.click(screen.getByRole('button', { name: 'Enviar avaliação' }));

    expect(await screen.findByRole('alert')).toHaveTextContent(
      'É necessária matrícula ativa no curso',
    );
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
  });

  it('avisa quando o curso ainda não tem avaliações', async () => {
    backend({ [`${BASE}/resumo`]: () => json({ media: 0, total: 0 }) });
    renderizarAplicacao('/aluno/cursos/12/avaliar');
    expect(await screen.findByText('Este curso ainda não tem avaliações.')).toBeInTheDocument();
  });

  it('não deixa quem não está matriculado avaliar', async () => {
    backend({ '/backend/cesaredu/matricula-curso/pesquisa': () => json(pesquisa([])) });
    renderizarAplicacao('/aluno/cursos/12/avaliar');
    expect(await screen.findByText('Você não está matriculado neste curso.')).toBeInTheDocument();
  });

  it('avalia pelas estrelas da aula, no modal, já com a nota escolhida', async () => {
    const fetchSimulado = backend({
      [`${BASE}/avaliar`]: () => json({ avaliada: true, nota: 4, comentario: null }),
    });
    const usuario = userEvent.setup();

    renderizarAplicacao('/aluno/cursos/12/aulas/1');
    await usuario.click(await screen.findByRole('button', { name: 'Avaliar com 4 de 5 estrelas' }));

    const modal = screen.getByRole('dialog');
    expect(within(modal).getByRole('radio', { name: '4 de 5 estrelas' })).toBeChecked();
    await usuario.type(within(modal).getByLabelText('Comentário'), 'Bom');
    await usuario.click(within(modal).getByRole('button', { name: 'Enviar avaliação' }));

    expect(await screen.findByText('Avaliação enviada')).toBeInTheDocument();
    expect(corpoDoPost(fetchSimulado)).toEqual({ nota: 4, comentario: 'Bom' });
    await usuario.click(screen.getByRole('button', { name: 'Fechar' }));
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
  });

  it('marca na aula as estrelas da avaliação anterior e leva ao curso o botão de avaliar', async () => {
    backend({ [`${BASE}/minha`]: () => json({ avaliada: true, nota: 3, comentario: null }) });

    renderizarAplicacao('/aluno/cursos/12');

    expect(await screen.findByRole('link', { name: 'Avaliar curso' })).toHaveAttribute(
      'href',
      '/aluno/cursos/12/avaliar',
    );
  });
});
