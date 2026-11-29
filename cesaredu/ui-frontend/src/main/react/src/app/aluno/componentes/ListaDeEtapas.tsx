import { Link } from 'react-router';
import { formatarDuracao, type AulaDoCurso } from '../modelo/aulas';

/** Lista vertical de aulas do curso (`.steps.v` do protótipo): concluídas em verde e a aula aberta em laranja. */
export function ListaDeEtapas({
  aulas,
  curso,
  atual,
}: {
  aulas: readonly AulaDoCurso[];
  curso: string;
  atual: string;
}) {
  return (
    <div className="steps v">
      {aulas.map((aula) => {
        const classe = aula.aula === atual ? 'now' : aula.concluida ? 'ok' : '';
        return (
          <Link
            key={aula.aula}
            className={`step ${classe}`.trim()}
            to={`/aluno/cursos/${curso}/aulas/${aula.aula}`}
            aria-current={aula.aula === atual ? 'step' : undefined}
          >
            <span className={`dot ${classe}`.trim()} />
            <small>
              <b>
                {aula.numero} {aula.aulaTitulo}
              </b>
              {formatarDuracao(aula.duracaoMinutos)}
            </small>
          </Link>
        );
      })}
    </div>
  );
}
