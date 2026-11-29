import { aulaDeExemplo } from '../teste/apoio';
import {
  duracaoTotal,
  formatarData,
  formatarDuracao,
  organizarCurso,
  seloDaAula,
  seloDoModulo,
  situacaoDoCurso,
} from './aulas';

const curso = [
  aulaDeExemplo({
    aula: '4',
    aulaTitulo: 'D',
    moduloTitulo: 'Comunicação',
    posicaoModulo: 2,
    posicaoAula: 2,
  }),
  aulaDeExemplo({
    aula: '1',
    aulaTitulo: 'A',
    moduloTitulo: 'Fundamentos',
    posicaoModulo: 1,
    posicaoAula: 1,
  }),
  aulaDeExemplo({
    aula: '3',
    aulaTitulo: 'C',
    moduloTitulo: 'Comunicação',
    posicaoModulo: 2,
    posicaoAula: 1,
  }),
  aulaDeExemplo({
    aula: '2',
    aulaTitulo: 'B',
    moduloTitulo: 'Fundamentos',
    posicaoModulo: 1,
    posicaoAula: 2,
  }),
];

function comConcluidas(...concluidas: string[]) {
  return curso.map((aula) => ({ ...aula, concluida: concluidas.includes(aula.aula) }));
}

describe('organizarCurso', () => {
  it('ordena por módulo e posição, agrupa por módulo e numera as aulas', () => {
    const organizado = organizarCurso(curso);

    expect(organizado.modulos.map((m) => m.titulo)).toEqual(['Fundamentos', 'Comunicação']);
    expect(organizado.aulas.map((a) => a.aulaTitulo)).toEqual(['A', 'B', 'C', 'D']);
    expect(organizado.aulas.map((a) => a.numero)).toEqual(['1.1', '1.2', '2.1', '2.2']);
    expect(organizado.totalAulas).toBe(4);
  });

  it('não marca nenhuma aula como em andamento enquanto o curso não foi iniciado', () => {
    const organizado = organizarCurso(curso);

    expect(organizado.concluidas).toBe(0);
    expect(organizado.percentual).toBe(0);
    expect(organizado.proxima?.aula).toBe('1');
    expect(organizado.aulas.every((a) => a.situacao === 'NAO_INICIADA')).toBe(true);
    expect(organizado.modulos.every((m) => m.situacao === 'NAO_INICIADO')).toBe(true);
  });

  it('marca a primeira aula pendente como em andamento depois da primeira conclusão', () => {
    const organizado = organizarCurso(comConcluidas('1'));

    expect(organizado.concluidas).toBe(1);
    expect(organizado.percentual).toBe(25);
    expect(organizado.proxima?.aula).toBe('2');
    expect(organizado.aulas.map((a) => a.situacao)).toEqual([
      'CONCLUIDA',
      'EM_ANDAMENTO',
      'NAO_INICIADA',
      'NAO_INICIADA',
    ]);
    expect(organizado.modulos.map((m) => m.situacao)).toEqual(['EM_ANDAMENTO', 'NAO_INICIADO']);
    expect(organizado.modulos[0]?.concluidas).toBe(1);
  });

  it('considera concluído o módulo com todas as aulas concluídas e a próxima aula, a do módulo seguinte', () => {
    const organizado = organizarCurso(comConcluidas('1', '2'));

    expect(organizado.modulos.map((m) => m.situacao)).toEqual(['CONCLUIDO', 'EM_ANDAMENTO']);
    expect(organizado.proxima?.aula).toBe('3');
  });

  it('não deixa próxima aula quando o curso está completo', () => {
    const organizado = organizarCurso(comConcluidas('1', '2', '3', '4'));

    expect(organizado.percentual).toBe(100);
    expect(organizado.proxima).toBeUndefined();
    expect(organizado.modulos.every((m) => m.situacao === 'CONCLUIDO')).toBe(true);
  });

  it('arredonda o percentual para baixo, como o backend', () => {
    const tresAulas = ['1', '2', '3'].map((aula, indice) =>
      aulaDeExemplo({ aula, posicaoAula: indice + 1, concluida: aula === '1' }),
    );

    expect(organizarCurso(tresAulas).percentual).toBe(33);
  });

  it('aceita um curso sem aulas', () => {
    const organizado = organizarCurso([]);

    expect(organizado).toMatchObject({
      modulos: [],
      aulas: [],
      totalAulas: 0,
      concluidas: 0,
      percentual: 0,
    });
    expect(organizado.proxima).toBeUndefined();
  });
});

describe('apresentação', () => {
  it('formata a duração em minutos e em horas', () => {
    expect(formatarDuracao(12)).toBe('12 min');
    expect(formatarDuracao(60)).toBe('1h');
    expect(formatarDuracao(390)).toBe('6h 30min');
  });

  it('formata a data ISO no padrão brasileiro', () => {
    expect(formatarData('2026-03-10')).toBe('10/03/2026');
    expect(formatarData('ontem')).toBe('ontem');
  });

  it('soma a duração das aulas', () => {
    expect(duracaoTotal([{ duracaoMinutos: 12 }, { duracaoMinutos: 18 }])).toBe(30);
    expect(duracaoTotal([])).toBe(0);
  });

  it('define o selo do curso pela situação e pelo percentual', () => {
    expect(situacaoDoCurso({ situacao: 'CONCLUIDA', percentualConclusao: 100 })).toEqual({
      rotulo: 'Concluído',
      tom: 'verde',
    });
    expect(situacaoDoCurso({ situacao: 'ATIVA', percentualConclusao: 25 })).toEqual({
      rotulo: 'Em andamento',
      tom: 'laranja',
    });
    expect(situacaoDoCurso({ situacao: 'ATIVA', percentualConclusao: 0 })).toEqual({
      rotulo: 'Não iniciado',
      tom: 'neutro',
    });
  });

  it('define os selos de aula e de módulo', () => {
    expect(seloDaAula('CONCLUIDA').rotulo).toBe('Concluída');
    expect(seloDaAula('EM_ANDAMENTO').rotulo).toBe('Em andamento');
    expect(seloDaAula('NAO_INICIADA').rotulo).toBe('Não iniciada');
    expect(seloDoModulo('CONCLUIDO')?.rotulo).toBe('Concluído');
    expect(seloDoModulo('EM_ANDAMENTO')?.rotulo).toBe('Em andamento');
    expect(seloDoModulo('NAO_INICIADO')).toBeNull();
  });
});
