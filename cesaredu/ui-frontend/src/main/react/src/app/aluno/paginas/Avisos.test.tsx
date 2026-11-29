import { screen } from '@testing-library/react';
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
      '/backend/cesaredu/notificacao/minhas': () => json({ mensagem: 'Falha ao consultar' }, 500),
    });

    renderizarAplicacao('/aluno/avisos');

    expect(await screen.findByRole('alert')).toHaveTextContent('Falha ao consultar');
  });
});
