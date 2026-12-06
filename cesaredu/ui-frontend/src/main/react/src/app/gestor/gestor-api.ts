import { chamarApi } from '../../d5';
import type { FiltrosDashboard } from './dashboard-api';

export const FILTROS_GESTOR_INICIAIS: FiltrosDashboard = {
  trilha: '',
  curso: '',
  periodo: '30',
  status: '',
};

export interface SolicitacaoPendente {
  identificador: string;
  servidorId: string;
  servidorNome: string;
  areasOrigem: string[];
  trilhaId: string;
  trilhaNome: string;
  justificativa: string;
}

export class FormatoRespostaApiInvalido extends Error {}

export interface ContaCadastrada {
  usuarioId: string;
  vinculoId: string;
  senhaProvisoria: string;
}

function ehSolicitacaoPendente(valor: unknown): valor is SolicitacaoPendente {
  if (typeof valor !== 'object' || valor === null) return false;
  return (
    'identificador' in valor &&
    typeof valor.identificador === 'string' &&
    'servidorId' in valor &&
    typeof valor.servidorId === 'string' &&
    'servidorNome' in valor &&
    typeof valor.servidorNome === 'string' &&
    'areasOrigem' in valor &&
    Array.isArray(valor.areasOrigem) &&
    valor.areasOrigem.every((area) => typeof area === 'string') &&
    'trilhaId' in valor &&
    typeof valor.trilhaId === 'string' &&
    'trilhaNome' in valor &&
    typeof valor.trilhaNome === 'string' &&
    'justificativa' in valor &&
    typeof valor.justificativa === 'string'
  );
}

export async function buscarSolicitacoesPendentes(): Promise<SolicitacaoPendente[]> {
  const resposta = await chamarApi<unknown>(
    '/backend/cesaredu/solicitacao-acesso-trilha/pendentes',
  );
  if (!Array.isArray(resposta) || !resposta.every(ehSolicitacaoPendente)) {
    throw new FormatoRespostaApiInvalido(
      'O backend devolveu dados incompatíveis ao carregar as solicitações pendentes. Atualize o serviço e tente novamente.',
    );
  }
  return resposta;
}
