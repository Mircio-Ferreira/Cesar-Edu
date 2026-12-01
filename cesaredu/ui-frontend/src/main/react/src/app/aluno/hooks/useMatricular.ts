import { useMutation, useQueryClient } from '@tanstack/react-query';
import { matricularNoCurso } from '../../aprendizagem/aprendizagem-api';
import { chavesAluno } from './chaves';

/** Matricula o aluno em um curso e atualiza "Meus cursos" e a lista de cursos disponíveis. */
export function useMatricular() {
  const cliente = useQueryClient();
  return useMutation({
    mutationFn: (curso: string) => matricularNoCurso(curso),
    onSuccess: async () => {
      await Promise.all([
        cliente.invalidateQueries({ queryKey: chavesAluno.meusCursos }),
        cliente.invalidateQueries({ queryKey: chavesAluno.cursosDisponiveis }),
      ]);
    },
  });
}
