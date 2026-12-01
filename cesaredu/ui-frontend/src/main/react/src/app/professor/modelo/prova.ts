import type { ProvaRecurso } from '../api/professor-api';

/**
 * A prova em edição e as regras de MIRCIO-F1 conferidas no navegador. O backend continua sendo quem decide; a
 * conferência só mostra ao professor o que falta e evita enviar um pedido que seria recusado.
 */

export const ENUNCIADO_MAXIMO = 1000;
export const TEXTO_ALTERNATIVA_MAXIMO = 500;
export const NOTA_CORTE_MINIMA = 51;
export const NOTA_CORTE_MAXIMA = 100;
export const ALTERNATIVAS_MINIMAS = 2;

/** Questão em edição: `correta` é a posição da alternativa marcada, ou -1 enquanto nenhuma foi marcada. */
export interface QuestaoRascunho {
  enunciado: string;
  alternativas: { texto: string }[];
  correta: number;
}

export interface ProvaRascunho {
  notaCorte: string;
  questoes: QuestaoRascunho[];
}

export function questaoVazia(): QuestaoRascunho {
  return { enunciado: '', alternativas: [{ texto: '' }, { texto: '' }], correta: -1 };
}

export function rascunhoVazio(): ProvaRascunho {
  return { notaCorte: '', questoes: [questaoVazia()] };
}

/** Preenche o formulário de edição com a prova existente. */
export function rascunhoDe(prova: ProvaRecurso): ProvaRascunho {
  return {
    notaCorte: String(prova.notaCorte),
    questoes: prova.questoes.map((questao) => ({
      enunciado: questao.enunciado,
      alternativas: questao.alternativas.map((alternativa) => ({ texto: alternativa.texto })),
      correta: questao.alternativas.findIndex((alternativa) => alternativa.correta),
    })),
  };
}

/** Converte o rascunho no corpo da API, sem os espaços das pontas. */
export function provaDe(
  rascunho: ProvaRascunho,
  curso: string,
  identificador: string | null,
): ProvaRecurso {
  return {
    identificador,
    curso,
    notaCorte: Number(rascunho.notaCorte),
    questoes: rascunho.questoes.map((questao) => ({
      enunciado: questao.enunciado.trim(),
      alternativas: questao.alternativas.map((alternativa, indice) => ({
        texto: alternativa.texto.trim(),
        correta: indice === questao.correta,
      })),
    })),
  };
}

export interface RegraDaProva {
  rotulo: string;
  ok: boolean;
}

export function notaCorteValida(texto: string): boolean {
  const nota = Number(texto);
  return (
    texto.trim() !== '' &&
    Number.isInteger(nota) &&
    nota >= NOTA_CORTE_MINIMA &&
    nota <= NOTA_CORTE_MAXIMA
  );
}

function textoValido(texto: string, maximo: number): boolean {
  return texto.trim().length > 0 && texto.length <= maximo;
}

/** As quatro regras do quadro "Regras da prova" do protótipo. */
export function regrasDaProva(rascunho: ProvaRascunho): RegraDaProva[] {
  const { questoes } = rascunho;
  const completas =
    questoes.length > 0 &&
    questoes.every(
      (questao) =>
        textoValido(questao.enunciado, ENUNCIADO_MAXIMO) &&
        questao.alternativas.every((a) => textoValido(a.texto, TEXTO_ALTERNATIVA_MAXIMO)),
    );
  return [
    { rotulo: 'Pelo menos 1 questão completa', ok: completas },
    {
      rotulo: 'Pelo menos 2 alternativas por questão',
      ok: questoes.length > 0 && questoes.every((q) => q.alternativas.length >= ALTERNATIVAS_MINIMAS),
    },
    {
      rotulo: 'Exatamente 1 alternativa correta',
      ok:
        questoes.length > 0 &&
        questoes.every((q) => q.correta >= 0 && q.correta < q.alternativas.length),
    },
    { rotulo: 'Nota de corte acima de 50%', ok: notaCorteValida(rascunho.notaCorte) },
  ];
}

export function provaValida(rascunho: ProvaRascunho): boolean {
  return regrasDaProva(rascunho).every((regra) => regra.ok);
}
