import type { CursoDisponivelProjecao } from '../../aprendizagem/aprendizagem-api';
import { rotuloDeAulas } from '../modelo/avaliacao';
import { ErroDaConsulta } from './Estados';
import { Selo } from './Selo';

/** Modal "Iniciar curso" do protótipo: apresenta o curso e matricula o aluno ao confirmar. */
export function ModalIniciarCurso({
  curso,
  pendente,
  erro,
  aoConfirmar,
  aoFechar,
}: {
  curso: CursoDisponivelProjecao | null;
  pendente: boolean;
  erro: unknown;
  aoConfirmar: (curso: CursoDisponivelProjecao) => void;
  aoFechar: () => void;
}) {
  if (!curso) {
    return null;
  }
  return (
    <div
      className="ce-modal aberto"
      onClick={(evento) => evento.target === evento.currentTarget && aoFechar()}
      onKeyDown={(evento) => evento.key === 'Escape' && aoFechar()}
    >
      <div className="box" role="dialog" aria-modal="true" aria-labelledby="titulo-iniciar-curso">
        <Selo rotulo="Não iniciado" tom="neutro" />
        <h2 id="titulo-iniciar-curso">{curso.titulo}</h2>
        <span className="small muted">
          Prof. {curso.professor} · {rotuloDeAulas(curso.totalAulas)}
        </span>
        <p className="muted">{curso.descricao}</p>
        {erro != null && <ErroDaConsulta erro={erro} />}
        <div className="actions">
          <button type="button" className="ce-btn sec" onClick={aoFechar}>
            Sair
          </button>
          <button
            type="button"
            className="ce-btn accent"
            disabled={pendente}
            onClick={() => aoConfirmar(curso)}
          >
            Iniciar curso
          </button>
        </div>
      </div>
    </div>
  );
}
