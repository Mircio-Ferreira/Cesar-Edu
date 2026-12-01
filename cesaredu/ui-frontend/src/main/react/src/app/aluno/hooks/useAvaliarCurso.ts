import { useMutation, useQueryClient } from '@tanstack/react-query';
import { avaliarCurso } from '../../aprendizagem/avaliacao-curso-api';
import { chavesAluno } from './chaves';

export interface DadosDaAvaliacao {
  nota: number;
  comentario: string;
}

/** Envia ou atualiza a avaliação do curso e refaz a minha avaliação e a média do curso (RN2 e RN3). */
export function useAvaliarCurso(curso: string) {
  const cliente = useQueryClient();
  return useMutation({
    mutationFn: ({ nota, comentario }: DadosDaAvaliacao) =>
      avaliarCurso(curso, nota, comentario.trim() === '' ? undefined : comentario),
    onSuccess: async () => {
      await Promise.all([
        cliente.invalidateQueries({ queryKey: chavesAluno.minhaAvaliacao(curso) }),
        cliente.invalidateQueries({ queryKey: chavesAluno.resumoDoCurso(curso) }),
      ]);
    },
  });
}
