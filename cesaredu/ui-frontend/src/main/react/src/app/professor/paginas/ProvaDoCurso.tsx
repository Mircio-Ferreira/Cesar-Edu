import { useMutation, useQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { Link, useParams } from 'react-router';
import { mensagemErro, useNotificacoes } from '../../../d5';
import { Migalhas } from '../../aluno/componentes/Migalhas';
import {
  consultaCurso,
  consultaDesempenho,
  consultaProva,
  consultaProvaDoCurso,
  excluirProva,
} from '../api/professor-api';
import { CabecalhoDaPagina } from '../componentes/CabecalhoDaPagina';
import { estadoDasConsultas } from '../componentes/Estados';
import { ModalDeConfirmacao } from '../componentes/Modal';
import { invalidarProfessor } from '../hooks/invalidar';
import { notaDeZeroADez } from '../modelo/formatos';

const REGRAS = [
  'Pelo menos 1 questão',
  'Pelo menos 2 alternativas por questão',
  'Exatamente 1 alternativa correta',
  'Nota de corte acima de 50%',
];

/** Estado do protótipo `prof-prova-vazia.html`: o curso ainda não tem prova. */
function SemProva({ curso }: { curso: string }) {
  return (
    <div
      className="ce-card"
      style={{ alignItems: 'center', textAlign: 'center', padding: '56px 32px', gap: 14 }}
    >
      <span className="ce-badge">Prova não criada</span>
      <h2>Este curso ainda não tem prova</h2>
      <p className="muted" style={{ maxWidth: 480 }}>
        Crie a prova de múltipla escolha para avaliar os servidores. Você define as questões, as
        alternativas, o gabarito e a nota de corte.
      </p>
      <ul className="reqs" style={{ textAlign: 'left', marginTop: 4 }}>
        {REGRAS.map((regra) => (
          <li key={regra}>{regra}</li>
        ))}
      </ul>
      <Link
        className="ce-btn accent"
        style={{ marginTop: 8 }}
        to={`/professor/cursos/${curso}/prova/nova`}
      >
        Criar prova
      </Link>
    </div>
  );
}

/** A prova criada, com as questões e o gabarito, o critério de aprovação e o desempenho dos servidores. */
function ProvaCriada({
  curso,
  cursoTitulo,
  prova,
}: {
  curso: string;
  cursoTitulo: string;
  prova: string;
}) {
  const completa = useQuery(consultaProva(prova));
  const desempenho = useQuery(consultaDesempenho(prova));
  const { publicar } = useNotificacoes();
  const [excluindo, setExcluindo] = useState(false);
  const excluir = useMutation({
    mutationFn: () => excluirProva(prova),
    onSuccess: async () => {
      await invalidarProfessor();
      setExcluindo(false);
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  const estado = estadoDasConsultas([completa, desempenho], 'Carregando a prova...');
  if (estado) {
    return estado;
  }
  const dados = completa.data!;
  const desempenhoDaProva = desempenho.data!;
  const temAlunos = desempenhoDaProva.alunosQueFizeram > 0;

  return (
    <>
      <CabecalhoDaPagina
        titulo="Prova do curso"
        texto={`${cursoTitulo} · cada curso possui uma única prova de múltipla escolha.`}
        acoes={
          <>
            <Link className="ce-btn sec" to={`/professor/cursos/${curso}`}>
              ← Módulos
            </Link>
            <button
              type="button"
              className="ce-btn sm"
              style={{ background: 'var(--vermelho-claro)', color: 'var(--vermelho)' }}
              onClick={() => setExcluindo(true)}
            >
              Excluir prova
            </button>
            <Link className="ce-btn accent" to={`/professor/cursos/${curso}/prova/edicao`}>
              Editar prova
            </Link>
          </>
        }
      />
      <div className="grid2" style={{ gridTemplateColumns: '1fr 340px', alignItems: 'start' }}>
        <div className="ce-col">
          {dados.questoes.map((questao, indice) => (
            <div className="q" key={indice}>
              <b className="strong">Questão {indice + 1}</b>
              <p style={{ fontSize: 15, lineHeight: '24px' }}>{questao.enunciado}</p>
              {questao.alternativas.map((alternativa, posicao) => (
                <div key={posicao} className={`alt ${alternativa.correta ? 'ok' : ''}`}>
                  <span className="r" />
                  <span className="grow">{alternativa.texto}</span>
                  {alternativa.correta && <span className="ce-badge green">Gabarito</span>}
                </div>
              ))}
            </div>
          ))}
        </div>
        <div className="ce-col">
          <div className="ce-card">
            <div className="ce-row between">
              <h2>Critério de aprovação</h2>
              <span className="ce-badge green">Prova criada</span>
            </div>
            <div className="ce-row between">
              <span className="muted">Nota de corte</span>
              <b style={{ fontSize: 24 }}>{dados.notaCorte}%</b>
            </div>
            <div className="ce-row between">
              <span className="muted">Questões</span>
              <b className="strong">{dados.questoes.length}</b>
            </div>
            <p className="small muted">
              Alterar a nota de corte vale só para as próximas tentativas. Resultados anteriores não
              mudam.
            </p>
          </div>
          <div className="ce-card">
            <h2>Desempenho</h2>
            <div className="ce-row between">
              <span className="muted">Alunos que fizeram a prova</span>
              <b className="strong">{desempenhoDaProva.alunosQueFizeram}</b>
            </div>
            <div className="ce-row between">
              <span className="muted">Aprovação na 1ª tentativa</span>
              <b className="strong">
                {temAlunos ? `${desempenhoDaProva.aprovacaoPrimeiraTentativa}%` : '—'}
              </b>
            </div>
            <div className="ce-row between">
              <span className="muted">Média das notas</span>
              <b className="strong">
                {temAlunos ? notaDeZeroADez(desempenhoDaProva.mediaNotas) : '—'}
              </b>
            </div>
          </div>
        </div>
      </div>
      {excluindo && (
        <ModalDeConfirmacao
          titulo="Excluir prova?"
          texto="A prova será removida do curso e o curso ficará sem prova. As tentativas já realizadas pelos alunos continuam no histórico."
          rotulo="Excluir prova"
          ocupado={excluir.isPending}
          aoConfirmar={() => excluir.mutate()}
          aoFechar={() => setExcluindo(false)}
        />
      )}
    </>
  );
}

/** Tela da prova do curso (prof-prova.html e prof-prova-vazia.html). */
export function ProvaDoCurso() {
  const { curso = '' } = useParams();
  const dadosDoCurso = useQuery(consultaCurso(curso));
  const prova = useQuery(consultaProvaDoCurso(curso));

  const estado = estadoDasConsultas([dadosDoCurso, prova], 'Carregando a prova...');
  if (estado) {
    return estado;
  }
  const titulo = dadosDoCurso.data!.titulo;
  const existente = prova.data;

  return (
    <>
      <Migalhas
        itens={[
          { rotulo: 'Meus cursos', para: '/professor/cursos' },
          { rotulo: titulo, para: `/professor/cursos/${curso}` },
          { rotulo: 'Prova' },
        ]}
      />
      {existente ? (
        <ProvaCriada curso={curso} cursoTitulo={titulo} prova={existente.identificador} />
      ) : (
        <>
          <CabecalhoDaPagina
            titulo="Prova do curso"
            texto={`${titulo} · cada curso possui uma única prova de múltipla escolha.`}
            acoes={
              <Link className="ce-btn sec" to={`/professor/cursos/${curso}`}>
                ← Módulos
              </Link>
            }
          />
          <SemProva curso={curso} />
        </>
      )}
    </>
  );
}
