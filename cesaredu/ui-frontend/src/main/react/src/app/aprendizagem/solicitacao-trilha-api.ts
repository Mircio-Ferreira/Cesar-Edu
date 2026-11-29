import { chamarApi } from '../../d5';

/**
 * Chamadas ao backend da solicitação de acesso a trilhas pelo aluno (AMANDA-F1): as trilhas que ele pode solicitar,
 * o pedido em si e as notificações que o gestor da trilha recebe. Contém apenas os tipos e as funções de acesso à
 * API; as telas usam estas funções com o TanStack Query.
 */

const OUTRA_TRILHA = '/backend/cesaredu/outra-trilha';
const SOLICITACAO_ACESSO_TRILHA = '/backend/cesaredu/solicitacao-acesso-trilha';
const NOTIFICACAO = '/backend/cesaredu/notificacao';

/** Tamanho da justificativa do pedido, sem contar os espaços das pontas (AMANDA-F1 RN2). */
export const JUSTIFICATIVA_MINIMO = 10;
export const JUSTIFICATIVA_MAXIMO = 500;

/** Situação do pedido do aluno a uma trilha em que ele ainda não tem matrícula ativa. */
export type SituacaoDoPedido = 'DISPONIVEL' | 'PENDENTE' | 'REJEITADA';

/** Trilha que o aluno pode solicitar, com a situação do pedido dele. Os identificadores chegam como texto. */
export interface OutraTrilhaProjecao {
  trilha: string;
  nome: string;
  situacaoDoPedido: SituacaoDoPedido;
}

export type SituacaoDaSolicitacao = 'PENDENTE' | 'APROVADA' | 'REJEITADA';

/** Pedido registrado, como o backend devolve ao solicitar. */
export interface SolicitacaoAcessoTrilhaProjecao {
  identificador: string;
  servidorId: string;
  trilhaId: string;
  justificativa: string;
  situacao: SituacaoDaSolicitacao;
  parecer: string | null;
}

/** Aviso ao usuário; `instante` é ISO-8601 (`2026-03-10T12:00:00Z`). */
export interface NotificacaoProjecao {
  identificador: string;
  mensagem: string;
  instante: string;
  lida: boolean;
}

/**
 * Confere a justificativa no navegador com a mesma regra do backend: de 10 a 500 caracteres, descartando os espaços
 * das pontas. O backend continua sendo quem decide; isto só evita enviar um pedido que ele recusaria.
 */
export function justificativaValida(texto: string): boolean {
  const tamanho = texto.trim().length;
  return tamanho >= JUSTIFICATIVA_MINIMO && tamanho <= JUSTIFICATIVA_MAXIMO;
}

/** Trilhas em que o aluno autenticado não tem matrícula ativa, por nome, com a situação do pedido dele. */
export function listarOutrasTrilhas(): Promise<OutraTrilhaProjecao[]> {
  return chamarApi(OUTRA_TRILHA);
}

/** Solicita acesso a uma trilha. O gestor dela é notificado (RN3); a justificativa é validada pelo backend (RN2). */
export function solicitarAcessoATrilha(
  trilha: string,
  justificativa: string,
): Promise<SolicitacaoAcessoTrilhaProjecao> {
  return chamarApi(`${SOLICITACAO_ACESSO_TRILHA}/solicitar`, {
    method: 'POST',
    corpo: { trilha, justificativa },
  });
}

/** Notificações do usuário autenticado, da mais recente para a mais antiga. */
export function listarMinhasNotificacoes(): Promise<NotificacaoProjecao[]> {
  return chamarApi(`${NOTIFICACAO}/minhas`);
}
