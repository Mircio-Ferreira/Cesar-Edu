import { queryOptions } from '@tanstack/react-query';
import { chamarApi } from '../../../d5';

/**
 * Chamadas ao backend das telas do professor: cursos, módulos, aulas, materiais, prova e comentários
 * (GABRIEL-F1 a F4, MIRCIO-F1 e MIRCIO-F2). Só tipos, consultas (`queryOptions`) e funções de acesso à API; as
 * telas as usam com o TanStack Query. As regras de negócio são do backend; as conferências daqui só evitam
 * pedidos que ele recusaria.
 */

export type SituacaoCurso = 'RASCUNHO' | 'PUBLICADO' | 'ARQUIVADO';
export type TipoMaterial = 'ARQUIVO' | 'LINK_EXTERNO' | 'VIDEO_COMPLEMENTAR';

export interface CursoProfessor {
  identificador: number;
  titulo: string;
  descricao: string;
  situacao: SituacaoCurso;
  professorResponsavel: string;
  quantidadeModulos: number;
  quantidadeAulas: number;
  duracaoMinutos: number;
  quantidadeAlunos: number;
}

export interface ModuloProfessor {
  identificador: number;
  curso: number;
  titulo: string;
  descricao: string;
  posicao: number;
  quantidadeAulas: number;
  duracaoMinutos: number;
}

export interface AulaProfessor {
  identificador: number;
  modulo: number;
  titulo: string;
  descricao: string;
  duracaoMinutos: number;
  conteudo: string;
  posicao: number;
  situacao: 'ATIVA' | 'DESATIVADA';
}

export interface MaterialProfessor {
  identificador: number;
  aula: number;
  titulo: string;
  descricao: string;
  tipo: TipoMaterial;
  referencia: string;
  nomeArquivo: string | null;
  tamanhoBytes: number | null;
}

export interface ProvaDoCurso {
  identificador: string;
  curso: string;
  cursoTitulo: string;
  notaCorte: number;
  quantidadeQuestoes: number;
}

export interface DesempenhoDaProva {
  alunosQueFizeram: number;
  aprovacaoPrimeiraTentativa: number;
  /** Média das notas, de 0 a 100. */
  mediaNotas: number;
}

export interface AlternativaDaProva {
  texto: string;
  correta: boolean;
}

export interface QuestaoDaProva {
  enunciado: string;
  alternativas: AlternativaDaProva[];
}

export interface ProvaRecurso {
  identificador: string | null;
  curso: string;
  notaCorte: number;
  questoes: QuestaoDaProva[];
}

export interface ComentarioDaAula {
  identificador: string;
  aula: string;
  autor: string;
  autorNome: string | null;
  comentarioPai: string | null;
  conteudo: string;
  editado: boolean;
  instante: string;
  professor: boolean;
  quantidadeRespostas: number;
}

interface ResultadoPesquisa<T> {
  resultado: { projecoes: T[]; total: number };
}

/** Maior página que o backend aceita; as telas do professor carregam tudo de uma vez. */
const TAMANHO_PAGINA = 1000;

async function pesquisar<T>(recurso: string, filtro: Record<string, string>): Promise<T[]> {
  const busca = new URLSearchParams({ ...filtro, tamanhoPagina: String(TAMANHO_PAGINA) });
  const resposta = await chamarApi<ResultadoPesquisa<T>>(`/backend/${recurso}/pesquisa?${busca}`);
  return resposta.resultado.projecoes;
}

function id(valor: number | string): string {
  return encodeURIComponent(String(valor));
}

// ----- Consultas -----

export const consultaMeusCursos = queryOptions({
  queryKey: ['professor', 'cursos'],
  queryFn: () => pesquisar<CursoProfessor>('cursos', { ordenacao: 'TITULO' }),
});

