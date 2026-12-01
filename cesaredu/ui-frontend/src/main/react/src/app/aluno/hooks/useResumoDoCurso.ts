import { useQuery } from '@tanstack/react-query';
import { buscarResumoDoCurso } from '../../aprendizagem/avaliacao-curso-api';
import { chavesAluno } from './chaves';

/** Nota média e total de avaliações do curso (AMANDA-F3 RN3). */
export function useResumoDoCurso(curso: string) {
  return useQuery({
    queryKey: chavesAluno.resumoDoCurso(curso),
    queryFn: () => buscarResumoDoCurso(curso),
  });
}
