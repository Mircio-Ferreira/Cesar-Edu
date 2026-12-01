import { useQueries, useQuery } from '@tanstack/react-query';
import { buscarFeed, listarMinhasTrilhas } from '../../aprendizagem/feed-api';
import { chavesAluno } from './chaves';

/** As trilhas em que o servidor tem matrícula ativa, com o gestor responsável (MIRCIO-F3 RN3). */
export function useMinhasTrilhas() {
  return useQuery({ queryKey: chavesAluno.minhasTrilhas, queryFn: listarMinhasTrilhas });
}

/** O feed de avisos de cada trilha informada, na mesma ordem. */
export function useFeedsDasTrilhas(trilhas: string[]) {
  return useQueries({
    queries: trilhas.map((trilha) => ({
      queryKey: chavesAluno.feed(trilha),
      queryFn: () => buscarFeed(trilha),
    })),
  });
}
