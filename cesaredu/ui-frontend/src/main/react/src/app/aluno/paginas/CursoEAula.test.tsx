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

describe('Curso e aula do servidor', () => {
  beforeEach(() => {
    // O roteador de rotas.tsx é criado na importação e pode ter guardado uma sessão anônima.
    clienteConsultas.clear();
  });

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  function aulas(concluidas: string[]) {
    return [
      aulaDeExemplo({
        aula: '1',
        aulaTitulo: 'Introdução',
        duracaoMinutos: 12,
        concluida: concluidas.includes('1'),
      }),
      aulaDeExemplo({
        aula: '2',
        aulaTitulo: 'Prática',
        duracaoMinutos: 90,
        concluida: concluidas.includes('2'),
      }),
      aulaDeExemplo({
        aula: '3',
        aulaTitulo: 'Revisão',
        moduloTitulo: 'Fechamento',
        posicaoModulo: 2,
        concluida: concluidas.includes('3'),
      }),
    ].map((aula) => (aula.concluida ? { ...aula, dataConclusao: '2026-03-10' } : aula));
  }

  function backend(concluidas: string[], extra: Record<string, () => Response> = {}) {
    return simularBackend({
      '/backend/autenticacao': () => json(SERVIDOR),
      '/backend/cesaredu/matricula-curso/pesquisa': () => json(pesquisa([matriculaDeExemplo()])),
      '/backend/cesaredu/progresso-aula/pesquisa': () => json(pesquisa(aulas(concluidas))),
      '/backend/materiais/pesquisa': () => json(pesquisa([])),
      '/backend/cesaredu/comentario/pesquisa': () => json(pesquisa([])),
      ...extra,
    });
  }

  it('mostra o progresso e os módulos do curso, com o botão para continuar', async () => {
    backend(['1']);

    renderizarAplicacao('/aluno/cursos/12');

    expect(await screen.findByRole('heading', { name: 'Licitações' })).toBeInTheDocument();
    expect(
      screen.getByText('Prof. professor · 2 módulos · 3 aulas · 1h 52min'),
    ).toBeInTheDocument();
    expect(screen.getByText('33%')).toBeInTheDocument();
    expect(screen.getByText('1 de 3 aulas concluídas · próxima: 1.2 Prática')).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: 'Módulo 1 · Módulo' })).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: 'Módulo 2 · Fechamento' })).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Continuar de onde parei' })).toHaveAttribute(
      'href',
      '/aluno/cursos/12/aulas/2',
    );
    expect(screen.getByRole('link', { name: /Rever Introdução/ })).toBeInTheDocument();
    expect(screen.getByRole('link', { name: /Assistir Revisão/ })).toBeInTheDocument();
  });

  it('oferece iniciar o curso quando nenhuma aula foi concluída e rever quando todas foram', async () => {
    backend([]);
    renderizarAplicacao('/aluno/cursos/12');
    expect(await screen.findByRole('link', { name: 'Iniciar curso' })).toHaveAttribute(
      'href',
      '/aluno/cursos/12/aulas/1',
    );
  });

  it('mostra o curso completo com a opção de rever', async () => {
    backend(['1', '2', '3']);
    renderizarAplicacao('/aluno/cursos/12');
    expect(await screen.findByRole('link', { name: 'Rever o curso' })).toBeInTheDocument();
    expect(screen.getByText('3 de 3 aulas concluídas · curso completo')).toBeInTheDocument();
    expect(screen.getByText('100%')).toBeInTheDocument();
  });

  it('avisa quando o aluno não está matriculado no curso', async () => {
    simularBackend({
      '/backend/autenticacao': () => json(SERVIDOR),
      '/backend/cesaredu/matricula-curso/pesquisa': () => json(pesquisa([])),
      '/backend/cesaredu/progresso-aula/pesquisa': () =>
        json({ mensagem: 'Sem matrícula ativa' }, 409),
    });

    renderizarAplicacao('/aluno/cursos/99');

    expect(await screen.findByText('Você não está matriculado neste curso.')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Voltar para trilhas' })).toBeInTheDocument();
  });

  it('abre a aula com a lista de aulas e o vídeo do conteúdo', async () => {
    backend(['1']);

    renderizarAplicacao('/aluno/cursos/12/aulas/2');

    expect(await screen.findByRole('heading', { name: '1.2 Prática' })).toBeInTheDocument();
    expect(screen.getByLabelText('Prática')).toHaveAttribute('src', 'https://exemplo.com/aula');
    expect(screen.getByText('Descrição da aula')).toBeInTheDocument();
    const etapa = screen.getByRole('link', { name: /1\.2 Prática/ });
    expect(etapa).toHaveAttribute('aria-current', 'step');
    expect(screen.getByRole('link', { name: /1\.1 Introdução/ })).toHaveClass('ok');
    expect(screen.getByRole('button', { name: 'Marcar como concluída' })).toBeEnabled();
  });

  it('mostra erro no lugar do vídeo quando o conteúdo não é http nem https', async () => {
    simularBackend({
      '/backend/autenticacao': () => json(SERVIDOR),
      '/backend/cesaredu/matricula-curso/pesquisa': () => json(pesquisa([matriculaDeExemplo()])),
      '/backend/cesaredu/progresso-aula/pesquisa': () =>
        json(pesquisa([aulaDeExemplo({ conteudo: 'javascript:alert(1)' })])),
    });

    renderizarAplicacao('/aluno/cursos/12/aulas/1');

    expect(await screen.findByText('Não foi possível exibir o vídeo.')).toBeInTheDocument();
    expect(screen.getByText('O endereço do vídeo desta aula não é válido.')).toBeInTheDocument();
    expect(document.querySelector('video, iframe')).toBeNull();
  });

  it('conclui a aula, atualiza o progresso e oferece a próxima aula', async () => {
    let concluidas = ['1'];
    const fetchSimulado = backend(['1'], {
      '/backend/cesaredu/progresso-aula/pesquisa': () => json(pesquisa(aulas(concluidas))),
      '/backend/cesaredu/progresso-aula/cursos/12/aulas/2/concluir': () => {
        concluidas = ['1', '2'];
        return new Response(null, { status: 200 });
      },
    });
    const usuario = userEvent.setup();

    renderizarAplicacao('/aluno/cursos/12/aulas/2');
    await usuario.click(await screen.findByRole('button', { name: 'Marcar como concluída' }));

    const modal = await screen.findByRole('dialog');
    expect(within(modal).getByText('Aula concluída')).toBeInTheDocument();
    expect(within(modal).getByRole('link', { name: 'Próxima aula' })).toHaveAttribute(
      'href',
      '/aluno/cursos/12/aulas/3',
    );
    expect(screen.getByText('em 10/03/2026')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Marcar como concluída' })).toBeDisabled();
    const chamada = fetchSimulado.mock.calls.find(([c]) => c.endsWith('/aulas/2/concluir'));
    expect(chamada?.[1]?.method).toBe('POST');
  });

  it('mostra os materiais e os comentários da aula, com o atalho para todos os comentários', async () => {
    backend(['1'], {
      '/backend/materiais/pesquisa': () =>
        json(
          pesquisa([
            {
              identificador: 7,
              aula: 2,
              titulo: 'Guia da aula',
              descricao: 'Leitura complementar',
              tipo: 'ARQUIVO',
              referencia: 'ref',
              nomeArquivo: 'guia.pdf',
              tamanhoBytes: 2048,
            },
            {
              identificador: 8,
              aula: 2,
              titulo: 'Portal da Transparência',
              descricao: 'Dados abertos',
              tipo: 'LINK_EXTERNO',
              referencia: 'https://transparencia.recife.pe.gov.br',
              nomeArquivo: null,
              tamanhoBytes: null,
            },
          ]),
        ),
      '/backend/cesaredu/comentario/pesquisa': () =>
        json(
          pesquisa([
            {
              identificador: '91',
              aula: '2',
              autor: 'professor',
              autorNome: 'Roberto Lacerda',
              comentarioPai: null,
              conteudo: 'Bem-vindos à aula',
              editado: false,
              instante: '2026-03-10T10:00:00Z',
              professor: true,
              quantidadeRespostas: 0,
            },
          ]),
        ),
    });

    renderizarAplicacao('/aluno/cursos/12/aulas/2');

    expect(await screen.findByRole('heading', { name: 'Materiais da aula' })).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Baixar Guia da aula' })).toHaveAttribute(
      'href',
      '/backend/materiais/7/arquivo',
    );
    expect(screen.getByRole('link', { name: 'Abrir Portal da Transparência' })).toHaveAttribute(
      'href',
      'https://transparencia.recife.pe.gov.br',
    );
    expect(await screen.findByText('Bem-vindos à aula')).toBeInTheDocument();
    expect(screen.getByText('Professor')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Ver todos os comentários' })).toHaveAttribute(
      'href',
      '/aluno/cursos/12/aulas/2/comentarios',
    );
  });

  it('abre a tela de comentários da aula', async () => {
    backend(['1']);

    renderizarAplicacao('/aluno/cursos/12/aulas/2/comentarios');

    expect(await screen.findByRole('heading', { name: 'Comentários da aula' })).toBeInTheDocument();
    expect(screen.getByText('Ainda não há comentários nesta aula.')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: '← Voltar para a aula' })).toHaveAttribute(
      'href',
      '/aluno/cursos/12/aulas/2',
    );
  });

  it('mostra o motivo da recusa ao concluir a aula', async () => {
    backend([], {
      '/backend/cesaredu/progresso-aula/cursos/12/aulas/1/concluir': () =>
        json({ mensagem: 'A aula 1 já foi concluída' }, 409),
    });
    const usuario = userEvent.setup();

    renderizarAplicacao('/aluno/cursos/12/aulas/1');
    await usuario.click(await screen.findByRole('button', { name: 'Marcar como concluída' }));

    expect(await screen.findByRole('alert')).toHaveTextContent('A aula 1 já foi concluída');
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
  });

  it('avisa quando a aula não pertence ao curso', async () => {
    backend([]);
    renderizarAplicacao('/aluno/cursos/12/aulas/999');
    expect(await screen.findByText('Aula não encontrada neste curso.')).toBeInTheDocument();
  });
});
