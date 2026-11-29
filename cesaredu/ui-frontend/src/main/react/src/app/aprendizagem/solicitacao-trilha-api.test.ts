import { clienteConsultas, ErroHttp } from '../../d5';
import {
  JUSTIFICATIVA_MAXIMO,
  JUSTIFICATIVA_MINIMO,
  justificativaValida,
  listarMinhasNotificacoes,
  listarOutrasTrilhas,
  solicitarAcessoATrilha,
} from './solicitacao-trilha-api';

function resposta(status: number, corpo?: unknown) {
  return corpo === undefined ? new Response(null, { status }) : Response.json(corpo, { status });
}

describe('API da solicitação de acesso a trilhas', () => {
  let fetchSimulado: ReturnType<typeof vi.fn>;

  beforeEach(() => {
    fetchSimulado = vi.fn();
    vi.stubGlobal('fetch', fetchSimulado);
    document.cookie = 'XSRF-TOKEN=token-1';
  });

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
    document.cookie = 'XSRF-TOKEN=; expires=Thu, 01 Jan 1970 00:00:00 GMT';
  });

  function ultimaChamada() {
    const [caminho, opcoes] = fetchSimulado.mock.calls[0]!;
    return { caminho: caminho as string, opcoes };
  }

  it('lista as outras trilhas com a situação do pedido', async () => {
    const trilhas = [
      { trilha: '5', nome: 'Educação', situacaoDoPedido: 'PENDENTE' },
      { trilha: '7', nome: 'Saúde', situacaoDoPedido: 'DISPONIVEL' },
    ];
    fetchSimulado.mockResolvedValue(resposta(200, trilhas));

    const retorno = await listarOutrasTrilhas();

    expect(ultimaChamada().caminho).toBe('/backend/cesaredu/outra-trilha');
    expect(retorno).toEqual(trilhas);
  });

  it('solicita acesso com um POST que leva a trilha e a justificativa e o token CSRF', async () => {
    const pedido = {
      identificador: '40',
      servidorId: '3',
      trilhaId: '7',
      justificativa: 'Preciso aprender gestão de contratos',
      situacao: 'PENDENTE',
      parecer: null,
    };
    fetchSimulado.mockResolvedValue(resposta(200, pedido));

    const retorno = await solicitarAcessoATrilha('7', 'Preciso aprender gestão de contratos');

    const { caminho, opcoes } = ultimaChamada();
    expect(caminho).toBe('/backend/cesaredu/solicitacao-acesso-trilha/solicitar');
    expect(opcoes.method).toBe('POST');
    expect(JSON.parse(opcoes.body)).toEqual({ trilha: '7', justificativa: 'Preciso aprender gestão de contratos' });
    expect(opcoes.headers['X-XSRF-TOKEN']).toBe('token-1');
    expect(retorno).toEqual(pedido);
  });

  it('propaga a recusa do backend, como a justificativa fora do tamanho', async () => {
    fetchSimulado.mockResolvedValue(
      resposta(422, { mensagem: 'A justificativa deve ter entre 10 e 500 caracteres' }),
    );

    await expect(solicitarAcessoATrilha('7', 'curta')).rejects.toMatchObject({
      status: 422,
      corpo: { mensagem: 'A justificativa deve ter entre 10 e 500 caracteres' },
    });
  });

  it('propaga a recusa por pedido duplicado', async () => {
    fetchSimulado.mockResolvedValue(resposta(409, { mensagem: 'Já existe solicitação pendente' }));

    const erro = await solicitarAcessoATrilha('7', 'Preciso aprender gestão de contratos').catch((e) => e);

    expect(erro).toBeInstanceOf(ErroHttp);
    expect(erro.status).toBe(409);
  });

  it('lista as minhas notificações', async () => {
    const notificacoes = [
      { identificador: '9', mensagem: 'O servidor Ana solicitou acesso à trilha Saúde.', instante: '2026-03-10T12:00:00Z', lida: false },
    ];
    fetchSimulado.mockResolvedValue(resposta(200, notificacoes));

    const retorno = await listarMinhasNotificacoes();

    expect(ultimaChamada().caminho).toBe('/backend/cesaredu/notificacao/minhas');
    expect(retorno).toEqual(notificacoes);
  });
});

describe('justificativaValida', () => {
  it('aceita de 10 a 500 caracteres', () => {
    expect(justificativaValida('a'.repeat(JUSTIFICATIVA_MINIMO))).toBe(true);
    expect(justificativaValida('a'.repeat(JUSTIFICATIVA_MAXIMO))).toBe(true);
  });

  it('recusa menos de 10 e mais de 500 caracteres', () => {
    expect(justificativaValida('')).toBe(false);
    expect(justificativaValida('a'.repeat(JUSTIFICATIVA_MINIMO - 1))).toBe(false);
    expect(justificativaValida('a'.repeat(JUSTIFICATIVA_MAXIMO + 1))).toBe(false);
  });

  it('descarta os espaços das pontas antes de contar', () => {
    expect(justificativaValida('              ')).toBe(false);
    expect(justificativaValida('   curto   ')).toBe(false);
    expect(justificativaValida('  ' + 'a'.repeat(JUSTIFICATIVA_MINIMO) + '  ')).toBe(true);
  });
});
