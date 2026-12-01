import { useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router';
import { todasRespondidas } from '../../aprendizagem/tentativa-prova-api';
import { AcoesDoModal, Modal } from '../../professor/componentes/Modal';
import { Carregando, ErroDaConsulta } from '../componentes/Estados';
import { Migalhas } from '../componentes/Migalhas';
import { useMatriculaDoCurso } from '../hooks/useMatriculaDoCurso';
import { useProvaParaResponder, useRealizarProva } from '../hooks/useProva';

/** Tela "Fazer a prova" (aluno-prova-fazer.html): uma alternativa por questão, e o envio só com todas respondidas. */
export function FazerProva() {
  const { curso = '' } = useParams();
  const navegar = useNavigate();
  const { matricula } = useMatriculaDoCurso(curso);
  const prova = useProvaParaResponder(curso);
  const realizar = useRealizarProva(curso);
  const [escolhas, setEscolhas] = useState<(number | null)[] | null>(null);
  const [confirmando, setConfirmando] = useState(false);
  const titulo = matricula?.cursoTitulo ?? 'Curso';
  const voltar = `/aluno/cursos/${curso}/prova`;

  if (prova.isPending) {
    return <Carregando texto="Carregando a prova..." />;
  }
  if (prova.isError) {
    return (
      <>
        <ErroDaConsulta erro={prova.error} />
        <div>
          <Link className="ce-btn sec" to={`/aluno/cursos/${curso}`}>
            ← Voltar ao curso
          </Link>
        </div>
      </>
    );
  }

  const { questoes, notaCorte, proximaTentativa } = prova.data;
  const marcadas = escolhas ?? questoes.map(() => null);
  const respondidas = marcadas.filter((escolha) => escolha !== null).length;
  const completa = todasRespondidas(marcadas, questoes.length);

  function escolher(questao: number, alternativa: number) {
    setEscolhas(marcadas.map((atual, indice) => (indice === questao ? alternativa : atual)));
  }

  function enviar() {
    // As alternativas seguem a numeração do backend, a partir de 1.
    realizar.mutate(
      marcadas.map((escolha) => escolha! + 1),
      {
        onSuccess: (tentativa) => {
          setConfirmando(false);
          navegar(`/aluno/cursos/${curso}/prova/tentativas/${tentativa.identificador}`);
        },
        onError: () => setConfirmando(false),
      },
    );
  }

  return (
    <>
      <Migalhas
        itens={[
          { rotulo: 'Trilhas', para: '/aluno/trilhas' },
          { rotulo: titulo, para: `/aluno/cursos/${curso}` },
          { rotulo: 'Prova', para: voltar },
          { rotulo: `Tentativa ${proximaTentativa}` },
        ]}
      />
      <div className="page-head">
        <div>
          <h1>Prova · Tentativa {proximaTentativa}</h1>
          <p>
            {titulo} · nota de corte de {notaCorte}% · {questoes.length}{' '}
            {questoes.length === 1 ? 'questão' : 'questões'}
          </p>
        </div>
        <div className="ce-row">
          <span className="ce-badge orange">
            {respondidas} de {questoes.length} respondidas
          </span>
        </div>
      </div>

      {realizar.isError && <ErroDaConsulta erro={realizar.error} />}

      <form
        className="ce-col"
        onSubmit={(evento) => {
          evento.preventDefault();
          if (completa) {
            setConfirmando(true);
          }
        }}
      >
        {questoes.map((questao, indice) => (
          <div className="q" key={indice}>
            <b className="strong">
              Questão {indice + 1} de {questoes.length}
            </b>
            <p style={{ fontSize: 15, lineHeight: '24px' }}>{questao.enunciado}</p>
            {questao.alternativas.map((texto, alternativa) => (
              <label className="opt" key={alternativa}>
                <input
                  type="radio"
                  name={`questao-${indice}`}
                  checked={marcadas[indice] === alternativa}
                  onChange={() => escolher(indice, alternativa)}
                />
                <span className="r"></span>
                <span className="grow">{texto}</span>
              </label>
            ))}
          </div>
        ))}
        <div className="ce-row between">
          <Link className="ce-btn sec" to={voltar}>
            Sair sem enviar
          </Link>
          <button type="submit" className="ce-btn accent" disabled={!completa || realizar.isPending}>
            Enviar tentativa
          </button>
        </div>
        {!completa && (
          <span className="small muted">Responda todas as questões para enviar a tentativa.</span>
        )}
      </form>

      {confirmando && (
        <Modal titulo="Enviar tentativa?" aoFechar={() => setConfirmando(false)} aoEnviar={enviar}>
          <p className="muted">
            Você respondeu {respondidas} de {questoes.length} questões. Depois de enviada, a
            tentativa não pode ser alterada.
          </p>
          <AcoesDoModal
            aoCancelar={() => setConfirmando(false)}
            rotuloCancelar="Voltar e revisar"
            rotulo="Confirmar envio"
            desabilitado={realizar.isPending}
          />
        </Modal>
      )}
    </>
  );
}
