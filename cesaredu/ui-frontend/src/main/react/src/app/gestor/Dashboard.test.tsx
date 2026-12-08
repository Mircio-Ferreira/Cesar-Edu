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
    evolucao: [
      { mes: '2026-10', matriculasNovas: 1, aulasConcluidas: 2, horasConcluidas: 10 },
      { mes: '2026-11', matriculasNovas: 3, aulasConcluidas: 1, horasConcluidas: 20 },
      { mes: '2026-12', matriculasNovas: 2, aulasConcluidas: 4, horasConcluidas: 6 },
    ],
    resumoCursos: [{
      identificador: '12',
      titulo: 'Serviço público',
      matriculas: 3,
      mediaFinal: 82,
      indiceReprovacao: 25,
      aprovacaoPrimeiraTentativa: 75,
      naoIniciadas: 1,
      emAndamento: 1,
      concluidas: 1,
    }],
    notasFinais: [82],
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
    const dados = dashboard();
    dados.metaHorasMensais = 0;
    const fetchSimulado = vi.fn(async (caminho: string, _opcoes?: RequestInit) => {
      if (caminho === '/backend/autenticacao') {
        return Response.json({ usuario: '1', autorizacoes: ['GESTOR'] });
      }
      if (caminho.startsWith('/backend/cesaredu/dashboard/visualizacoes')) {
        return Response.json({
          nome: 'Trimestre',
          filtros: {},
          metaHorasMensais: 20,
          layout: '{"coluna":"nota","direcao":"desc"}',
        });
      }
      return Response.json(dados);
    });
    vi.stubGlobal('fetch', fetchSimulado);
    const usuario = userEvent.setup();

    renderizarAplicacao('/gestor/dashboard');

    expect(await screen.findByRole('heading', { name: 'Dashboard' })).toBeInTheDocument();
    expect(await screen.findByText('Ana Servidora')).toBeInTheDocument();
    expect(screen.getByText('50%')).toBeInTheDocument();
    expect(screen.getByText('1 de 3 matrículas concluídas')).toBeInTheDocument();
    expect(screen.getByText('Taxa de evasão')).toBeInTheDocument();
    expect(screen.getByText('Meta de dezembro de 2026:')).toBeInTheDocument();
    const campoMeta = screen.getByRole('spinbutton', { name: /Meta de dezembro de 2026:/ });
    expect(campoMeta).toHaveValue(20);
    expect(screen.getByText(/Faltam 14 h para a meta · .*média dos 3 meses anteriores: 15 h .*meta sugerida: média \+ 10%/))
      .toBeInTheDocument();
    expect(screen.getByRole('img', { name: 'Matrículas novas e aulas concluídas nos últimos doze meses' }))
      .toBeInTheDocument();
    const linhas = document.querySelectorAll('.dashboard-chart path.line-enrollments, .dashboard-chart path.line-completions');
    expect(linhas).toHaveLength(2);
    linhas.forEach((linha) => expect(linha.getAttribute('d')).toMatch(/C/));
    expect(document.querySelectorAll('.dashboard-chart circle')).toHaveLength(0);
    await usuario.selectOptions(screen.getByLabelText('Trilha'), '7');
    await usuario.click(screen.getByRole('button', { name: 'Aplicar filtros' }));

    await waitFor(() => {
      expect(fetchSimulado.mock.calls.some(([url]) => url.includes('trilha=7'))).toBe(true);
    });

    const metaAtualizada = screen.getByRole('spinbutton', { name: /Meta de dezembro de 2026:/ });
    await usuario.clear(metaAtualizada);
    await usuario.type(metaAtualizada, '20');
    await usuario.click(screen.getByRole('button', { name: 'Salvar visualização' }));
    await usuario.type(screen.getByLabelText('Nome da visualização'), 'Trimestre');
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
        layout: '{"coluna":"avanco","direcao":"desc"}',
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

  it('pagina a lista de servidores', async () => {
    const dados = dashboard();
    dados.servidores = Array.from({ length: 11 }, (_, indice) => ({
      identificador: String(indice + 1),
      nome: `Servidor ${String(indice + 1).padStart(2, '0')}`,
      secretaria: 'Atendimento',
      status: 'Em Andamento',
      avancoTrilha: indice,
      notaFinal: 80,
      ultimoAcesso: '2026-12-01',
      estagnado: false,
    }));
    vi.stubGlobal(
      'fetch',
      vi.fn(async (caminho: string) => caminho === '/backend/autenticacao'
        ? Response.json({ usuario: '1', autorizacoes: ['GESTOR'] })
        : Response.json(dados)),
    );
    const usuario = userEvent.setup();

    renderizarAplicacao('/gestor/dashboard');

    expect(await screen.findByText('Servidor 11')).toBeInTheDocument();
    expect(screen.queryByText('Servidor 01')).not.toBeInTheDocument();
    expect(screen.getByText('Mostrando 1–10 de 11 servidores')).toBeInTheDocument();

    await usuario.click(screen.getByRole('button', { name: 'Próxima' }));

    expect(await screen.findByText('Servidor 01')).toBeInTheDocument();
    expect(screen.getByText('Mostrando 11–11 de 11 servidores')).toBeInTheDocument();
  });
});
