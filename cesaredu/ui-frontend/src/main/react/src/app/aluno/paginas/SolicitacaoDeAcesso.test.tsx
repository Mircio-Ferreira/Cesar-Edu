import { screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { clienteConsultas } from '../../../d5';
import {
  json,
  matriculaDeExemplo,
  pesquisa,
  renderizarAplicacao,
  simularBackend,
} from '../teste/apoio';

const SERVIDOR = { usuario: 'ana', autorizacoes: ['SERVIDOR'] };
const SOLICITAR = '/backend/cesaredu/solicitacao-acesso-trilha/solicitar';
const JUSTIFICATIVA_VALIDA = 'Preciso aprender gestão de contratos';

const TRILHAS = [
  { trilha: '5', nome: 'Educação e Aprendizagem', situacaoDoPedido: 'PENDENTE' },
  { trilha: '7', nome: 'Saúde e Bem-estar', situacaoDoPedido: 'DISPONIVEL' },
  { trilha: '9', nome: 'Mobilidade Urbana', situacaoDoPedido: 'REJEITADA' },
];

describe('Solicitação de acesso a outras trilhas', () => {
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
      '/backend/cesaredu/matricula-curso/disponiveis': () => json(pesquisa([])),
      '/backend/cesaredu/progresso-aula/sequencia': () => json({ dias: 0 }),
      '/backend/cesaredu/avaliacao-curso': () => json({ media: 0, total: 0 }),
      '/backend/cesaredu/outra-trilha': () => json(TRILHAS),
      ...extra,
    });
  }

  function corpoDoPedido(fetchSimulado: ReturnType<typeof backend>) {
    const chamada = fetchSimulado.mock.calls.find(
      ([c, o]) => c === SOLICITAR && o?.method === 'POST',
    );
    return chamada ? JSON.parse(String(chamada[1]?.body)) : undefined;
  }

  it('mostra cada trilha com a situação do pedido e a ação possível', async () => {
    backend();

    renderizarAplicacao('/aluno/trilhas');

    expect(await screen.findByRole('heading', { name: 'Saúde e Bem-estar' })).toBeInTheDocument();
    expect(screen.getByText('Disponível')).toBeInTheDocument();
    expect(screen.getByText('Solicitação pendente')).toBeInTheDocument();
    expect(screen.getByText('Solicitação indeferida')).toBeInTheDocument();
    expect(screen.getByText('Aguardando análise')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /Solicitar acesso Saúde/ })).toBeInTheDocument();
    expect(
      screen.getByRole('button', { name: /Solicitar novamente Mobilidade/ }),
    ).toBeInTheDocument();
    expect(screen.queryByRole('button', { name: /Educação/ })).not.toBeInTheDocument();
  });

  it('solicita acesso pelo modal, validando a justificativa antes de enviar', async () => {
    const fetchSimulado = backend({
      [SOLICITAR]: () => json({ identificador: '40', situacao: 'PENDENTE' }),
    });
    const usuario = userEvent.setup();

    renderizarAplicacao('/aluno/trilhas');
    await usuario.click(await screen.findByRole('button', { name: /Solicitar acesso Saúde/ }));

    const modal = screen.getByRole('dialog');
    expect(
      within(modal).getByRole('heading', { name: 'Solicitar acesso · Saúde e Bem-estar' }),
    ).toBeInTheDocument();
    const enviar = within(modal).getByRole('button', { name: 'Enviar solicitação' });
    expect(enviar).toBeDisabled();
    await usuario.type(within(modal).getByLabelText('Justificativa'), '   curto   ');
    expect(within(modal).getByText('5 / 500')).toBeInTheDocument();
    expect(enviar).toBeDisabled();

    await usuario.clear(within(modal).getByLabelText('Justificativa'));
    await usuario.type(within(modal).getByLabelText('Justificativa'), JUSTIFICATIVA_VALIDA);
    expect(enviar).toBeEnabled();
    await usuario.click(enviar);

    expect(await screen.findByText('Solicitação enviada')).toBeInTheDocument();
    expect(corpoDoPedido(fetchSimulado)).toEqual({
      trilha: '7',
      justificativa: JUSTIFICATIVA_VALIDA,
    });
    await usuario.click(screen.getByRole('button', { name: 'Voltar para trilhas' }));
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
  });

  it('mostra o motivo da recusa e deixa cancelar', async () => {
    backend({
      [SOLICITAR]: () => json({ mensagem: 'Já existe solicitação pendente para a trilha' }, 409),
    });
    const usuario = userEvent.setup();

    renderizarAplicacao('/aluno/trilhas');
    await usuario.click(
      await screen.findByRole('button', { name: /Solicitar novamente Mobilidade/ }),
    );
    const modal = screen.getByRole('dialog');
    await usuario.type(within(modal).getByLabelText('Justificativa'), JUSTIFICATIVA_VALIDA);
    await usuario.click(within(modal).getByRole('button', { name: 'Enviar solicitação' }));

    expect(await within(modal).findByRole('alert')).toHaveTextContent(
      'Já existe solicitação pendente',
    );
    await usuario.click(within(modal).getByRole('button', { name: 'Cancelar' }));
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
  });

  it('pede acesso pela tela Solicitar acesso, só com as trilhas sem pedido pendente', async () => {
    const fetchSimulado = backend({
      [SOLICITAR]: () => json({ identificador: '41', situacao: 'PENDENTE' }),
    });
    const usuario = userEvent.setup();

    renderizarAplicacao('/aluno/solicitar');

    expect(
      await screen.findByRole('heading', { name: 'Solicitar acesso a outra trilha' }),
    ).toBeInTheDocument();
    const opcoes = (await screen.findAllByRole('option')).map((o) => o.textContent);
    expect(opcoes).toEqual(['Saúde e Bem-estar', 'Mobilidade Urbana (solicitação indeferida)']);
    await usuario.selectOptions(screen.getByLabelText('Trilha desejada'), '9');
    await usuario.type(screen.getByLabelText('Justificativa'), JUSTIFICATIVA_VALIDA);
    await usuario.click(screen.getByRole('button', { name: 'Enviar solicitação' }));

    expect(await screen.findByText('Solicitação enviada')).toBeInTheDocument();
    expect(corpoDoPedido(fetchSimulado)).toEqual({
      trilha: '9',
      justificativa: JUSTIFICATIVA_VALIDA,
    });
    expect(screen.getByRole('link', { name: 'Voltar para trilhas' })).toHaveAttribute(
      'href',
      '/aluno/trilhas',
    );
  });

  it('envia a primeira trilha da lista quando o aluno não troca a seleção', async () => {
    const fetchSimulado = backend({
      [SOLICITAR]: () => json({ identificador: '42', situacao: 'PENDENTE' }),
    });
    const usuario = userEvent.setup();

    renderizarAplicacao('/aluno/solicitar');
    await usuario.type(await screen.findByLabelText('Justificativa'), JUSTIFICATIVA_VALIDA);
    await usuario.click(screen.getByRole('button', { name: 'Enviar solicitação' }));

    await screen.findByText('Solicitação enviada');
    expect(corpoDoPedido(fetchSimulado)).toEqual({
      trilha: '7',
      justificativa: JUSTIFICATIVA_VALIDA,
    });
  });

  it('avisa quando não há trilha para solicitar e oferece o menu da tela', async () => {
    backend({ '/backend/cesaredu/outra-trilha': () => json([TRILHAS[0]]) });

    renderizarAplicacao('/aluno/solicitar');

    expect(
      await screen.findByText('Não há trilhas para solicitar no momento.'),
    ).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Solicitar acesso' })).toHaveClass('on');
  });
});
