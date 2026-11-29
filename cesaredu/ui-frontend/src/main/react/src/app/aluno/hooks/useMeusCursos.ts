import { useQuery } from '@tanstack/react-query';
import { pesquisarMeusCursos, TAMANHO_MAXIMO_PAGINA } from '../../aprendizagem/aprendizagem-api';
import { chavesAluno } from './chaves';

/** As matrículas do aluno autenticado, com o percentual de cada curso. */
export function useMeusCursos() {
  return useQuery({
    queryKey: chavesAluno.meusCursos,
    queryFn: async () =>
      (
        await pesquisarMeusCursos({
          ordenacao: 'CURSO_TITULO',
          tamanhoPagina: TAMANHO_MAXIMO_PAGINA,
        })
      ).resultado.projecoes,
  });
}