export function consultaCurso(curso: string) {
  return queryOptions({
    queryKey: ['professor', 'curso', curso],
    queryFn: async () => {
      const cursos = await pesquisar<CursoProfessor>('cursos', { identificador: curso });
      const encontrado = cursos[0];
      if (!encontrado) {
        throw new Error('Curso não encontrado');
      }
      return encontrado;
    },
  });
}

export function consultaModulos(curso: string) {
  return queryOptions({
    queryKey: ['professor', 'modulos', curso],
    queryFn: () => pesquisar<ModuloProfessor>('modulos', { curso, ordenacao: 'POSICAO' }),
  });
}

export function consultaAulas(modulo: string) {
  return queryOptions({
    queryKey: ['professor', 'aulas', modulo],
    queryFn: () =>
      pesquisar<AulaProfessor>('aulas', { modulo, ordenacao: 'POSICAO', situacao: 'ATIVA' }),
  });
}

export function consultaMateriais(aula: string) {
  return queryOptions({
    queryKey: ['professor', 'materiais', aula],
    queryFn: () => pesquisar<MaterialProfessor>('materiais', { aula, ordenacao: 'TITULO' }),
  });
}

/** A prova do curso, ou `null` quando o curso ainda não tem (cada curso tem no máximo uma). */
export function consultaProvaDoCurso(curso: string) {
  return queryOptions({
    queryKey: ['professor', 'prova-do-curso', curso],
    queryFn: async () => {
      const provas = await pesquisar<ProvaDoCurso>('cesaredu/prova', { curso });
      return provas[0] ?? null;
    },
  });
}

/** A prova completa, com as questões e o gabarito, lida pela operação de alteração. */
export function consultaProva(prova: string) {
  return queryOptions({
    queryKey: ['professor', 'prova', prova],
    queryFn: async () => {
      const resposta = await chamarApi<{ agregado: ProvaRecurso }>(
        `/backend/cesaredu/prova/${id(prova)}/alteracao`,
      );
      return resposta.agregado;
    },
  });
}

export function consultaDesempenho(prova: string) {
  return queryOptions({
    queryKey: ['professor', 'desempenho', prova],
    queryFn: () => chamarApi<DesempenhoDaProva>(`/backend/cesaredu/prova/${id(prova)}/desempenho`),
  });
}

/** Comentários da aula (sem respostas), do mais antigo ao mais recente. */
export function consultaComentarios(aula: string) {
  return queryOptions({
    queryKey: ['professor', 'comentarios', aula],
    queryFn: () =>
      pesquisar<ComentarioDaAula>('cesaredu/comentario', { aula, ordenacao: 'INSTANTE' }),
  });
}

/** Respostas de um comentário, por ordem de data. */
export function consultaRespostas(aula: string, pai: string) {
  return queryOptions({
    queryKey: ['professor', 'respostas', aula, pai],
    queryFn: () =>
      pesquisar<ComentarioDaAula>('cesaredu/comentario', { aula, pai, ordenacao: 'INSTANTE' }),
  });
}

// ----- Ações -----

function salvar(recurso: string, identificador: string | null, corpo: unknown): Promise<void> {
  const acao = identificador ? `${id(identificador)}/alterar` : 'incluir';
  return chamarApi(`/backend/${recurso}/${acao}`, { method: 'POST', corpo });
}

function apagar(recurso: string, identificador: number | string, acao: string): Promise<void> {
  return chamarApi(`/backend/${recurso}/${id(identificador)}/${acao}`, { method: 'POST' });
}

export interface DadosDoCurso {
  titulo: string;
  descricao: string;
  situacao: SituacaoCurso;
}

/** Cria o curso (o professor responsável é sempre quem o cria) ou altera o existente. */
export function salvarCurso(curso: CursoProfessor | null, dados: DadosDoCurso, professor: string) {
  return salvar('cursos', curso ? String(curso.identificador) : null, {
    identificador: curso ? String(curso.identificador) : null,
    ...dados,
    professorResponsavel: curso?.professorResponsavel ?? professor,
  });
}

