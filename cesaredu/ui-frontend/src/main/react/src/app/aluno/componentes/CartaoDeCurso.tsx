import { Link } from 'react-router';
import type { MatriculaCursoProjecao } from '../../aprendizagem/aprendizagem-api';
import { rotuloDeAulas } from '../modelo/avaliacao';
import { situacaoDoCurso } from '../modelo/aulas';
import { BarraDeProgresso } from './BarraDeProgresso';
import { NotaDoCurso } from './NotaDoCurso';
import { Selo } from './Selo';

/** Curso em que o aluno está matriculado, com o progresso (`.card.course` do protótipo). */
export function CartaoDeCurso({ matricula }: { matricula: MatriculaCursoProjecao }) {
  const situacao = situacaoDoCurso(matricula);
  return (
    <Link className="ce-card course" to={`/aluno/cursos/${matricula.curso}`}>
      <div className="cover" />
      <div className="ce-row between">
        <div className="ce-row" style={{ gap: 10 }}>
          <h3>{matricula.cursoTitulo}</h3>
          <NotaDoCurso curso={matricula.curso} />
        </div>
        <Selo rotulo={situacao.rotulo} tom={situacao.tom} />
      </div>
      <span className="small muted">
        Prof. {matricula.professor} · {rotuloDeAulas(matricula.totalAulas)}
      </span>
      <div className="bar ce-row" style={{ gap: 10 }}>
        <BarraDeProgresso
          crescer
          percentual={matricula.percentualConclusao}
          rotulo={`Progresso em ${matricula.cursoTitulo}`}
        />
        <b className="small">{matricula.percentualConclusao}%</b>
      </div>
    </Link>
  );
}
