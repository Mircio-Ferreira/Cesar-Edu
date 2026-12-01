import { Link, useParams } from 'react-router';
import { Carregando, ErroDaConsulta } from '../componentes/Estados';
import { Migalhas } from '../componentes/Migalhas';
import { useMatriculaDoCurso } from '../hooks/useMatriculaDoCurso';
import { useTentativa } from '../hooks/useProva';
import { formatarInstante } from '../modelo/notificacoes';

/** Tela "Resultado da tentativa" (aluno-prova-resultado.html): a nota, o veredito e a revisão das questões. */
export function ResultadoDaProva() {
  const { curso = '', tentativa: identificador = '' } = useParams();
  const { matricula } = useMatriculaDoCurso(curso);
  const consulta = useTentativa(identificador);
  const titulo = matricula?.cursoTitulo ?? 'Curso';

  if (consulta.isPending) {
    return <Carregando texto="Carregando o resultado..." />;
  }
  if (consulta.isError) {
    return (
      <>
        <ErroDaConsulta erro={consulta.error} />
        <div>
          <Link className="ce-btn sec" to={`/aluno/cursos/${curso}/prova`}>
            ← Voltar à prova
          </Link>
        </div>
      </>
    );
  }

  const tentativa = consulta.data;
  const momento = tentativa.enviadaEm ? formatarInstante(tentativa.enviadaEm) : null;
  const revisao = tentativa.respostas;

  return (
    <>
      <Migalhas
        itens={[
          { rotulo: 'Trilhas', para: '/aluno/trilhas' },
          { rotulo: titulo, para: `/aluno/cursos/${curso}` },
          { rotulo: 'Prova', para: `/aluno/cursos/${curso}/prova` },
          { rotulo: 'Resultado' },
        ]}
      />
      <div className="page-head">
        <div>
          <h1>Resultado da tentativa {tentativa.numero}</h1>
          <p>
            {momento && `Enviada em ${momento.data} às ${momento.hora} · `}
            {titulo}
          </p>
        </div>
        <div className="ce-row">
          <Link className="ce-btn sec" to={`/aluno/cursos/${curso}/avaliar`}>
            Avaliar curso
          </Link>
          {!tentativa.aprovada && (
            <Link className="ce-btn sec" to={`/aluno/cursos/${curso}/prova`}>
              Fazer outra tentativa
            </Link>
          )}
          <Link className="ce-btn accent" to={`/aluno/cursos/${curso}`}>
            Voltar ao curso
          </Link>
        </div>
      </div>

      <div className="ce-card" style={{ flexDirection: 'row', alignItems: 'center', gap: 32 }}>
        <div className="grow">
          <span className={`ce-badge ${tentativa.aprovada ? 'green' : 'red'}`}>
            {tentativa.aprovada ? 'Aprovado' : 'Reprovado'}
          </span>
          <h2 style={{ marginTop: 10 }}>
            {tentativa.aprovada ? 'Parabéns, você foi aprovado!' : 'Você não atingiu a nota de corte.'}
          </h2>
          <p className="muted">
            {tentativa.totalQuestoes > 0 &&
              `Você acertou ${tentativa.acertos} de ${tentativa.totalQuestoes} questões. `}
            A nota de corte desta tentativa era de {tentativa.notaCorteAplicada}%.
          </p>
        </div>
        <div style={{ textAlign: 'right' }}>
          <b style={{ fontSize: 44, lineHeight: '48px' }}>{tentativa.nota}%</b>
          <div className="small muted">de acertos</div>
        </div>
      </div>

      <div className="grid3">
        <div className="ce-card kpi">
          <span className="small muted">Tentativa</span>
          <span className="v">{tentativa.numero}</span>
        </div>
        <div className="ce-card kpi">
          <span className="small muted">Acertos</span>
          <span className="v">
            {tentativa.totalQuestoes > 0 ? `${tentativa.acertos} de ${tentativa.totalQuestoes}` : '—'}
          </span>
        </div>
        <div className="ce-card kpi">
          <span className="small muted">Nota de corte da tentativa</span>
          <span className="v">{tentativa.notaCorteAplicada}%</span>
        </div>
      </div>

      <div>
        <h2>Revisão das questões</h2>
        <p className="small muted">Veja o que você marcou e o gabarito de cada questão.</p>
      </div>
      {revisao.length === 0 && (
        <p className="muted">Esta tentativa foi registrada só com a nota, sem revisão das questões.</p>
      )}
      <div className="ce-col">
        {revisao.map((resposta, indice) => (
          <div className="q" key={indice}>
            <div className="ce-row between">
              <b className="strong">Questão {indice + 1}</b>
              <span className={`ce-badge ${resposta.acertou ? 'green' : 'red'}`}>
                {resposta.acertou ? 'Acertou' : 'Errou'}
              </span>
            </div>
            <p>{resposta.enunciado}</p>
            <div className={`alt ${resposta.acertou ? 'ok' : 'bad'}`}>
              <span className="r"></span>
              <span className="grow">Sua resposta: {resposta.marcada}</span>
            </div>
            {!resposta.acertou && (
              <div className="alt ok">
                <span className="r"></span>
                <span className="grow">Resposta correta: {resposta.correta}</span>
              </div>
            )}
          </div>
        ))}
      </div>
    </>
  );
}
