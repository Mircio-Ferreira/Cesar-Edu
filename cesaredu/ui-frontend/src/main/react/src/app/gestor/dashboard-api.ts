import { chamarApi } from '../../d5';

export interface FiltrosDashboard {
  trilha: string;
  curso: string;
  periodo: '30' | '90' | 'ano' | 'todos';
  status: '' | 'nao_iniciado' | 'andamento' | 'concluido';
}

export interface DashboardDados {
  trilhas: { identificador: string; nome: string }[];
  cursos: { identificador: string; titulo: string; trilhaIdentificador: string; trilha: string }[];
  indicadores: {
    servidoresAtivos: number;
    taxaConclusao: number;
    aprovacaoPrimeiraTentativa: number;
    evasao: number;
  };
  horasConcluidasMes: number;
  metaHorasMensais: number;
  evolucao: {
    mes: string;
    matriculasNovas: number;
    aulasConcluidas: number;
    horasConcluidas: number;
  }[];
  resumoCursos: {
    identificador: string;
    titulo: string;
    matriculas: number;
    mediaFinal: number;
    indiceReprovacao: number;
    aprovacaoPrimeiraTentativa: number;
    naoIniciadas: number;
    emAndamento: number;
    concluidas: number;
  }[];
  notasFinais: number[];
  servidores: {
    identificador: string;
    nome: string;
    secretaria: string;
    status: string;
    avancoTrilha: number;
    notaFinal: number;
    ultimoAcesso: string | null;
    estagnado: boolean;
  }[];
  solicitacoesPendentes: {
    identificador: string;
    servidor: string;
    trilha: string;
    justificativa: string;
  }[];
  comparativoTrilhas: {
    trilha: string;
    matriculas: number;
    mediaFinal: number;
    satisfacao: number;
  }[];
  visualizacoes: DashboardVisualizacao[];
}

export interface DashboardVisualizacao {
  nome: string;
  filtros: FiltrosDashboard;
  metaHorasMensais: number;
  layout: string;
}

export interface DashboardAuditoria {
  instante: string;
  parametros: string;
  tempoRespostaMilissegundos: number;
}

const BASE = '/backend/cesaredu/dashboard';

function queryString(filtros: FiltrosDashboard): string {
  const parametros = new URLSearchParams();
  Object.entries(filtros).forEach(([chave, valor]) => {
    if (valor) parametros.set(chave, valor);
  });
  const serializado = parametros.toString();
  return serializado ? `?${serializado}` : '';
}

export function consultarDashboard(filtros: FiltrosDashboard): Promise<DashboardDados> {
  return chamarApi<DashboardDados>(`${BASE}${queryString(filtros)}`);
}

export function listarAuditoria(): Promise<DashboardAuditoria[]> {
  return chamarApi<DashboardAuditoria[]>(`${BASE}/auditoria`);
}

export function salvarVisualizacao(
  nome: string,
  filtros: FiltrosDashboard,
  metaHorasMensais: number,
  layout: string,
): Promise<DashboardVisualizacao> {
  return chamarApi<DashboardVisualizacao>(`${BASE}/visualizacoes`, {
    method: 'POST',
    corpo: { nome, ...filtros, metaHorasMensais, layout },
  });
}
