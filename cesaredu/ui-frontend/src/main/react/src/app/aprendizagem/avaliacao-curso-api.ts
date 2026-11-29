import { chamarApi } from '../../d5';

/**
 * Chamadas ao backend da avaliação do curso pelo aluno (AMANDA-F3): enviar a nota e o comentário, consultar a minha
 * avaliação e a nota média do curso. Contém apenas os tipos e as funções de acesso à API; as telas usam estas
 * funções com o TanStack Query.
 */

const AVALIACAO_CURSO = '/backend/cesaredu/avaliacao-curso';

/** Nota em estrelas e tamanho do comentário (AMANDA-F3). */
export const NOTA_MINIMA = 1;
export const NOTA_MAXIMA = 5;
export const COMENTARIO_MAXIMO = 1000;

/** Avaliação do aluno autenticado; sem avaliação, `avaliada` é falso e `nota` e `comentario` são nulos. */
export interface MinhaAvaliacaoProjecao {
  avaliada: boolean;
  nota: number | null;
  comentario: string | null;
}

/** Nota média e total de avaliações do curso; sem avaliações, ambos são 0. */
export interface ResumoAvaliacaoProjecao {
  media: number;
  total: number;
}

/**
 * Confere a avaliação no navegador com a mesma regra do backend: nota inteira de 1 a 5 e comentário de até 1000
 * caracteres, descartando os espaços das pontas. O backend continua sendo quem decide; isto só evita enviar um
 * pedido que ele recusaria.
 */
export function avaliacaoValida(nota: number, comentario: string): boolean {
  return (
    Number.isInteger(nota) &&
    nota >= NOTA_MINIMA &&
    nota <= NOTA_MAXIMA &&
    comentario.trim().length <= COMENTARIO_MAXIMO
  );
}

/**
 * Avalia o curso, ou atualiza a avaliação que o aluno já fez (RN2). Exige matrícula ativa ou concluída (RN1); a
 * média do curso é recalculada depois (RN3). O comentário é opcional.
 */
export function avaliarCurso(curso: string, nota: number, comentario?: string): Promise<MinhaAvaliacaoProjecao> {
  return chamarApi(`${AVALIACAO_CURSO}/cursos/${encodeURIComponent(curso)}/avaliar`, {
    method: 'POST',
    corpo: comentario === undefined ? { nota } : { nota, comentario },
  });
}

/** Avaliação do aluno autenticado para o curso. */
export function buscarMinhaAvaliacao(curso: string): Promise<MinhaAvaliacaoProjecao> {
  return chamarApi(`${AVALIACAO_CURSO}/cursos/${encodeURIComponent(curso)}/minha`);
}

/** Nota média e total de avaliações do curso. */
export function buscarResumoDoCurso(curso: string): Promise<ResumoAvaliacaoProjecao> {
  return chamarApi(`${AVALIACAO_CURSO}/cursos/${encodeURIComponent(curso)}/resumo`);
}
