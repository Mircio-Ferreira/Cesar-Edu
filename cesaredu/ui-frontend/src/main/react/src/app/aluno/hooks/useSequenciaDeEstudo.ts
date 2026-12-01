import { useQuery } from '@tanstack/react-query';
import { buscarSequenciaDeEstudo } from '../../aprendizagem/aprendizagem-api';
import { chavesAluno } from './chaves';

/** Dias consecutivos de estudo do aluno autenticado. */
export function useSequenciaDeEstudo() {
  return useQuery({ queryKey: chavesAluno.sequencia, queryFn: buscarSequenciaDeEstudo });
}
