import type {
  MatriculaCursoProjecao,
  ProgressoAulaProjecao,
} from '../../aprendizagem/aprendizagem-api';

export type Tom = 'verde' | 'laranja' | 'neutro';
export type SituacaoDaAula = 'CONCLUIDA' | 'EM_ANDAMENTO' | 'NAO_INICIADA';
export type SituacaoDoModulo = 'CONCLUIDO' | 'EM_ANDAMENTO' | 'NAO_INICIADO';

/** Aula do curso numerada como no protótipo ("2.1": segundo módulo, primeira aula) e com a sua situação. */
export interface AulaDoCurso extends ProgressoAulaProjecao {
  numero: string;
  situacao: SituacaoDaAula;
}

export interface ModuloAgrupado {
  numero: number;
  titulo: string;
  aulas: AulaDoCurso[];
  concluidas: number;
  situacao: SituacaoDoModulo;
}

export interface CursoOrganizado {
  modulos: ModuloAgrupado[];
  /** Todas as aulas, na ordem do curso (por módulo e por posição). */
  aulas: AulaDoCurso[];
  totalAulas: number;
  concluidas: number;
  /** Aulas concluídas sobre o total, arredondado para baixo, como o backend calcula. */
  percentual: number;
  /** Primeira aula ainda não concluída, ou `undefined` quando o curso está completo. */
  proxima: AulaDoCurso | undefined;
}

/**
 * Organiza as aulas devolvidas pelo backend, que não vêm agrupadas: ordena por módulo e por posição, agrupa por
 * módulo e define a situação de cada aula. A primeira aula pendente é a "próxima"; ela só é "em andamento" quando
 * o aluno já concluiu alguma aula, senão o curso ainda não foi iniciado.
 */
export function organizarCurso(aulas: readonly ProgressoAulaProjecao[]): CursoOrganizado {
  const ordenadas = [...aulas].sort(
    (a, b) => a.posicaoModulo - b.posicaoModulo || a.posicaoAula - b.posicaoAula,
  );
  const concluidas = ordenadas.filter((aula) => aula.concluida).length;
  const indiceDaProxima = ordenadas.findIndex((aula) => !aula.concluida);

  const porModulo = new Map<number, ProgressoAulaProjecao[]>();
  for (const aula of ordenadas) {
    porModulo.set(aula.posicaoModulo, [...(porModulo.get(aula.posicaoModulo) ?? []), aula]);
  }

  const todas: AulaDoCurso[] = [];
  const modulos: ModuloAgrupado[] = [...porModulo.values()].map((aulasDoModulo, indiceDoModulo) => {
    const numero = indiceDoModulo + 1;
    const doModulo: AulaDoCurso[] = aulasDoModulo.map((aula, indiceDaAula) => {
      const indiceNoCurso = ordenadas.indexOf(aula);
      const situacao: SituacaoDaAula = aula.concluida
        ? 'CONCLUIDA'
        : indiceNoCurso === indiceDaProxima && concluidas > 0
          ? 'EM_ANDAMENTO'
          : 'NAO_INICIADA';
      return { ...aula, numero: `${numero}.${indiceDaAula + 1}`, situacao };
    });
    todas.push(...doModulo);
    const concluidasDoModulo = doModulo.filter((aula) => aula.concluida).length;
    const situacao: SituacaoDoModulo =
      concluidasDoModulo === doModulo.length
        ? 'CONCLUIDO'
        : concluidasDoModulo > 0 || doModulo.some((aula) => aula.situacao === 'EM_ANDAMENTO')
          ? 'EM_ANDAMENTO'
          : 'NAO_INICIADO';
    return {
      numero,
      titulo: doModulo[0]?.moduloTitulo ?? '',
      aulas: doModulo,
      concluidas: concluidasDoModulo,
      situacao,
    };
  });

  return {
    modulos,
    aulas: todas,
    totalAulas: todas.length,
    concluidas,
    percentual: todas.length === 0 ? 0 : Math.floor((concluidas * 100) / todas.length),
    proxima: todas.find((aula) => !aula.concluida),
  };
}

/** Duração para exibição: "12 min", "1h" ou "6h 30min". */
export function formatarDuracao(minutos: number): string {
  if (minutos < 60) {
    return `${minutos} min`;
  }
  const horas = Math.floor(minutos / 60);
  const resto = minutos % 60;
  return resto === 0 ? `${horas}h` : `${horas}h ${resto}min`;
}

/** Data ISO (`2026-03-10`) no formato brasileiro (`10/03/2026`); devolve o texto original se não for ISO. */
export function formatarData(iso: string): string {
  const partes = /^(\d{4})-(\d{2})-(\d{2})$/.exec(iso);
  return partes ? `${partes[3]}/${partes[2]}/${partes[1]}` : iso;
}

/** Soma das durações das aulas, para o cabeçalho do curso. */
export function duracaoTotal(
  aulas: readonly Pick<ProgressoAulaProjecao, 'duracaoMinutos'>[],
): number {
  return aulas.reduce((total, aula) => total + aula.duracaoMinutos, 0);
}

/** Selo de situação do curso na lista "Meus cursos". */
export function situacaoDoCurso(
  matricula: Pick<MatriculaCursoProjecao, 'situacao' | 'percentualConclusao'>,
): { rotulo: string; tom: Tom } {
  if (matricula.situacao === 'CONCLUIDA') {
    return { rotulo: 'Concluído', tom: 'verde' };
  }
  if (matricula.percentualConclusao > 0) {
    return { rotulo: 'Em andamento', tom: 'laranja' };
  }
  return { rotulo: 'Não iniciado', tom: 'neutro' };
}

/** Selo de situação de uma aula na lista do curso. */
export function seloDaAula(situacao: SituacaoDaAula): { rotulo: string; tom: Tom } {
  switch (situacao) {
    case 'CONCLUIDA':
      return { rotulo: 'Concluída', tom: 'verde' };
    case 'EM_ANDAMENTO':
      return { rotulo: 'Em andamento', tom: 'laranja' };
    case 'NAO_INICIADA':
      return { rotulo: 'Não iniciada', tom: 'neutro' };
  }
}

/** Selo de situação de um módulo na lista do curso. */
export function seloDoModulo(situacao: SituacaoDoModulo): { rotulo: string; tom: Tom } | null {
  switch (situacao) {
    case 'CONCLUIDO':
      return { rotulo: 'Concluído', tom: 'verde' };
    case 'EM_ANDAMENTO':
      return { rotulo: 'Em andamento', tom: 'laranja' };
    case 'NAO_INICIADO':
      return null;
  }
}
