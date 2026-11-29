import { clienteConsultas, ErroHttp } from '../../d5';
import {
  avaliacaoValida,
  avaliarCurso,
  buscarMinhaAvaliacao,
  buscarResumoDoCurso,
  COMENTARIO_MAXIMO,
} from './avaliacao-curso-api';

function resposta(status: number, corpo?: unknown) {
  return corpo === undefined ? new Response(null, { status }) : Response.json(corpo, { status });
}

describe('API da avaliação do curso', () => {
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

  it('avalia o curso com um POST que leva a nota, o comentário e o token CSRF', async () => {
    const avaliacao = { avaliada: true, nota: 4, comentario: 'Conteúdo claro' };
    fetchSimulado.mockResolvedValue(resposta(200, avaliacao));

    const retorno = await avaliarCurso('7', 4, 'Conteúdo claro');

    const { caminho, opcoes } = ultimaChamada();
    expect(caminho).toBe('/backend/cesaredu/avaliacao-curso/cursos/7/avaliar');
    expect(opcoes.method).toBe('POST');
    expect(JSON.parse(opcoes.body)).toEqual({ nota: 4, comentario: 'Conteúdo claro' });
    expect(opcoes.headers['X-XSRF-TOKEN']).toBe('token-1');
    expect(retorno).toEqual(avaliacao);
  });

  it('envia só a nota quando não há comentário', async () => {
    fetchSimulado.mockResolvedValue(resposta(200, { avaliada: true, nota: 3, comentario: null }));

    await avaliarCurso('7', 3);

    expect(JSON.parse(ultimaChamada().opcoes.body)).toEqual({ nota: 3 });
  });

  it('propaga a recusa do backend, como a nota fora do intervalo', async () => {
    fetchSimulado.mockResolvedValue(resposta(422, { mensagem: 'A nota deve estar entre 1 e 5' }));

    await expect(avaliarCurso('7', 6)).rejects.toMatchObject({
      status: 422,
      corpo: { mensagem: 'A nota deve estar entre 1 e 5' },
    });
  });

  it('propaga a recusa por falta de matrícula ativa', async () => {
    fetchSimulado.mockResolvedValue(resposta(409, { mensagem: 'É necessária matrícula ativa no curso' }));

    const erro = await avaliarCurso('7', 4, 'Bom').catch((e) => e);

    expect(erro).toBeInstanceOf(ErroHttp);
    expect(erro.status).toBe(409);
  });

  it('busca a minha avaliação do curso', async () => {
    const avaliacao = { avaliada: false, nota: null, comentario: null };
    fetchSimulado.mockResolvedValue(resposta(200, avaliacao));

    const retorno = await buscarMinhaAvaliacao('7');

    expect(ultimaChamada().caminho).toBe('/backend/cesaredu/avaliacao-curso/cursos/7/minha');
    expect(retorno).toEqual(avaliacao);
  });

  it('busca a nota média e o total de avaliações do curso', async () => {
    fetchSimulado.mockResolvedValue(resposta(200, { media: 3.5, total: 2 }));

    const retorno = await buscarResumoDoCurso('7');

    expect(ultimaChamada().caminho).toBe('/backend/cesaredu/avaliacao-curso/cursos/7/resumo');
    expect(retorno).toEqual({ media: 3.5, total: 2 });
  });

  it('confere a nota de 1 a 5 e o comentário de até 1000 caracteres', () => {
    expect(avaliacaoValida(1, '')).toBe(true);
    expect(avaliacaoValida(5, 'Ótimo')).toBe(true);
    expect(avaliacaoValida(0, 'Ruim')).toBe(false);
    expect(avaliacaoValida(6, 'Ótimo')).toBe(false);
    expect(avaliacaoValida(3.5, '')).toBe(false);
    expect(avaliacaoValida(3, 'a'.repeat(COMENTARIO_MAXIMO))).toBe(true);
    expect(avaliacaoValida(3, 'a'.repeat(COMENTARIO_MAXIMO + 1))).toBe(false);
    expect(avaliacaoValida(3, `  ${'a'.repeat(COMENTARIO_MAXIMO)}  `)).toBe(true);
  });
});
