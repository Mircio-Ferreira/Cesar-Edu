import { screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { clienteConsultas } from '../../d5';
import { renderizarAplicacao } from '../aluno/teste/apoio';

function dashboard() {
  return {
    trilhas: [{ identificador: '7', nome: 'Atendimento' }],
    cursos: [{ identificador: '12', titulo: 'Serviço público', trilhaIdentificador: '7', trilha: 'Atendimento' }],
    indicadores: {
      servidoresAtivos: 3,
      taxaConclusao: 50,
      aprovacaoPrimeiraTentativa: 75,
      evasao: 10,
    },
    horasConcluidasMes: 6,
    metaHorasMensais: 20,
    evolucao: [{ mes: '2026-12', aulasConcluidas: 4, horasConcluidas: 6 }],
    resumoCursos: [{
      identificador: '12',
      titulo: 'Serviço público',
      matriculas: 3,
      mediaFinal: 82,
      indiceReprovacao: 25,
      aprovacaoPrimeiraTentativa: 75,
    }],
    servidores: [{
      identificador: '42',
      nome: 'Ana Servidora',
      secretaria: 'Atendimento',
      status: 'Em Andamento',
      avancoTrilha: 60,
      notaFinal: 82,
      ultimoAcesso: '2026-12-01',
      estagnado: false,
    }],
    solicitacoesPendentes: [{
      identificador: '9',
      servidor: 'João Servidor',
      trilha: 'Atendimento',
      justificativa: 'Formação necessária',
    }],
    comparativoTrilhas: [{
      trilha: 'Atendimento',
      matriculas: 3,
      mediaFinal: 82,
      satisfacao: 4.5,
    }],
    visualizacoes: [],
  };
}

describe('Dashboard do gestor', () => {
  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('aplica filtros, apresenta indicadores e persiste uma visualização', async () => {
    const fetchSimulado = vi.fn(async (caminho: string, _opcoes?: RequestInit) => {
      if (caminho === '/backend/autenticacao') {
        return Response.json({ usuario: '1', autorizacoes: ['GESTOR'] });
      }
      if (caminho.startsWith('/backend/cesaredu/dashboard/visualizacoes')) {
        return Response.json({ nome: 'Trimestre', filtros: {}, metaHorasMensais: 20 });
      }
      return Response.json(dashboard());
    });
    vi.stubGlobal('fetch', fetchSimulado);
    const usuario = userEvent.setup();

    renderizarAplicacao('/gestor/dashboard');

    expect(await screen.findByRole('heading', { name: 'Dashboard analítico' })).toBeInTheDocument();
    expect(screen.getByText('Ana Servidora')).toBeInTheDocument();
    expect(screen.getByText('50%')).toBeInTheDocument();
    await usuario.selectOptions(screen.getByLabelText('Trilha / secretaria'), '7');
    await usuario.click(screen.getByRole('button', { name: 'Aplicar filtros' }));

    await waitFor(() => {
      expect(fetchSimulado.mock.calls.some(([url]) => url.includes('trilha=7'))).toBe(true);
    });

    await usuario.type(screen.getByLabelText('Salvar visualização atual'), 'Trimestre');
    await usuario.click(screen.getByRole('button', { name: 'Salvar' }));
    await waitFor(() => {
      const envio = fetchSimulado.mock.calls.find(([url, request]) =>
        url.startsWith('/backend/cesaredu/dashboard/visualizacoes') && request?.method === 'POST',
      );
      expect(envio).toBeDefined();
      expect(JSON.parse(String(envio?.[1]?.body))).toMatchObject({
        nome: 'Trimestre',
        trilha: '7',
        metaHorasMensais: 20,
      });
    });
  });

  it('não permite que outros perfis acessem o dashboard', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async () => Response.json({ usuario: 'servidor', autorizacoes: ['SERVIDOR'] })),
    );

    const roteador = renderizarAplicacao('/gestor/dashboard');

    expect(await screen.findByRole('heading', { name: 'Bem-vindo ao Cesaredu' })).toBeInTheDocument();
    expect(roteador.state.location.pathname).toBe('/inicio');
  });
});
