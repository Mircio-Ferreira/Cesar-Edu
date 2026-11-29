import { useQuery } from '@tanstack/react-query';
import { listarOutrasTrilhas } from '../../aprendizagem/solicitacao-trilha-api';
import { chavesAluno } from './chaves';

/** Trilhas em que o aluno não tem matrícula ativa, com a situação do pedido dele (AMANDA-F1). */
export function useOutrasTrilhas() {
  return useQuery({ queryKey: chavesAluno.outrasTrilhas, queryFn: listarOutrasTrilhas });
}
