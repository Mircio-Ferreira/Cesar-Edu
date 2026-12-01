import { chamarApi } from '../../d5';

/**
 * Chamadas ao backend da realização da prova pelo servidor (MIRCIO-F1 RN7 a RN9). Só tipos e funções de acesso à API;
 * as telas as usam com o TanStack Query. A correção e a nota são do backend: o navegador só confere se todas as
 * questões foram respondidas, para não enviar o que ele recusaria.
 */

const TENTATIVA_PROVA = '/backend/cesaredu/tentativa-prova';

/** Questão como o servidor a vê para responder: sem o gabarito. */
export interface QuestaoParaResponder {
  enunciado: string;
  alternativas: string[];
}

export interface ProvaParaResponder {
  prova: string;
  curso: string;
  notaCorte: number;
  proximaTentativa: number;
  questoes: QuestaoParaResponder[];
}

/** Revisão de uma questão: o que o servidor marcou e a resposta correta, copiados no envio (RN9). */
export interface RespostaDaTentativa {
  enunciado: string;
  marcada: string;
  correta: string;
  acertou: boolean;
}

/** Tentativa enviada. `enviadaEm` e as respostas faltam nas tentativas registradas só com a nota. */
export interface Tentativa {
  identificador: string;
  prova: string;
  numero: number;
  nota: number;
  notaCorteAplicada: number;
  aprovada: boolean;
  acertos: number;
  totalQuestoes: number;
  enviadaEm: string | null;
  respostas: RespostaDaTentativa[];
}

/** Uma alternativa por questão, e nenhuma a menos (RN8). `null` é a questão ainda sem resposta. */
export function todasRespondidas(escolhas: (number | null)[], totalQuestoes: number): boolean {
  return escolhas.length === totalQuestoes && escolhas.every((escolha) => escolha !== null);
}

export function buscarProvaParaResponder(curso: string): Promise<ProvaParaResponder> {
  return chamarApi(`${TENTATIVA_PROVA}/prova?curso=${encodeURIComponent(curso)}`);
}

/** Envia as respostas. As alternativas são numeradas a partir de 1, na ordem das questões. */
export function realizarProva(curso: string, alternativas: number[]): Promise<Tentativa> {
  return chamarApi(`${TENTATIVA_PROVA}/realizar`, { method: 'POST', corpo: { curso, alternativas } });
}

/** As tentativas do servidor no curso, da primeira à última. */
export function listarTentativas(curso: string): Promise<Tentativa[]> {
  return chamarApi(`${TENTATIVA_PROVA}/pesquisa?curso=${encodeURIComponent(curso)}`);
}

export function buscarTentativa(identificador: string): Promise<Tentativa> {
  return chamarApi(`${TENTATIVA_PROVA}/${encodeURIComponent(identificador)}`);
}
