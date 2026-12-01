import { chamarApi } from '../../d5';

/**
 * Chamadas ao backend da aprendizagem do aluno (AMANDA-F2): matrícula no curso, "Meus cursos", conclusão
 * de aulas, progresso do curso e sequência de dias de estudo. Contém apenas os tipos e as funções de
 * acesso à API; as telas usam estas funções com o TanStack Query.
 */

const MATRICULA_CURSO = '/backend/cesaredu/matricula-curso';
const PROGRESSO_AULA = '/backend/cesaredu/progresso-aula';

export type SituacaoMatricula = 'ATIVA' | 'CONCLUIDA' | 'INATIVA';

/** Maior página que o backend aceita; as telas do aluno carregam tudo de uma vez. */
export const TAMANHO_MAXIMO_PAGINA = 1000;

/** Uma matrícula do aluno, como listada em "Meus cursos". Os identificadores chegam como texto. */
export interface MatriculaCursoProjecao {
  identificador: string;
  curso: string;
  cursoTitulo: string;
  professor: string;
  situacao: SituacaoMatricula;
  percentualConclusao: number;
  /** Total de aulas ativas do curso. */
  totalAulas: number;
}

/** Curso publicado em que o aluno ainda não está matriculado. */
export interface CursoDisponivelProjecao {
  curso: string;
  titulo: string;
  descricao: string;
  professor: string;
  totalAulas: number;
}

/**
 * Uma aula do curso com o progresso do aluno autenticado. `conteudo` é o endereço (URL) do conteúdo da
 * aula, e `dataConclusao` é ISO (`2026-03-10`).
 */
export interface ProgressoAulaProjecao {
  aula: string;
  aulaTitulo: string;
  aulaDescricao: string;
  duracaoMinutos: number;
  conteudo: string;
  moduloTitulo: string;
  posicaoModulo: number;
  posicaoAula: number;
  concluida: boolean;
  dataConclusao: string | null;
}

export interface SequenciaDeEstudo {
  dias: number;
}

/** Parâmetros de paginação e ordenação comuns às pesquisas do backend. */
export interface FiltroPaginado<O extends string> {
  ordenacao?: O;
  descendente?: boolean;
  indicePagina?: number;
  tamanhoPagina?: number;
}

export type OrdenacaoMeusCursos = 'CURSO_TITULO' | 'PERCENTUAL_CONCLUSAO';
export type OrdenacaoAulas = 'POSICAO_MODULO' | 'POSICAO_AULA' | 'TITULO';
export type OrdenacaoCursosDisponiveis = 'TITULO';

export interface FiltroMeusCursos extends FiltroPaginado<OrdenacaoMeusCursos> {
  /** Trecho do título do curso, sem distinguir maiúsculas de minúsculas. */
  cursoTitulo?: string;
}

export type FiltroAulasDoCurso = FiltroPaginado<OrdenacaoAulas>;

export interface FiltroCursosDisponiveis extends FiltroPaginado<OrdenacaoCursosDisponiveis> {
  /** Trecho do título do curso, sem distinguir maiúsculas de minúsculas. */
  titulo?: string;
}

/** Resposta de uma pesquisa: a consulta devolvida pelo backend e a página de resultados. */
export interface ResultadoPesquisa<T> {
  resultado: { projecoes: T[]; total: number };
}

function consulta(parametros: Record<string, string | number | boolean | undefined>): string {
  const busca = new URLSearchParams();
  for (const [nome, valor] of Object.entries(parametros)) {
    if (valor !== undefined) {
      busca.set(nome, String(valor));
    }
  }
  const texto = busca.toString();
  return texto ? `?${texto}` : '';
}

/** Matricula o aluno autenticado no curso. O curso deve estar publicado e a matrícula é única (RN4). */
export function matricularNoCurso(curso: string): Promise<void> {
  return chamarApi(`${MATRICULA_CURSO}/cursos/${encodeURIComponent(curso)}/matricular`, {
    method: 'POST',
  });
}

/** "Meus cursos": as matrículas do aluno autenticado, com o percentual de conclusão. */
export function pesquisarMeusCursos(
  filtro: FiltroMeusCursos = {},
): Promise<ResultadoPesquisa<MatriculaCursoProjecao>> {
  return chamarApi(`${MATRICULA_CURSO}/pesquisa${consulta({ ...filtro })}`);
}

/** Cursos publicados em que o aluno autenticado ainda não está matriculado. */
export function pesquisarCursosDisponiveis(
  filtro: FiltroCursosDisponiveis = {},
): Promise<ResultadoPesquisa<CursoDisponivelProjecao>> {
  return chamarApi(`${MATRICULA_CURSO}/disponiveis${consulta({ ...filtro })}`);
}

/** Conclui uma aula do curso: recalcula o percentual e registra o dia de estudo (RN1, RN2 e RN3). */
export function concluirAula(curso: string, aula: string): Promise<void> {
  return chamarApi(
    `${PROGRESSO_AULA}/cursos/${encodeURIComponent(curso)}/aulas/${encodeURIComponent(aula)}/concluir`,
    { method: 'POST' },
  );
}

/** As aulas ativas do curso, indicando quais o aluno autenticado já concluiu. */
export function pesquisarAulasDoCurso(
  curso: string,
  filtro: FiltroAulasDoCurso = {},
): Promise<ResultadoPesquisa<ProgressoAulaProjecao>> {
  return chamarApi(`${PROGRESSO_AULA}/pesquisa${consulta({ curso, ...filtro })}`);
}

/** Dias consecutivos de estudo do aluno autenticado (RN3). */
export function buscarSequenciaDeEstudo(): Promise<SequenciaDeEstudo> {
  return chamarApi(`${PROGRESSO_AULA}/sequencia`);
}
