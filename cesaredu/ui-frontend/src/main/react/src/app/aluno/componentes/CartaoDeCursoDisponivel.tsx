import type { CursoDisponivelProjecao } from '../../aprendizagem/aprendizagem-api';
import { rotuloDeAulas } from '../modelo/avaliacao';
import { BarraDeProgresso } from './BarraDeProgresso';
import { NotaDoCurso } from './NotaDoCurso';
import { Selo } from './Selo';

/** Curso publicado que o aluno ainda não iniciou; ao clicar, abre o modal "Iniciar curso". */
export function CartaoDeCursoDisponivel({
  curso,
  aoAbrir,
}: {
  curso: CursoDisponivelProjecao;
  aoAbrir: (curso: CursoDisponivelProjecao) => void;
}) {
  return (
    <button type="button" className="ce-card course" onClick={() => aoAbrir(curso)}>
      <div className="cover" />
      <div className="ce-row between">
        <div className="ce-row" style={{ gap: 10 }}>
          <h3>{curso.titulo}</h3>
          <NotaDoCurso curso={curso.curso} />
        </div>
        <Selo rotulo="Não iniciado" tom="neutro" />
      </div>
      <span className="small muted">
        Prof. {curso.professor} · {rotuloDeAulas(curso.totalAulas)}
      </span>
      <div className="bar ce-row" style={{ gap: 10 }}>
        <BarraDeProgresso crescer percentual={0} rotulo={`Progresso em ${curso.titulo}`} />
        <b className="small">0%</b>
      </div>
    </button>
  );
}
