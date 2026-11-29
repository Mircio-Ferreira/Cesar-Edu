import { useMutation, useQueryClient } from '@tanstack/react-query';
import { solicitarAcessoATrilha } from '../../aprendizagem/solicitacao-trilha-api';
import { chavesAluno } from './chaves';

/** Solicita acesso a uma trilha e atualiza a situação do pedido na lista de outras trilhas (AMANDA-F1). */
export function useSolicitarAcesso() {
  const cliente = useQueryClient();
  return useMutation({
    mutationFn: ({ trilha, justificativa }: { trilha: string; justificativa: string }) =>
      solicitarAcessoATrilha(trilha, justificativa),
    onSuccess: () => cliente.invalidateQueries({ queryKey: chavesAluno.outrasTrilhas }),
  });
}
