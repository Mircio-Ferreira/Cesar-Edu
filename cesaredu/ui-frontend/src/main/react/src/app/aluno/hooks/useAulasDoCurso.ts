import { useQuery } from '@tanstack/react-query';
import { pesquisarAulasDoCurso, TAMANHO_MAXIMO_PAGINA } from '../../aprendizagem/aprendizagem-api';
import { organizarCurso } from '../modelo/aulas';
import { chavesAluno } from './chaves';

/** As aulas do curso já agrupadas em módulos, com a situação de cada uma para o aluno autenticado. */
export function useAulasDoCurso(curso: string) {
  return useQuery({
    queryKey: chavesAluno.aulas(curso),
    queryFn: async () =>
      (await pesquisarAulasDoCurso(curso, { tamanhoPagina: TAMANHO_MAXIMO_PAGINA })).resultado
        .projecoes,
    select: organizarCurso,
  });
}
