import {
  provaDe,
  provaValida,
  questaoVazia,
  rascunhoDe,
  rascunhoVazio,
  regrasDaProva,
  type ProvaRascunho,
} from './prova';

function rascunhoValido(): ProvaRascunho {
  return {
    notaCorte: '70',
    questoes: [
      { enunciado: 'Capital?', alternativas: [{ texto: 'SP' }, { texto: 'Brasília' }], correta: 1 },
    ],
  };
}

describe('regras da prova', () => {
  it('a prova vazia não cumpre nenhuma regra de completude', () => {
    const regras = regrasDaProva(rascunhoVazio());
    expect(regras.map((r) => r.ok)).toEqual([false, true, false, false]);
    expect(provaValida(rascunhoVazio())).toBe(false);
  });

  it('aceita a prova completa', () => {
    expect(provaValida(rascunhoValido())).toBe(true);
  });

  it('exige uma alternativa correta por questão', () => {
    const prova = rascunhoValido();
    prova.questoes[0]!.correta = -1;
    expect(regrasDaProva(prova)[2]!.ok).toBe(false);
  });

  it('exige texto em todas as alternativas e no enunciado', () => {
    const prova = rascunhoValido();
    prova.questoes[0]!.alternativas[0]!.texto = '   ';
    expect(regrasDaProva(prova)[0]!.ok).toBe(false);
    const semEnunciado = rascunhoValido();
    semEnunciado.questoes[0]!.enunciado = '';
    expect(regrasDaProva(semEnunciado)[0]!.ok).toBe(false);
  });

  it('exige ao menos duas alternativas', () => {
    const prova = rascunhoValido();
    prova.questoes[0]!.alternativas = [{ texto: 'Só uma' }];
    expect(regrasDaProva(prova)[1]!.ok).toBe(false);
  });

  it.each([['50', false], ['51', true], ['100', true], ['101', false], ['7,5', false], ['', false]])(
    'nota de corte %s é válida? %s',
    (nota, esperado) => {
      const prova = rascunhoValido();
      prova.notaCorte = nota as string;
      expect(regrasDaProva(prova)[3]!.ok).toBe(esperado);
    },
  );

  it('uma prova sem questões não cumpre as regras', () => {
    expect(provaValida({ notaCorte: '70', questoes: [] })).toBe(false);
  });
});

describe('conversão entre o rascunho e a API', () => {
  it('converte o rascunho no corpo da API sem os espaços das pontas', () => {
    const prova = rascunhoValido();
    prova.questoes[0]!.enunciado = '  Capital?  ';
    expect(provaDe(prova, '12', null)).toEqual({
      identificador: null,
      curso: '12',
      notaCorte: 70,
      questoes: [
        {
          enunciado: 'Capital?',
          alternativas: [
            { texto: 'SP', correta: false },
            { texto: 'Brasília', correta: true },
          ],
        },
      ],
    });
  });

  it('volta da prova da API para o rascunho', () => {
    const corpo = provaDe(rascunhoValido(), '12', '9');
    expect(rascunhoDe(corpo)).toEqual(rascunhoValido());
    expect(corpo.identificador).toBe('9');
  });

  it('uma questão nova começa com duas alternativas vazias e nenhuma correta', () => {
    expect(questaoVazia()).toEqual({
      enunciado: '',
      alternativas: [{ texto: '' }, { texto: '' }],
      correta: -1,
    });
  });
});
