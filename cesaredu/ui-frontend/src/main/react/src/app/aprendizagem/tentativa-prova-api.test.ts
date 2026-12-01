import { clienteConsultas } from '../../d5';
import {
  buscarProvaParaResponder,
  buscarTentativa,
  listarTentativas,
  realizarProva,
  todasRespondidas,
} from './tentativa-prova-api';

describe('API da realização da prova', () => {
  let fetchSimulado: ReturnType<typeof vi.fn>;

  beforeEach(() => {
    fetchSimulado = vi.fn(async () => Response.json({}));
    vi.stubGlobal('fetch', fetchSimulado);
    document.cookie = 'XSRF-TOKEN=token-1';
  });

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
    document.cookie = 'XSRF-TOKEN=; expires=Thu, 01 Jan 1970 00:00:00 GMT';
  });

  function ultimaChamada() {
    const [caminho, opcoes] = fetchSimulado.mock.calls.at(-1) as [string, RequestInit | undefined];
    return { caminho, opcoes };
  }

  it('só aceita enviar com uma alternativa em cada questão', () => {
    expect(todasRespondidas([0, 2, 1], 3)).toBe(true);
    expect(todasRespondidas([0, null, 1], 3)).toBe(false);
    expect(todasRespondidas([0, 1], 3)).toBe(false);
    expect(todasRespondidas([], 0)).toBe(true);
  });

  it('abre a prova e consulta as tentativas do curso', async () => {
    await buscarProvaParaResponder('12');
    expect(ultimaChamada().caminho).toBe('/backend/cesaredu/tentativa-prova/prova?curso=12');

    await listarTentativas('12');
    expect(ultimaChamada().caminho).toBe('/backend/cesaredu/tentativa-prova/pesquisa?curso=12');

    await buscarTentativa('7');
    expect(ultimaChamada().caminho).toBe('/backend/cesaredu/tentativa-prova/7');
  });

  it('envia as alternativas numeradas a partir de 1', async () => {
    await realizarProva('12', [1, 3, 2]);

    const { caminho, opcoes } = ultimaChamada();
    expect(caminho).toBe('/backend/cesaredu/tentativa-prova/realizar');
    expect(opcoes?.method).toBe('POST');
    expect(JSON.parse(String(opcoes?.body))).toEqual({ curso: '12', alternativas: [1, 3, 2] });
  });
});
