import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import {
  buscarProvaParaResponder,
  buscarTentativa,
  listarTentativas,
  realizarProva,
} from '../../aprendizagem/tentativa-prova-api';
import { chavesAluno } from './chaves';

/** A prova do curso para o servidor matriculado responder, sem o gabarito (MIRCIO-F1 RN7). */
export function useProvaParaResponder(curso: string) {
  return useQuery({
    queryKey: chavesAluno.prova(curso),
    queryFn: () => buscarProvaParaResponder(curso),
    retry: false,
  });
}

/** As tentativas do servidor no curso, da primeira à última. */
export function useTentativas(curso: string) {
  return useQuery({ queryKey: chavesAluno.tentativas(curso), queryFn: () => listarTentativas(curso) });
}

export function useTentativa(identificador: string) {
  return useQuery({
    queryKey: chavesAluno.tentativa(identificador),
    queryFn: () => buscarTentativa(identificador),
  });
}

/** Envia a tentativa e atualiza o número da próxima e o histórico. */
export function useRealizarProva(curso: string) {
  const clienteConsultas = useQueryClient();
  return useMutation({
    mutationFn: (alternativas: number[]) => realizarProva(curso, alternativas),
    onSuccess: async () => {
      await Promise.all([
        clienteConsultas.invalidateQueries({ queryKey: chavesAluno.prova(curso) }),
        clienteConsultas.invalidateQueries({ queryKey: chavesAluno.tentativas(curso) }),
      ]);
    },
  });
}
