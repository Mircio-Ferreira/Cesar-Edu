import { Link } from 'react-router';
import { formatarDuracao, seloDaAula, seloDoModulo, type ModuloAgrupado } from '../modelo/aulas';
import { Selo } from './Selo';

const ROTULO_DO_BOTAO = {
  CONCLUIDA: 'Rever',
  EM_ANDAMENTO: 'Continuar',
  NAO_INICIADA: 'Assistir',
} as const;
const CLASSE_DO_PONTO = { CONCLUIDA: 'ok', EM_ANDAMENTO: 'now', NAO_INICIADA: '' } as const;

/** Módulo do curso com as suas aulas (`.mod` do protótipo). */
export function ModuloDoCurso({ modulo, curso }: { modulo: ModuloAgrupado; curso: string }) {
  const selo = seloDoModulo(modulo.situacao);
  return (
    <div className="mod">
      <div className="mh">
        <div>
          <h3>
            Módulo {modulo.numero} · {modulo.titulo}
          </h3>
          <span className="small muted">
            {modulo.concluidas} de {modulo.aulas.length} aulas concluídas
          </span>
        </div>
        {selo && <Selo rotulo={selo.rotulo} tom={selo.tom} />}
      </div>
      {modulo.aulas.map((aula) => {
        const situacao = seloDaAula(aula.situacao);
        return (
          <div className="ls" key={aula.aula}>
            <div className="ce-row" style={{ gap: 12 }}>
              <span className={`dot ${CLASSE_DO_PONTO[aula.situacao]}`.trim()} />
              <span className="strong muted">{aula.numero}</span>
              <div>
                <b className="strong">{aula.aulaTitulo}</b>
                <div className="small muted">{formatarDuracao(aula.duracaoMinutos)}</div>
              </div>
            </div>
            <div className="ce-row" style={{ gap: 10 }}>
              <Selo rotulo={situacao.rotulo} tom={situacao.tom} />
              <Link
                className={`ce-btn ${aula.situacao === 'EM_ANDAMENTO' ? '' : 'sec'} sm`.replace(
                  '  ',
                  ' ',
                )}
                to={`/aluno/cursos/${curso}/aulas/${aula.aula}`}
              >
                {ROTULO_DO_BOTAO[aula.situacao]}{' '}
                <span className="visually-hidden">{aula.aulaTitulo}</span>
              </Link>
            </div>
          </div>
        );
      })}
    </div>
  );
}
