import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { Link, useNavigate, useParams } from 'react-router';
import { avaliacaoValida, COMENTARIO_MAXIMO } from '../../aprendizagem/avaliacao-curso-api';
import { Carregando, ErroDaConsulta } from '../componentes/Estados';
import { EstrelasEditaveis, EstrelasFixas, rotuloDaNota } from '../componentes/Estrelas';
import { Migalhas } from '../componentes/Migalhas';
import { BarraDeProgresso } from '../componentes/BarraDeProgresso';
import { useAvaliarCurso } from '../hooks/useAvaliarCurso';
import { useMatriculaDoCurso } from '../hooks/useMatriculaDoCurso';
import { useMinhaAvaliacao } from '../hooks/useMinhaAvaliacao';
import { useResumoDoCurso } from '../hooks/useResumoDoCurso';
import { formatarNota, rotuloDeAvaliacoes } from '../modelo/avaliacao';

interface Campos {
  comentario: string;
}

function Formulario({
  curso,
  jaAvaliou,
  notaInicial,
  comentarioInicial,
}: {
  curso: string;
  jaAvaliou: boolean;
  notaInicial: number;
  comentarioInicial: string;
}) {
  const navegar = useNavigate();
  const avaliar = useAvaliarCurso(curso);
  const [nota, setNota] = useState(notaInicial);
  const [enviada, setEnviada] = useState(false);
  const { register, handleSubmit, watch } = useForm<Campos>({
    defaultValues: { comentario: comentarioInicial },
  });
  const comentario = watch('comentario');
  const valida = nota > 0 && avaliacaoValida(nota, comentario);

  return (
    <>
      <form
        className="ce-card"
        onSubmit={handleSubmit((campos) =>
          avaliar.mutate(
            { nota, comentario: campos.comentario },
            { onSuccess: () => setEnviada(true) },
          ),
        )}
        noValidate
      >
        <h2>Sua avaliação</h2>
        <div>
          <EstrelasEditaveis nota={nota} aoMudar={setNota} />
          <span className="small muted">
            {nota > 0 ? rotuloDaNota(nota) : 'Escolha de 1 a 5 estrelas'}
          </span>
        </div>
        <div className="field">
          <label htmlFor="comentario">Comentário</label>
          <textarea
            id="comentario"
            style={{ minHeight: 120 }}
            placeholder="Conte o que achou do curso (opcional)"
            {...register('comentario')}
          />
          <span className="counter">
            {comentario.trim().length} / {COMENTARIO_MAXIMO}
          </span>
        </div>
        {avaliar.isError && <ErroDaConsulta erro={avaliar.error} />}
        <div className="ce-row end">
          <Link className="ce-btn ghost" to={`/aluno/cursos/${curso}`}>
            Cancelar
          </Link>
          <button className="ce-btn accent" type="submit" disabled={!valida || avaliar.isPending}>
            Enviar avaliação
          </button>
        </div>
        {jaAvaliou && (
          <span className="small muted">
            Você já avaliou este curso. Ao enviar, sua nota e comentário serão atualizados.
          </span>
        )}
      </form>

      {enviada && (
        <div className="ce-modal aberto">
          <div
            className="box"
            role="dialog"
            aria-modal="true"
            aria-labelledby="titulo-avaliacao-enviada"
          >
            <h2 id="titulo-avaliacao-enviada">Avaliação enviada</h2>
            <p className="muted">
              Obrigado! Você pode ajustar sua nota e comentário quando quiser.
            </p>
            <div className="actions">
              <button
                type="button"
                className="ce-btn"
                onClick={() => navegar(`/aluno/cursos/${curso}`)}
              >
                Voltar ao curso
              </button>
            </div>
          </div>
        </div>
      )}
    </>
  );
}

/** Tela "Avaliar curso" (aluno-avaliar.html): a nota e o comentário do aluno e a avaliação geral do curso. */
export function AvaliarCurso() {
  const { curso = '' } = useParams();
  const { consulta, matricula } = useMatriculaDoCurso(curso);
  const minha = useMinhaAvaliacao(curso);
  const resumo = useResumoDoCurso(curso);

  if (consulta.isPending || minha.isPending) {
    return <Carregando texto="Carregando a avaliação..." />;
  }
  if (consulta.isSuccess && !matricula) {
    return (
      <>
        <Migalhas
          itens={[{ rotulo: 'Trilhas', para: '/aluno/trilhas' }, { rotulo: 'Avaliar curso' }]}
        />
        <div className="notice">
          <b>Você não está matriculado neste curso.</b>
          <p>Só quem tem matrícula ativa ou concluída pode avaliar o curso.</p>
        </div>
        <div>
          <Link className="ce-btn sec" to="/aluno/trilhas">
            Voltar para trilhas
          </Link>
        </div>
      </>
    );
  }
  if (consulta.isError || minha.isError) {
    return <ErroDaConsulta erro={consulta.error ?? minha.error} />;
  }

  const titulo = matricula?.cursoTitulo ?? 'Curso';
  const media = resumo.data?.media ?? 0;
  const total = resumo.data?.total ?? 0;

  return (
    <>
      <Migalhas
        itens={[
          { rotulo: 'Trilhas', para: '/aluno/trilhas' },
          { rotulo: titulo, para: `/aluno/cursos/${curso}` },
          { rotulo: 'Avaliar curso' },
        ]}
      />
      <div className="page-head">
        <div>
          <h1>Avaliar curso</h1>
          <p>{titulo} · você pode avaliar sem concluir o curso.</p>
        </div>
      </div>
      <div className="grid2" style={{ gridTemplateColumns: '1fr 340px', alignItems: 'start' }}>
        <Formulario
          curso={curso}
          jaAvaliou={minha.data.avaliada}
          notaInicial={minha.data.nota ?? 0}
          comentarioInicial={minha.data.comentario ?? ''}
        />
        <div className="ce-card">
          <h2>Avaliação geral do curso</h2>
          {total === 0 ? (
            <span className="muted">Este curso ainda não tem avaliações.</span>
          ) : (
            <>
              <div className="ce-row" style={{ gap: 12 }}>
                <b style={{ fontSize: 32 }}>{formatarNota(media)}</b>
                <div>
                  <EstrelasFixas nota={media} tamanho={18} />
                  <span className="small muted">{rotuloDeAvaliacoes(total)}</span>
                </div>
              </div>
              <BarraDeProgresso
                percentual={Math.round((media / 5) * 100)}
                rotulo="Nota média do curso"
              />
            </>
          )}
          <span className="small muted">A média é recalculada a cada nova avaliação.</span>
        </div>
      </div>
    </>
  );
}
