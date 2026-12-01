import { screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { clienteConsultas } from '../../../d5';
import type { Tentativa } from '../../aprendizagem/tentativa-prova-api';
import {
  json,
  matriculaDeExemplo,
  pesquisa,
  renderizarAplicacao,
  simularBackend,
} from '../teste/apoio';

const SERVIDOR = { usuario: 'ana', autorizacoes: ['SERVIDOR'] };
const PROVA = {
  prova: '5',
  curso: '12',
  notaCorte: 60,
  proximaTentativa: 2,
  questoes: [
    { enunciado: 'Qual princípio trata todos igualmente?', alternativas: ['Publicidade', 'Impessoalidade'] },
    { enunciado: 'O que é transparência ativa?', alternativas: ['Divulgar sem pedido', 'Só responder'] },
  ],
};

function tentativa(parcial: Partial<Tentativa> = {}): Tentativa {
  return {
    identificador: '31',
    prova: '5',
    numero: 1,
    nota: 50,
    notaCorteAplicada: 60,
    aprovada: false,
    acertos: 1,
    totalQuestoes: 2,
    enviadaEm: '2026-10-06T12:00:00Z',
    respostas: [
      { enunciado: 'Qual princípio trata todos igualmente?', marcada: 'Impessoalidade', correta: 'Impessoalidade', acertou: true },
      { enunciado: 'O que é transparência ativa?', marcada: 'Só responder', correta: 'Divulgar sem pedido', acertou: false },
    ],
    ...parcial,
  };
}

describe('Prova do servidor', () => {
  beforeEach(() => {
    clienteConsultas.clear();
  });

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  function backend(extra: Record<string, () => Response> = {}) {
    return simularBackend({
      '/backend/autenticacao': () => json(SERVIDOR),
      '/backend/cesaredu/matricula-curso/pesquisa': () => json(pesquisa([matriculaDeExemplo()])),
      '/backend/cesaredu/tentativa-prova/prova': () => json(PROVA),
      '/backend/cesaredu/tentativa-prova/pesquisa': () => json([tentativa()]),
      ...extra,
    });
  }

  it('mostra sobre a prova, a próxima tentativa e o histórico', async () => {
    backend();

    renderizarAplicacao('/aluno/cursos/12/prova');

    expect(await screen.findByRole('heading', { name: 'Prova · Licitações' })).toBeInTheDocument();
    expect(screen.getByText('60% de acertos')).toBeInTheDocument();
    expect(screen.getByText('Tentativa 2')).toBeInTheDocument();
    const linha = screen.getByRole('row', { name: /1 .* 1 de 2 \(50%\)/ });
    expect(within(linha).getByText('Reprovado')).toBeInTheDocument();
    expect(screen.getByText('Nota de corte da tentativa 1: 60%.')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Iniciar tentativa 2' })).toHaveAttribute(
      'href',
      '/aluno/cursos/12/prova/tentativa',
    );
    expect(screen.getByRole('link', { name: 'Ver revisão' })).toHaveAttribute(
      'href',
      '/aluno/cursos/12/prova/tentativas/31',
    );
  });

  it('avisa quando o servidor ainda não fez tentativas', async () => {
    backend({ '/backend/cesaredu/tentativa-prova/pesquisa': () => json([]) });

    renderizarAplicacao('/aluno/cursos/12/prova');

    expect(await screen.findByText('Você ainda não fez nenhuma tentativa.')).toBeInTheDocument();
  });

  it('mostra o motivo quando o curso não tem prova ou o servidor não está matriculado', async () => {
    backend({
      '/backend/cesaredu/tentativa-prova/prova': () => json({ mensagem: 'O curso 12 não possui prova' }, 409),
    });

    renderizarAplicacao('/aluno/cursos/12/prova');

    expect(await screen.findByRole('alert')).toHaveTextContent('O curso 12 não possui prova');
    expect(screen.getByRole('link', { name: '← Voltar ao curso' })).toBeInTheDocument();
  });

  it('só libera o envio com todas as questões respondidas e leva ao resultado', async () => {
    const fetchSimulado = backend({
      '/backend/cesaredu/tentativa-prova/realizar': () => json(tentativa({ identificador: '32', numero: 2, nota: 100, aprovada: true, acertos: 2, respostas: [] })),
      '/backend/cesaredu/tentativa-prova/32': () =>
        json(
          tentativa({
            identificador: '32',
            numero: 2,
            nota: 100,
            aprovada: true,
            acertos: 2,
            respostas: [
              { enunciado: 'Qual princípio trata todos igualmente?', marcada: 'Impessoalidade', correta: 'Impessoalidade', acertou: true },
              { enunciado: 'O que é transparência ativa?', marcada: 'Divulgar sem pedido', correta: 'Divulgar sem pedido', acertou: true },
            ],
          }),
        ),
    });
    const usuario = userEvent.setup();

    const roteador = renderizarAplicacao('/aluno/cursos/12/prova/tentativa');

    expect(await screen.findByRole('heading', { name: 'Prova · Tentativa 2' })).toBeInTheDocument();
    expect(screen.getByText('0 de 2 respondidas')).toBeInTheDocument();
    const enviar = screen.getByRole('button', { name: 'Enviar tentativa' });
    expect(enviar).toBeDisabled();

    await usuario.click(screen.getByRole('radio', { name: 'Impessoalidade' }));
    expect(enviar).toBeDisabled();
    await usuario.click(screen.getByRole('radio', { name: 'Divulgar sem pedido' }));
    expect(screen.getByText('2 de 2 respondidas')).toBeInTheDocument();
    expect(enviar).toBeEnabled();

    await usuario.click(enviar);
    await usuario.click(within(screen.getByRole('dialog')).getByRole('button', { name: 'Confirmar envio' }));

    expect(await screen.findByRole('heading', { name: 'Resultado da tentativa 2' })).toBeInTheDocument();
    expect(roteador.state.location.pathname).toBe('/aluno/cursos/12/prova/tentativas/32');
    const envio = fetchSimulado.mock.calls.find(([caminho]) => caminho.endsWith('/realizar'));
    expect(JSON.parse(String(envio?.[1]?.body))).toEqual({ curso: '12', alternativas: [2, 1] });
    expect(screen.getByText('Parabéns, você foi aprovado!')).toBeInTheDocument();
    expect(screen.getByText('Você acertou 2 de 2 questões. A nota de corte desta tentativa era de 60%.')).toBeInTheDocument();
  });

  it('mostra a revisão com a resposta correta nas questões erradas', async () => {
    backend({ '/backend/cesaredu/tentativa-prova/31': () => json(tentativa()) });

    renderizarAplicacao('/aluno/cursos/12/prova/tentativas/31');

    expect(await screen.findByRole('heading', { name: 'Resultado da tentativa 1' })).toBeInTheDocument();
    expect(screen.getByText('Você não atingiu a nota de corte.')).toBeInTheDocument();
    expect(screen.getByText('Acertou')).toBeInTheDocument();
    expect(screen.getByText('Errou')).toBeInTheDocument();
    expect(screen.getByText('Sua resposta: Só responder')).toBeInTheDocument();
    expect(screen.getByText('Resposta correta: Divulgar sem pedido')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Fazer outra tentativa' })).toBeInTheDocument();
  });

  it('mostra o erro do backend quando a tentativa é de outro servidor', async () => {
    backend({
      '/backend/cesaredu/tentativa-prova/31': () => json({ mensagem: 'Somente o autor consulta a tentativa' }, 403),
    });

    renderizarAplicacao('/aluno/cursos/12/prova/tentativas/31');

    expect(await screen.findByRole('alert')).toHaveTextContent('Somente o autor consulta a tentativa');
  });
});
