import { screen, within } from '@testing-library/react';
import { clienteConsultas } from '../../../d5';
import { json, renderizarAplicacao, simularBackend } from '../teste/apoio';

const SERVIDOR = { usuario: 'ana', autorizacoes: ['SERVIDOR'] };
const AVISOS = [
  {
    identificador: '9',
    mensagem: 'O servidor Ana solicitou acesso à trilha Saúde.',
    instante: '2026-03-10T15:30:00Z',
    lida: false,
  },
  {
    identificador: '8',
    mensagem: 'Boas-vindas ao CESAR EDU.',
    instante: '2026-03-09T12:00:00Z',
    lida: true,
  },
];

describe('Avisos do servidor', () => {
  beforeEach(() => {
    // O roteador de rotas.tsx é criado na importação e pode ter guardado uma sessão anônima.
    clienteConsultas.clear();
  });

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('lista os avisos do mais recente para o mais antigo, com a data de recebimento', async () => {
    simularBackend({
      '/backend/autenticacao': () => json(SERVIDOR),
      '/backend/cesaredu/minha-trilha': () => json([]),
      '/backend/cesaredu/notificacao/minhas': () => json(AVISOS),
    });

    renderizarAplicacao('/aluno/avisos');

    expect(
      await screen.findByRole('heading', { name: 'Meus avisos (2 avisos)' }),
    ).toBeInTheDocument();
    const mensagens = screen.getAllByText(/solicitou acesso|Boas-vindas/).map((e) => e.textContent);
    expect(mensagens).toEqual([
      'O servidor Ana solicitou acesso à trilha Saúde.',
      'Boas-vindas ao CESAR EDU.',
    ]);
    expect(screen.getAllByText(/^Recebido em \d{2}\/\d{2}\/\d{4} às \d{2}:\d{2}$/)).toHaveLength(2);
    expect(screen.getByRole('link', { name: 'Avisos' })).toHaveClass('on');
  });

  it('mostra o feed do gestor de cada trilha, com o selo de editado, acima das notificações', async () => {
    simularBackend({
      '/backend/autenticacao': () => json(SERVIDOR),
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
            {
              identificador: '1',
              trilha: '4',
              gestor: '1',
              conteudo: 'A aula síncrona começa às 14h.',
              instante: '2026-10-12T12:00:00Z',
              atualizadoEm: '2026-10-13T12:12:00Z',
              editado: true,
              gestorNome: 'Marina Souza',
            },
          ],
        }),
      '/backend/cesaredu/notificacao/minhas': () => json(AVISOS),
    });

    renderizarAplicacao('/aluno/avisos');

    expect(
      await screen.findByRole('heading', { name: 'Feed da trilha atendimento (2 avisos)' }),
    ).toBeInTheDocument();
    const feed = screen.getByRole('region', { name: 'Feed da trilha atendimento' });
    expect(within(feed).getAllByText('Gestor da Trilha')).toHaveLength(2);
    const conteudos = within(feed).getAllByText(/Prazo do Módulo|aula síncrona/).map((e) => e.textContent);
    expect(conteudos).toEqual(['Prazo do Módulo 2 estendido.', 'A aula síncrona começa às 14h.']);
    expect(within(feed).getAllByText('editado')).toHaveLength(1);
    expect(within(feed).getByText(/^Publicado em \d{2}\/\d{2}\/\d{4} às \d{2}:\d{2} · editado em /)).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: 'Meus avisos (2 avisos)' })).toBeInTheDocument();
  });

  it('avisa quando o gestor ainda não publicou nada ou o servidor não tem trilha', async () => {
    simularBackend({
      '/backend/autenticacao': () => json(SERVIDOR),
      '/backend/cesaredu/minha-trilha': () => json([]),
      '/backend/cesaredu/notificacao/minhas': () => json([]),
    });

    renderizarAplicacao('/aluno/avisos');

    expect(
      await screen.findByText(/não está matriculado em nenhuma trilha, então não há feed de avisos/),
    ).toBeInTheDocument();
  });

  it('avisa quando não há avisos', async () => {
    simularBackend({
      '/backend/autenticacao': () => json(SERVIDOR),
      '/backend/cesaredu/notificacao/minhas': () => json([]),
    });

    renderizarAplicacao('/aluno/avisos');

    expect(await screen.findByText('Você não tem avisos.')).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: 'Meus avisos (0 avisos)' })).toBeInTheDocument();
  });

  it('mostra o erro quando os avisos não carregam', async () => {
    simularBackend({
      '/backend/autenticacao': () => json(SERVIDOR),
      '/backend/cesaredu/minha-trilha': () => json([]),
      '/backend/cesaredu/notificacao/minhas': () => json({ mensagem: 'Falha ao consultar' }, 500),
    });

    renderizarAplicacao('/aluno/avisos');

    expect(await screen.findByRole('alert')).toHaveTextContent('Falha ao consultar');
  });
});
