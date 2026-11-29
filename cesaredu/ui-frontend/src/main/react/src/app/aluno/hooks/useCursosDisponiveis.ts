import { useQuery } from '@tanstack/react-query';
import {
  pesquisarCursosDisponiveis,
  TAMANHO_MAXIMO_PAGINA,
} from '../../aprendizagem/aprendizagem-api';
import { chavesAluno } from './chaves';

/** Cursos publicados que o aluno ainda não iniciou. */
export function useCursosDisponiveis() {
  return useQuery({
    queryKey: chavesAluno.cursosDisponiveis,
    queryFn: async () =>
      (
        await pesquisarCursosDisponiveis({
          ordenacao: 'TITULO',
          tamanhoPagina: TAMANHO_MAXIMO_PAGINA,
        })
      ).resultado.projecoes,
  });
}
