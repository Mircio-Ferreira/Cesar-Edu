import { Link, useParams } from 'react-router';
import { Carregando, ErroDaConsulta } from '../componentes/Estados';
import { Migalhas } from '../componentes/Migalhas';
import { useMatriculaDoCurso } from '../hooks/useMatriculaDoCurso';
import { useProvaParaResponder, useTentativas } from '../hooks/useProva';
import { formatarInstante } from '../modelo/notificacoes';

/** Tela "Prova" (aluno-prova.html): sobre a prova, a próxima tentativa e o histórico das tentativas do servidor. */
export function Prova() {
  const { curso = '' } = useParams();
  const { matricula } = useMatriculaDoCurso(curso);
  const prova = useProvaParaResponder(curso);
  const tentativas = useTentativas(curso);
  const titulo = matricula?.cursoTitulo ?? 'Curso';
  const voltar = `/aluno/cursos/${curso}`;

  if (prova.isPending || tentativas.isPending) {
    return <Carregando texto="Carregando a prova..." />;
  }
  if (prova.isError || tentativas.isError) {
    return (
      <>
        <ErroDaConsulta erro={prova.error ?? tentativas.error} />
        <div>
          <Link className="ce-btn sec" to={voltar}>
            ← Voltar ao curso
          </Link>
        </div>
      </>
    );
  }
  const { notaCorte, proximaTentativa, questoes } = prova.data;

  return (
    <>
      <Migalhas
        itens={[
          { rotulo: 'Trilhas', para: '/aluno/trilhas' },
          { rotulo: titulo, para: voltar },
          { rotulo: 'Prova' },
        ]}
      />
      <div className="page-head">
        <div>
          <h1>Prova · {titulo}</h1>
          <p>Questões de múltipla escolha, com uma única alternativa correta em cada uma.</p>
        </div>
        <div className="ce-row">
          <Link className="ce-btn sec" to={voltar}>
            ← Voltar ao curso
          </Link>
        </div>
      </div>

      <div className="grid2" style={{ gridTemplateColumns: '1fr 1fr', alignItems: 'start' }}>
        <div className="ce-card">
          <h2>Sobre a prova</h2>
          <div className="ce-row between">
            <span className="muted">Questões</span>
            <b className="strong">{questoes.length}</b>
          </div>
          <div className="ce-row between">
            <span className="muted">Nota de corte</span>
            <b className="strong">{notaCorte}% de acertos</b>
          </div>
          <div className="ce-row between">
            <span className="muted">Próxima tentativa</span>
            <b className="strong">Tentativa {proximaTentativa}</b>
          </div>
          <div className="notice blue">
            <b>Resultado fixado na hora da prova</b>
            <p>
              A nota de corte vale a que estiver em vigor quando você enviar a tentativa. Mudanças
              futuras não alteram resultados já registrados.
            </p>
          </div>
          <Link
            className="ce-btn accent block"
            to={`/aluno/cursos/${curso}/prova/tentativa`}
          >
            Iniciar tentativa {proximaTentativa}
          </Link>
        </div>

        <div className="ce-card flat">
          <div style={{ padding: '24px 24px 12px' }}>
            <h2>Suas tentativas</h2>
          </div>
          {tentativas.data.length === 0 ? (
            <p className="muted" style={{ padding: '0 24px 24px' }}>
              Você ainda não fez nenhuma tentativa.
            </p>
          ) : (
            <table className="t">
              <thead>
                <tr>
                  <th>Tentativa</th>
                  <th>Data</th>
                  <th>Acertos</th>
                  <th>Resultado</th>
                  <th>
                    <span className="sr-only">Revisão</span>
                  </th>
                </tr>
              </thead>
              <tbody>
                {tentativas.data.map((tentativa) => {
                  const momento = tentativa.enviadaEm ? formatarInstante(tentativa.enviadaEm) : null;
                  return (
                    <tr key={tentativa.identificador}>
                      <td className="strong">{tentativa.numero}</td>
                      <td className="muted">{momento?.data ?? '—'}</td>
                      <td>
                        {tentativa.totalQuestoes > 0
                          ? `${tentativa.acertos} de ${tentativa.totalQuestoes} (${tentativa.nota}%)`
                          : `${tentativa.nota}%`}
                      </td>
                      <td>
                        <span className={`ce-badge ${tentativa.aprovada ? 'green' : 'red'}`}>
                          {tentativa.aprovada ? 'Aprovado' : 'Reprovado'}
                        </span>
                      </td>
                      <td>
                        {tentativa.respostas.length > 0 && (
                          <Link
                            to={`/aluno/cursos/${curso}/prova/tentativas/${tentativa.identificador}`}
                          >
                            Ver revisão
                          </Link>
                        )}
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          )}
          {tentativas.data.length > 0 && (
            <div style={{ padding: '16px 20px', borderTop: '1px solid var(--borda)' }}>
              <span className="small muted">
                Nota de corte da tentativa {tentativas.data[tentativas.data.length - 1]!.numero}:{' '}
                {tentativas.data[tentativas.data.length - 1]!.notaCorteAplicada}%.
              </span>
            </div>
          )}
        </div>
      </div>
    </>
  );
}
