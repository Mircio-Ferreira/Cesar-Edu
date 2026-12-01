import { Link, useParams } from 'react-router';
import { Carregando, ErroDaConsulta } from '../componentes/Estados';
import { BarraDeProgresso } from '../componentes/BarraDeProgresso';
import { Migalhas } from '../componentes/Migalhas';
import { ModuloDoCurso } from '../componentes/ModuloDoCurso';
import { useAulasDoCurso } from '../hooks/useAulasDoCurso';
import { useMatriculaDoCurso } from '../hooks/useMatriculaDoCurso';
import { duracaoTotal, formatarDuracao } from '../modelo/aulas';
import { rotuloDeAulas } from '../modelo/avaliacao';

/** Tela do curso (aluno-curso.html): o progresso e os módulos com as aulas. */
export function Curso() {
  const { curso = '' } = useParams();
  const { consulta, matricula } = useMatriculaDoCurso(curso);
  const aulas = useAulasDoCurso(curso);

  if (consulta.isPending || aulas.isPending) {
    return <Carregando texto="Carregando o curso..." />;
  }
  if (consulta.isSuccess && !matricula) {
    return (
      <>
        <Migalhas itens={[{ rotulo: 'Trilhas', para: '/aluno/trilhas' }, { rotulo: 'Curso' }]} />
        <div className="notice">
          <b>Você não está matriculado neste curso.</b>
          <p>Inicie o curso na tela de trilhas para acessar as aulas.</p>
        </div>
        <div>
          <Link className="ce-btn sec" to="/aluno/trilhas">
            Voltar para trilhas
          </Link>
        </div>
      </>
    );
  }
  if (consulta.isError || aulas.isError) {
    return <ErroDaConsulta erro={consulta.error ?? aulas.error} />;
  }

  const organizado = aulas.data;
  const titulo = matricula?.cursoTitulo ?? 'Curso';
  const proxima = organizado.proxima;
  const primeira = organizado.aulas[0];

  return (
    <>
      <Migalhas itens={[{ rotulo: 'Trilhas', para: '/aluno/trilhas' }, { rotulo: titulo }]} />
      <div className="page-head">
        <div>
          <h1>{titulo}</h1>
          <p>
            Prof. {matricula?.professor} · {organizado.modulos.length}{' '}
            {organizado.modulos.length === 1 ? 'módulo' : 'módulos'} ·{' '}
            {rotuloDeAulas(organizado.totalAulas)} ·{' '}
            {formatarDuracao(duracaoTotal(organizado.aulas))}
          </p>
        </div>
        <div className="ce-row">
          <Link className="ce-btn sec" to={`/aluno/cursos/${curso}/prova`}>
            Prova do curso
          </Link>
          <Link className="ce-btn sec" to={`/aluno/cursos/${curso}/avaliar`}>
            Avaliar curso
          </Link>
          {proxima ? (
            <Link className="ce-btn accent" to={`/aluno/cursos/${curso}/aulas/${proxima.aula}`}>
              {organizado.concluidas === 0 ? 'Iniciar curso' : 'Continuar de onde parei'}
            </Link>
          ) : (
            primeira && (
              <Link className="ce-btn sec" to={`/aluno/cursos/${curso}/aulas/${primeira.aula}`}>
                Rever o curso
              </Link>
            )
          )}
        </div>
      </div>

      <div className="ce-card">
        <div className="ce-row between">
          <div>
            <h2>Seu progresso no curso</h2>
            <span className="small muted">
              {organizado.concluidas} de {organizado.totalAulas} aulas concluídas
              {proxima
                ? ` · próxima: ${proxima.numero} ${proxima.aulaTitulo}`
                : ' · curso completo'}
            </span>
          </div>
          <b style={{ fontSize: 28 }}>{organizado.percentual}%</b>
        </div>
        <BarraDeProgresso
          percentual={organizado.percentual}
          grande
          rotulo={`Progresso em ${titulo}`}
        />
      </div>

      <div>
        <h2>Módulos e aulas</h2>
        <p className="small muted">Escolha a aula que quer assistir.</p>
      </div>
      {organizado.modulos.length === 0 && <p className="muted">Este curso ainda não tem aulas.</p>}
      <div className="ce-col">
        {organizado.modulos.map((modulo) => (
          <ModuloDoCurso key={modulo.numero} modulo={modulo} curso={curso} />
        ))}
      </div>
    </>
  );
}
