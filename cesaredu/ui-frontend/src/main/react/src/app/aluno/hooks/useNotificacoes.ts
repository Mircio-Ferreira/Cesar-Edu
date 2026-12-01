import { useQuery } from '@tanstack/react-query';
import { listarMinhasNotificacoes } from '../../aprendizagem/solicitacao-trilha-api';
import { chavesAluno } from './chaves';

/** As notificações do usuário autenticado, da mais recente para a mais antiga (AMANDA-F1 RN3). */
export function useMinhasNotificacoes() {
  return useQuery({ queryKey: chavesAluno.notificacoes, queryFn: listarMinhasNotificacoes });
}
