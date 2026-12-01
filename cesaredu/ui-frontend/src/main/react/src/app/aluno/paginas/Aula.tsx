import { useQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { Link, useParams } from 'react-router';
import { consultaAutenticacao } from '../../../d5';
import { consultaComentarios, consultaMateriais } from '../../professor/api/professor-api';
import { DiscussaoDaAula } from '../../professor/componentes/DiscussaoDaAula';
import { BarraDeProgresso } from '../componentes/BarraDeProgresso';
import { Carregando, ErroDaConsulta } from '../componentes/Estados';
import { ListaDeEtapas } from '../componentes/ListaDeEtapas';
import { MateriaisDaAulaDoAluno } from '../componentes/MateriaisDaAulaDoAluno';
import { Migalhas } from '../componentes/Migalhas';
import { EstrelasDeAtalho } from '../componentes/Estrelas';
import { ModalAulaConcluida } from '../componentes/ModalAulaConcluida';
import { ModalAvaliarCurso } from '../componentes/ModalAvaliarCurso';
import { PlayerDeVideo } from '../componentes/PlayerDeVideo';
import { Selo } from '../componentes/Selo';
import { useAulasDoCurso } from '../hooks/useAulasDoCurso';
import { useConcluirAula } from '../hooks/useConcluirAula';
import { useMatriculaDoCurso } from '../hooks/useMatriculaDoCurso';
import { useMinhaAvaliacao } from '../hooks/useMinhaAvaliacao';
import { formatarData, formatarDuracao } from '../modelo/aulas';

/** Tela da aula (aluno-aula.html): o conteúdo, "Marcar como concluída" e o progresso do curso. */
export function Aula() {
  const { curso = '', aula: identificador = '' } = useParams();
  const { matricula } = useMatriculaDoCurso(curso);
  const aulas = useAulasDoCurso(curso);
  const concluir = useConcluirAula(curso);
  const minha = useMinhaAvaliacao(curso);
  const materiais = useQuery(consultaMateriais(identificador));
  const comentarios = useQuery(consultaComentarios(identificador));
  const autenticacao = useQuery(consultaAutenticacao);
  const [modalAberto, setModalAberto] = useState(false);
  const [notaEscolhida, setNotaEscolhida] = useState<number | null>(null);

  if (aulas.isPending) {
    return <Carregando texto="Carregando a aula..." />;
  }
  if (aulas.isError) {
    return <ErroDaConsulta erro={aulas.error} />;
  }

  const organizado = aulas.data;
  const aula = organizado.aulas.find((item) => item.aula === identificador);
  if (!aula) {
    return (
      <>
        <div className="notice red" role="alert">
          <b>Aula não encontrada neste curso.</b>
        </div>
        <div>
          <Link className="ce-btn sec" to={`/aluno/cursos/${curso}`}>
            Voltar ao curso
          </Link>
        </div>
      </>
    );
  }

  const titulo = matricula?.cursoTitulo ?? 'Curso';
  const modulo = organizado.modulos.find((item) =>
    item.aulas.some((outra) => outra.aula === aula.aula),
  );
  const proxima = organizado.aulas.find((item) => !item.concluida && item.aula !== aula.aula);

  function marcarComoConcluida() {
    concluir.mutate(aula!.aula, { onSuccess: () => setModalAberto(true) });
  }

  return (
    <>
      <Migalhas
        itens={[
          { rotulo: 'Trilhas', para: '/aluno/trilhas' },
          { rotulo: titulo, para: `/aluno/cursos/${curso}` },
          { rotulo: `Módulo ${modulo?.numero ?? ''}`.trim() },
        ]}
      />
      <div className="page-head">
        <div>
          <h1>
            {aula.numero} {aula.aulaTitulo}
          </h1>
          <p>
            {titulo}
            {matricula && ` · Prof. ${matricula.professor}`}
          </p>
        </div>
      </div>

      <div className="yt">
        <div className="ce-col">
          <PlayerDeVideo endereco={aula.conteudo} titulo={aula.aulaTitulo} />

          <div className="ce-row between" style={{ justifyContent: 'flex-end' }}>
            <div className="ce-row">
              <div className="ce-col" style={{ gap: 2, alignItems: 'center' }}>
                <EstrelasDeAtalho nota={minha.data?.nota ?? 0} aoEscolher={setNotaEscolhida} />
                <button
                  type="button"
                  className="small muted"
                  style={{ background: 'none', border: 0, cursor: 'pointer', font: 'inherit' }}
                  onClick={() => setNotaEscolhida(minha.data?.nota ?? 0)}
                >
                  Avaliar curso
                </button>
              </div>
              {aula.concluida && (
                <div className="ce-row" style={{ gap: 8 }}>
                  <Selo rotulo="Concluída" tom="verde" />
                  {aula.dataConclusao && (
                    <span className="small muted">em {formatarData(aula.dataConclusao)}</span>
                  )}
                </div>
              )}
              <button
                type="button"
                className="ce-btn accent"
                disabled={aula.concluida || concluir.isPending}
                onClick={marcarComoConcluida}
              >
                Marcar como concluída
              </button>
            </div>
          </div>
          {concluir.isError && <ErroDaConsulta erro={concluir.error} />}

          <div className="ce-card">
            <h2>Sobre a aula</h2>
            <p className="muted">{aula.aulaDescricao}</p>
            <span className="small muted">Duração: {formatarDuracao(aula.duracaoMinutos)}</span>
          </div>

          {materiais.isError && <ErroDaConsulta erro={materiais.error} />}
          {materiais.isSuccess && <MateriaisDaAulaDoAluno materiais={materiais.data} />}

          {comentarios.isError && <ErroDaConsulta erro={comentarios.error} />}
          {comentarios.isSuccess && (
            <>
              <div className="ce-row between">
                <span className="small muted">Comentários desta aula</span>
                <Link
                  className="small"
                  to={`/aluno/cursos/${curso}/aulas/${aula.aula}/comentarios`}
                >
                  Ver todos os comentários
                </Link>
              </div>
              <DiscussaoDaAula
                aula={aula.aula}
                titulo={`${aula.numero} ${aula.aulaTitulo}`}
                usuario={autenticacao.data?.usuario ?? ''}
                nomeDoUsuario={autenticacao.data?.nome ?? autenticacao.data?.usuario ?? ''}
                comentarios={comentarios.data}
                perfil="servidor"
              />
            </>
          )}
        </div>

        <div className="ce-col">
          <div className="ce-card compact">
            <div className="ce-row between">
              <h2>Progresso do curso</h2>
              <b style={{ fontSize: 18 }}>{organizado.percentual}%</b>
            </div>
            <BarraDeProgresso
              percentual={organizado.percentual}
              rotulo={`Progresso em ${titulo}`}
            />
            <ListaDeEtapas aulas={organizado.aulas} curso={curso} atual={aula.aula} />
          </div>
        </div>
      </div>

      {notaEscolhida !== null && minha.data && (
        <ModalAvaliarCurso
          curso={curso}
          titulo={titulo}
          notaInicial={notaEscolhida}
          comentarioInicial={minha.data.comentario ?? ''}
          aoFechar={() => setNotaEscolhida(null)}
        />
      )}
      <ModalAulaConcluida
        aberto={modalAberto}
        curso={curso}
        proxima={proxima?.aula}
        aoFechar={() => setModalAberto(false)}
      />
    </>
  );
}
