import { clienteConsultas } from '../../d5';
import {
  buscarSequenciaDeEstudo,
  concluirAula,
  matricularNoCurso,
  pesquisarAulasDoCurso,
  pesquisarMeusCursos,
} from './aprendizagem-api';

function resposta(status: number, corpo?: unknown) {
  return corpo === undefined ? new Response(null, { status }) : Response.json(corpo, { status });
}

describe('API da aprendizagem do aluno', () => {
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

  it('matricula o aluno com um POST sem corpo e com o token CSRF', async () => {
    fetchSimulado.mockResolvedValue(resposta(200));

    await matricularNoCurso('12');

    const { caminho, opcoes } = ultimaChamada();
    expect(caminho).toBe('/backend/cesaredu/matricula-curso/cursos/12/matricular');
    expect(opcoes.method).toBe('POST');
    expect(opcoes.body).toBeUndefined();
    expect(opcoes.headers['X-XSRF-TOKEN']).toBe('token-1');
  });

  it('pesquisa "Meus cursos" sem filtros quando nenhum é informado', async () => {
    fetchSimulado.mockResolvedValue(resposta(200, { resultado: { projecoes: [], total: 0 } }));

    const retorno = await pesquisarMeusCursos();

    expect(ultimaChamada().caminho).toBe('/backend/cesaredu/matricula-curso/pesquisa');
    expect(retorno.resultado.total).toBe(0);
  });

  it('envia só os filtros informados na pesquisa de "Meus cursos"', async () => {
    fetchSimulado.mockResolvedValue(resposta(200, { resultado: { projecoes: [], total: 0 } }));

    await pesquisarMeusCursos({
      cursoTitulo: 'Licitações & Contratos',
      ordenacao: 'PERCENTUAL_CONCLUSAO',
      descendente: true,
      tamanhoPagina: 5,
    });

    const { caminho } = ultimaChamada();
    expect(caminho.startsWith('/backend/cesaredu/matricula-curso/pesquisa?')).toBe(true);
    const parametros = new URL(caminho, 'http://localhost').searchParams;
    expect(parametros.get('cursoTitulo')).toBe('Licitações & Contratos');
    expect(parametros.get('ordenacao')).toBe('PERCENTUAL_CONCLUSAO');
    expect(parametros.get('descendente')).toBe('true');
    expect(parametros.get('tamanhoPagina')).toBe('5');
    expect(parametros.has('indicePagina')).toBe(false);
  });

  it('devolve as matrículas com o percentual de conclusão', async () => {
    const matricula = {
      identificador: '1',
      curso: '12',
      cursoTitulo: 'Licitações',
      situacao: 'ATIVA',
      percentualConclusao: 25,
    };
    fetchSimulado.mockResolvedValue(resposta(200, { resultado: { projecoes: [matricula], total: 1 } }));

    const retorno = await pesquisarMeusCursos();

    expect(retorno.resultado.projecoes).toEqual([matricula]);
  });

  it('conclui a aula com um POST no caminho do curso e da aula', async () => {
    fetchSimulado.mockResolvedValue(resposta(200));

    await concluirAula('12', '34');

    const { caminho, opcoes } = ultimaChamada();
    expect(caminho).toBe('/backend/cesaredu/progresso-aula/cursos/12/aulas/34/concluir');
    expect(opcoes.method).toBe('POST');
  });

  it('pesquisa as aulas sempre com o curso e com a ordenação pedida', async () => {
    fetchSimulado.mockResolvedValue(resposta(200, { resultado: { projecoes: [], total: 0 } }));

    await pesquisarAulasDoCurso('12', { ordenacao: 'POSICAO_AULA' });

    const parametros = new URL(ultimaChamada().caminho, 'http://localhost').searchParams;
    expect(parametros.get('curso')).toBe('12');
    expect(parametros.get('ordenacao')).toBe('POSICAO_AULA');
  });

  it('busca a sequência de dias de estudo', async () => {
    fetchSimulado.mockResolvedValue(resposta(200, { dias: 3 }));

    const sequencia = await buscarSequenciaDeEstudo();

    expect(ultimaChamada().caminho).toBe('/backend/cesaredu/progresso-aula/sequencia');
    expect(sequencia.dias).toBe(3);
  });

  it('propaga o erro do backend, como a matrícula já existente', async () => {
    fetchSimulado.mockResolvedValue(resposta(409, { mensagem: 'Já existe matrícula no curso 12' }));

    await expect(matricularNoCurso('12')).rejects.toMatchObject({
      status: 409,
      corpo: { mensagem: 'Já existe matrícula no curso 12' },
    });
  });
});
