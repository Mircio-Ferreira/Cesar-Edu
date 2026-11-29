import { useMutation, useQueryClient } from '@tanstack/react-query';
import { concluirAula } from '../../aprendizagem/aprendizagem-api';
import { chavesAluno } from './chaves';

/** Conclui uma aula do curso e atualiza as aulas, o percentual dos cursos e a sequência de estudo. */
export function useConcluirAula(curso: string) {
  const cliente = useQueryClient();
  return useMutation({
    mutationFn: (aula: string) => concluirAula(curso, aula),
    onSuccess: async () => {
      await Promise.all([
        cliente.invalidateQueries({ queryKey: chavesAluno.aulas(curso) }),
        cliente.invalidateQueries({ queryKey: chavesAluno.meusCursos }),
        cliente.invalidateQueries({ queryKey: chavesAluno.sequencia }),
      ]);
    },
  });
}
