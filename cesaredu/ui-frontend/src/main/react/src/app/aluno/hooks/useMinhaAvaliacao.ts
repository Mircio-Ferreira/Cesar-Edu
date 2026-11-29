import { useQuery } from '@tanstack/react-query';
import { buscarMinhaAvaliacao } from '../../aprendizagem/avaliacao-curso-api';
import { chavesAluno } from './chaves';

/** A avaliação que o aluno autenticado fez do curso, se fez (AMANDA-F3). */
export function useMinhaAvaliacao(curso: string) {
  return useQuery({
    queryKey: chavesAluno.minhaAvaliacao(curso),
    queryFn: () => buscarMinhaAvaliacao(curso),
  });
}
