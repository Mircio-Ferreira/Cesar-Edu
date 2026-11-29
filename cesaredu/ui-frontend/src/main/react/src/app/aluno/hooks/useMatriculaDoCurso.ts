import { useMeusCursos } from './useMeusCursos';

/** A matrícula do aluno no curso, tirada de "Meus cursos"; `undefined` enquanto carrega ou se ele não está matriculado. */
export function useMatriculaDoCurso(curso: string) {
  const meusCursos = useMeusCursos();
  return {
    consulta: meusCursos,
    matricula: meusCursos.data?.find((item) => item.curso === curso),
  };
}
