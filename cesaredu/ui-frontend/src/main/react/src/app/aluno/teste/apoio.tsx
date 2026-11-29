import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { render } from '@testing-library/react';
import type { ReactElement } from 'react';
import { createMemoryRouter, type RouteObject } from 'react-router';
import { RouterProvider } from 'react-router/dom';
import type {
  CursoDisponivelProjecao,
  MatriculaCursoProjecao,
  ProgressoAulaProjecao,
} from '../../aprendizagem/aprendizagem-api';

/** Apoio dos testes da área do aluno: dados de exemplo e renderização com consultas e roteador. */

export function aulaDeExemplo(parcial: Partial<ProgressoAulaProjecao> = {}): ProgressoAulaProjecao {
  return {
    aula: '1',
    aulaTitulo: 'Aula',
    aulaDescricao: 'Descrição da aula',
    duracaoMinutos: 10,
    conteudo: 'https://exemplo.com/aula',
    moduloTitulo: 'Módulo',
    posicaoModulo: 1,
    posicaoAula: 1,
    concluida: false,
    dataConclusao: null,
    ...parcial,
  };
}

export function matriculaDeExemplo(
  parcial: Partial<MatriculaCursoProjecao> = {},
): MatriculaCursoProjecao {
  return {
    identificador: '1',
    curso: '12',
    cursoTitulo: 'Licitações',
    professor: 'professor',
    situacao: 'ATIVA',
    percentualConclusao: 25,
    totalAulas: 4,
    ...parcial,
  };
}

export function cursoDisponivelDeExemplo(
  parcial: Partial<CursoDisponivelProjecao> = {},
): CursoDisponivelProjecao {
  return {
    curso: '20',
    titulo: 'Contratos',
    descricao: 'Sobre contratos administrativos',
    professor: 'professor',
    totalAulas: 9,
    ...parcial,
  };
}

/** Pesquisa paginada no formato do backend. */
export function pesquisa<T>(projecoes: T[]) {
  return { resultado: { projecoes, total: projecoes.length } };
}

/** Resposta JSON simulada do `fetch`. */
export function json(corpo: unknown, status = 200) {
  return Response.json(corpo, { status });
}

/** Renderiza as rotas dadas, em um roteador em memória, com um cliente de consultas novo (sem repetir tentativas). */
export function renderizarRotas(rotas: RouteObject[], caminho: string) {
  const cliente = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  const roteador = createMemoryRouter(rotas, { initialEntries: [caminho] });
  render(
    <QueryClientProvider client={cliente}>
      <RouterProvider router={roteador} />
    </QueryClientProvider>,
  );
  return roteador;
}

/** Renderiza um único elemento dentro de uma rota. */
export function renderizarPagina(elemento: ReactElement, caminho = '/', padrao = '/') {
  return renderizarRotas([{ path: padrao, element: elemento }], caminho);
}