/** O backend exclui o curso sem histórico e arquiva o que tem matrículas, progresso ou certificados. */
export const removerCurso = (curso: number) => apagar('cursos', curso, 'remover');

export interface DadosDoModulo {
  titulo: string;
  descricao: string;
}

/** A posição de um módulo novo é a próxima do curso e não muda depois (protótipo: "Ordem automática"). */
export function salvarModulo(
  modulo: ModuloProfessor | null,
  curso: string,
  dados: DadosDoModulo,
  proximaPosicao: number,
) {
  return salvar('modulos', modulo ? String(modulo.identificador) : null, {
    identificador: modulo ? String(modulo.identificador) : null,
    curso,
    ...dados,
    posicao: modulo?.posicao ?? proximaPosicao,
  });
}

export const excluirModulo = (modulo: number) => apagar('modulos', modulo, 'excluir');

export interface DadosDaAula {
  titulo: string;
  descricao: string;
  duracaoMinutos: number;
  conteudo: string;
}

export function salvarAula(
  aula: AulaProfessor | null,
  modulo: string,
  dados: DadosDaAula,
  proximaPosicao: number,
) {
  return salvar('aulas', aula ? String(aula.identificador) : null, {
    identificador: aula ? String(aula.identificador) : null,
    modulo,
    ...dados,
    posicao: aula?.posicao ?? proximaPosicao,
    situacao: 'ATIVA',
  });
}

/** O backend exclui a aula sem progresso e a desativa quando há progresso de servidores. */
export const removerAula = (aula: number) => apagar('aulas', aula, 'remover');

export interface DadosDoMaterial {
  titulo: string;
  descricao: string;
  tipo: TipoMaterial;
  referencia: string;
}

/** Envia o arquivo do material e devolve a referência com que o material é gravado. */
export async function enviarArquivo(aula: string, arquivo: File): Promise<string> {
  const formulario = new FormData();
  formulario.append('aula', aula);
  formulario.append('arquivo', arquivo);
  const resposta = await chamarApi<{ referencia: string }>('/backend/materiais/arquivos', {
    method: 'POST',
    corpo: formulario,
  });
  return resposta.referencia;
}

export function salvarMaterial(
  material: MaterialProfessor | null,
  aula: string,
  dados: DadosDoMaterial,
) {
  return salvar('materiais', material ? String(material.identificador) : null, {
    identificador: material ? String(material.identificador) : null,
    aula,
    ...dados,
  });
}

export const excluirMaterial = (material: number) => apagar('materiais', material, 'excluir');

export const incluirProva = (prova: ProvaRecurso) => salvar('cesaredu/prova', null, prova);
export const alterarProva = (identificador: string, prova: ProvaRecurso) =>
  salvar('cesaredu/prova', identificador, prova);
export const excluirProva = (identificador: string) =>
  apagar('cesaredu/prova', identificador, 'excluir');

/** Publica um comentário da aula ou, havendo o comentário pai, uma resposta (um único nível). */
export function publicarComentario(
  aula: string,
  autor: string,
  conteudo: string,
  comentarioPai?: string,
): Promise<void> {
  return chamarApi('/backend/cesaredu/comentario/incluir', {
    method: 'POST',
    corpo: { aula, autor, comentarioPai, conteudo, editado: false },
  });
}

/** Troca só o conteúdo; a mensagem passa a exibir o selo "editado". */
export function editarComentario(
  comentario: Pick<ComentarioDaAula, 'identificador' | 'aula' | 'autor' | 'comentarioPai'>,
  conteudo: string,
): Promise<void> {
  return chamarApi(`/backend/cesaredu/comentario/${id(comentario.identificador)}/alterar`, {
    method: 'POST',
    corpo: {
      identificador: comentario.identificador,
      aula: comentario.aula,
      autor: comentario.autor,
      comentarioPai: comentario.comentarioPai ?? undefined,
      conteudo,
      editado: false,
    },
  });
}

export const excluirComentario = (identificador: string) =>
  apagar('cesaredu/comentario', identificador, 'excluir');
