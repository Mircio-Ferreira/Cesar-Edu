import { QueryClientProvider } from '@tanstack/react-query';
import { render } from '@testing-library/react';
import { createMemoryRouter } from 'react-router';
import { RouterProvider } from 'react-router/dom';
import { clienteConsultas } from '../../../d5';
import { rotas } from '../../rotas';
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

/** Responde ao `fetch` por prefixo de endereço; o que não está no mapa devolve 404. */
export function simularBackend(respostas: Record<string, () => Response>) {
  const fetchSimulado = vi.fn(async (caminho: string, _opcoes?: RequestInit) => {
    const chave = Object.keys(respostas).find((prefixo) => caminho.startsWith(prefixo));
    return chave ? respostas[chave]!() : new Response(null, { status: 404 });
  });
  vi.stubGlobal('fetch', fetchSimulado);
  return fetchSimulado;
}

/** Renderiza a aplicação inteira (as rotas reais) em um roteador em memória, no caminho dado. */
export function renderizarAplicacao(caminho: string) {
  const roteador = createMemoryRouter(rotas, { initialEntries: [caminho] });
  render(
    <QueryClientProvider client={clienteConsultas}>
      <RouterProvider router={roteador} />
    </QueryClientProvider>,
  );
  return roteador;
}
