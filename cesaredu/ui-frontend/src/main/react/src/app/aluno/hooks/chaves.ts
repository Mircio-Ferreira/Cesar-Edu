/** Chaves das consultas da área do aluno, para invalidar depois de matricular, concluir uma aula ou avaliar. */
export const chavesAluno = {
  meusCursos: ['aluno', 'meus-cursos'] as const,
  cursosDisponiveis: ['aluno', 'cursos-disponiveis'] as const,
  aulas: (curso: string) => ['aluno', 'aulas', curso] as const,
  sequencia: ['aluno', 'sequencia'] as const,
  resumoDoCurso: (curso: string) => ['aluno', 'resumo-avaliacao', curso] as const,
  outrasTrilhas: ['aluno', 'outras-trilhas'] as const,
  notificacoes: ['aluno', 'notificacoes'] as const,
  minhaAvaliacao: (curso: string) => ['aluno', 'minha-avaliacao', curso] as const,
};
