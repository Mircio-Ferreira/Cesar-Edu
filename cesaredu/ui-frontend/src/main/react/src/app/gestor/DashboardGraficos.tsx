import type { DashboardDados } from './dashboard-api';

type Serie = DashboardDados['evolucao'][number];
type ResumoCurso = DashboardDados['resumoCursos'][number];

const LARGURA = 720;
const ALTURA = 210;
const EIXO_X = 42;
const EIXO_Y = 12;
const GRAFICO_LARGURA = LARGURA - EIXO_X - 12;
const GRAFICO_ALTURA = ALTURA - EIXO_Y - 36;
/** Nota de corte na escala de 0 a 100 do backend (7,0 no protótipo). */
const NOTA_CORTE = 70;
const formatadorInteiro = new Intl.NumberFormat('pt-BR', { maximumFractionDigits: 0 });
const formatadorDecimal = new Intl.NumberFormat('pt-BR', { maximumFractionDigits: 1 });

function rotuloMes(mes: string): string {
  const [ano, numeroMes] = mes.split('-').map(Number);
  return new Intl.DateTimeFormat('pt-BR', { month: 'short', year: '2-digit' })
    .format(new Date(ano, numeroMes - 1, 15))
    .replace('.', '')
    .replace(' de ', '/');
}

function linhaPontos(valores: number[], maximo: number): string {
  if (valores.length === 0) return '';
  const pontos = valores.map((valor, indice) => ({
    x: EIXO_X + (valores.length === 1 ? GRAFICO_LARGURA / 2 : indice * GRAFICO_LARGURA / (valores.length - 1)),
    y: EIXO_Y + GRAFICO_ALTURA * (1 - valor / maximo),
  }));
  if (pontos.length === 1) return `M ${pontos[0].x} ${pontos[0].y}`;

  const tensao = 0.7;
  const segmentos = [`M ${pontos[0].x} ${pontos[0].y}`];
  for (let indice = 0; indice < pontos.length - 1; indice += 1) {
    const anterior = pontos[indice - 1] ?? pontos[indice];
    const atual = pontos[indice];
    const seguinte = pontos[indice + 1];
    const depois = pontos[indice + 2] ?? seguinte;
    const controle1 = {
      x: atual.x + (seguinte.x - anterior.x) * tensao / 6,
      y: atual.y + (seguinte.y - anterior.y) * tensao / 6,
    };
    const controle2 = {
      x: seguinte.x - (depois.x - atual.x) * tensao / 6,
      y: seguinte.y - (depois.y - atual.y) * tensao / 6,
    };
    segmentos.push(
      `C ${controle1.x} ${controle1.y}, ${controle2.x} ${controle2.y}, ${seguinte.x} ${seguinte.y}`,
    );
  }
  return segmentos.join(' ');
}

function linhaBase() {
  const y = EIXO_Y + GRAFICO_ALTURA;
  return <line className="axis-grid" x1={EIXO_X} x2={LARGURA - 12} y1={y} y2={y} />;
}

function tabelaDados(cabecalhos: string[], linhas: (string | number)[][]) {
  return (
    <details className="viz-dados">
      <summary>Ver dados</summary>
      <div className="dashboard-table-scroll">
        <table className="t">
          <thead><tr>{cabecalhos.map((cabecalho) => <th key={cabecalho}>{cabecalho}</th>)}</tr></thead>
          <tbody>
            {linhas.length === 0
              ? <tr><td colSpan={cabecalhos.length} className="muted">Sem dados.</td></tr>
              : linhas.map((linha, indice) => (
                <tr key={indice}>{linha.map((celula, coluna) => <td key={coluna}>{celula}</td>)}</tr>
              ))}
          </tbody>
        </table>
      </div>
    </details>
  );
}

export function GraficoEvolucao({ dados }: { dados: Serie[] }) {
  const maximo = Math.max(1, ...dados.flatMap((mes) => [mes.matriculasNovas, mes.aulasConcluidas]));
  const escala = Math.ceil(maximo / 4) || 1;
  const teto = escala * 4;
  const matriculas = dados.map((mes) => mes.matriculasNovas);
  const aulas = dados.map((mes) => mes.aulasConcluidas);

  return (
    <>
      <div className="dashboard-chart" role="img" aria-label="Matrículas e conclusões por mês">
        <div className="legend">
          <span><i className="ln enrollments" />Novas matrículas</span>
          <span><i className="ln completions" />Conclusões</span>
        </div>
        <svg viewBox={`0 0 ${LARGURA} ${ALTURA}`} aria-hidden="true">
          {[0, 1, 2, 3, 4].map((passo) => {
            const y = EIXO_Y + GRAFICO_ALTURA * (1 - passo / 4);
            return (
              <g key={passo}>
                <line className="axis-grid" x1={EIXO_X} x2={LARGURA - 12} y1={y} y2={y} />
                <text x={EIXO_X - 10} y={y + 4} textAnchor="end">{formatadorInteiro.format(escala * passo)}</text>
              </g>
            );
          })}
          <path className="line-enrollments" d={linhaPontos(matriculas, teto)} />
          <path className="line-completions" d={linhaPontos(aulas, teto)} />
          {dados.map((mes, indice) => {
            const x = EIXO_X + (dados.length === 1 ? GRAFICO_LARGURA / 2 : indice * GRAFICO_LARGURA / (dados.length - 1));
            return (
              <g key={mes.mes}>
                {indice % 2 === 0 || indice === dados.length - 1
                  ? <text x={x} y={ALTURA - 8} textAnchor="middle">{rotuloMes(mes.mes)}</text>
                  : null}
              </g>
            );
          })}
        </svg>
      </div>
      {tabelaDados(
        ['Mês', 'Novas matrículas', 'Conclusões'],
        dados.map((mes) => [rotuloMes(mes.mes), mes.matriculasNovas, mes.aulasConcluidas]),
      )}
    </>
  );
}

export function GraficoHoras({ dados, meta }: { dados: Serie[]; meta: number }) {
  const maximo = Math.max(1, meta, ...dados.map((mes) => mes.horasConcluidas));
  const teto = maximo * 1.15;
  const topo = EIXO_Y + GRAFICO_ALTURA * (1 - meta / teto);
  const larguraBarra = Math.min(28, GRAFICO_LARGURA / Math.max(1, dados.length) * 0.55);
  const espaco = GRAFICO_LARGURA / Math.max(1, dados.length);
  const temDados = dados.some((mes) => mes.horasConcluidas > 0) || meta > 0;

  return (
    <>
      <div className="dashboard-chart" role="img" aria-label="Horas concluídas por mês e meta mensal">
        <div className="legend">
          <span><i className="sq bar-current" />Mês atual</span>
          <span><i className="sq bar-previous" />Meses anteriores</span>
          <span><i className="ln completions" />Meta mensal atual</span>
        </div>
        {temDados ? (
          <svg viewBox={`0 0 ${LARGURA} ${ALTURA}`} aria-hidden="true">
            {linhaBase()}
            {dados.map((mes, indice) => {
              const altura = GRAFICO_ALTURA * (mes.horasConcluidas / teto);
              const x = EIXO_X + espaco * indice + (espaco - larguraBarra) / 2;
              return (
                <g key={mes.mes}>
                  <rect
                    className={indice === dados.length - 1 ? 'bar-current' : 'bar-previous'}
                    x={x}
                    y={EIXO_Y + GRAFICO_ALTURA - altura}
                    width={larguraBarra}
                    height={altura}
                    rx="4"
                  />
                  {mes.horasConcluidas > 0
                    ? <text x={x + larguraBarra / 2} y={EIXO_Y + GRAFICO_ALTURA - altura - 4} textAnchor="middle">{mes.horasConcluidas}</text>
                    : null}
                  {indice % 2 === 0 || indice === dados.length - 1
                    ? <text x={x + larguraBarra / 2} y={ALTURA - 8} textAnchor="middle">{rotuloMes(mes.mes)}</text>
                    : null}
                </g>
              );
            })}
            {meta > 0 ? <line className="goal-line" x1={EIXO_X + espaco / 2} x2={EIXO_X + GRAFICO_LARGURA - espaco / 2} y1={topo} y2={topo} /> : null}
          </svg>
        ) : <div className="viz-vazio">Nenhuma hora concluída nos últimos doze meses.</div>}
      </div>
      {tabelaDados(
        ['Mês', 'Horas concluídas', 'Meta'],
        dados.map((mes, indice) => [
          rotuloMes(mes.mes),
          `${formatadorInteiro.format(mes.horasConcluidas)} h`,
          indice === dados.length - 1 && meta > 0 ? `${formatadorInteiro.format(meta)} h` : '—',
        ]),
      )}
    </>
  );
}

export function GraficoStatus({ dados }: { dados: ResumoCurso[] }) {
  const cursos = [...dados]
    .filter((curso) => curso.naoIniciadas + curso.emAndamento + curso.concluidas > 0)
    .sort((a, b) => b.matriculas - a.matriculas || a.titulo.localeCompare(b.titulo, 'pt-BR'))
    .slice(0, 8);
  const total = (curso: ResumoCurso) => curso.naoIniciadas + curso.emAndamento + curso.concluidas;
  const percentual = (curso: ResumoCurso, quantidade: number) => (100 * quantidade) / total(curso);
  // Como no protótipo: pega os 8 maiores cursos e ordena pelo percentual de concluídos.
  const ordenados = [...cursos].sort((a, b) => percentual(b, b.concluidas) - percentual(a, a.concluidas));
  const soma = (campo: 'concluidas' | 'emAndamento' | 'naoIniciadas') =>
    cursos.reduce((acumulado, curso) => acumulado + curso[campo], 0);
  const celula = (curso: ResumoCurso, quantidade: number) =>
    `${formatadorInteiro.format(quantidade)} (${formatadorInteiro.format(percentual(curso, quantidade))}%)`;

  return (
    <>
      <div className="dashboard-chart status" role="img" aria-label="Status das matrículas por curso">
        {cursos.length > 0 ? (
          <>
            <div className="dashboard-status-legend">
              <span><i className="complete" />Concluído · {formatadorInteiro.format(soma('concluidas'))}</span>
              <span><i className="in-progress" />Em andamento · {formatadorInteiro.format(soma('emAndamento'))}</span>
              <span><i className="not-started" />Não iniciado · {formatadorInteiro.format(soma('naoIniciadas'))}</span>
            </div>
            <div className="dashboard-status-list">
              {ordenados.map((curso) => (
                <div className="dashboard-status-row" key={curso.identificador}>
                  <span className="dashboard-status-name" title={curso.titulo}>{curso.titulo}</span>
                  <div className="dashboard-status-bar" aria-label={`${curso.titulo}: ${total(curso)} matrículas`}>
                    <i className="complete" style={{ width: `${percentual(curso, curso.concluidas)}%` }} />
                    <i className="in-progress" style={{ width: `${percentual(curso, curso.emAndamento)}%` }} />
                    <i className="not-started" style={{ width: `${percentual(curso, curso.naoIniciadas)}%` }} />
                  </div>
                </div>
              ))}
              <div className="dashboard-status-row dashboard-status-eixo" aria-hidden="true">
                <span />
                <div>{[0, 25, 50, 75, 100].map((passo) => <span key={passo} data-rotulo={`${passo}%`} />)}</div>
              </div>
            </div>
          </>
        ) : <div className="viz-vazio">Sem matrículas para os filtros atuais.</div>}
      </div>
      {tabelaDados(
        ['Curso', 'Concluído', 'Em andamento', 'Não iniciado', 'Total'],
        ordenados.map((curso) => [
          curso.titulo,
          celula(curso, curso.concluidas),
          celula(curso, curso.emAndamento),
          celula(curso, curso.naoIniciadas),
          formatadorInteiro.format(total(curso)),
        ]),
      )}
    </>
  );
}

export function GraficoNotas({ notas }: { notas: number[] }) {
  const faixas = Array.from({ length: 10 }, (_, indice) => ({
    de: indice * 10,
    ate: (indice + 1) * 10,
    quantidade: 0,
  }));
  notas.forEach((nota) => {
    faixas[Math.min(9, Math.floor(Math.max(0, nota) / 10))].quantidade += 1;
  });
  const maximo = Math.max(1, ...faixas.map((faixa) => faixa.quantidade));
  const teto = maximo * 1.15;
  const media = notas.length ? notas.reduce((soma, nota) => soma + nota, 0) / notas.length : null;
  const abaixoDoCorte = (faixa: { ate: number }) => faixa.ate <= NOTA_CORTE;
  const totalAbaixo = faixas.filter(abaixoDoCorte).reduce((soma, faixa) => soma + faixa.quantidade, 0);
  const totalAprovado = notas.length - totalAbaixo;
  const larguraBarra = 36;
  const espaco = GRAFICO_LARGURA / faixas.length;

  return (
    <>
      <div className="dashboard-chart" role="img" aria-label="Distribuição das notas finais">
        {notas.length > 0 ? (
          <>
            <div className="legend">
              <span><i className="sq bar-below-cut" />Abaixo do corte ({formatadorDecimal.format(NOTA_CORTE / 10)}) · {formatadorInteiro.format(totalAbaixo)}</span>
              <span><i className="sq bar-passed" />Aprovado · {formatadorInteiro.format(totalAprovado)}</span>
            </div>
            <p className="viz-subtitulo">Média geral: {formatadorDecimal.format((media ?? 0) / 10)}</p>
            <svg viewBox={`0 0 ${LARGURA} ${ALTURA + 18}`} aria-hidden="true">
              {linhaBase()}
              {faixas.map((faixa, indice) => {
                const altura = GRAFICO_ALTURA * faixa.quantidade / teto;
                const x = EIXO_X + espaco * indice + (espaco - larguraBarra) / 2;
                return (
                  <g key={faixa.de}>
                    <rect
                      className={abaixoDoCorte(faixa) ? 'bar-below-cut' : 'bar-passed'}
                      x={x}
                      y={EIXO_Y + GRAFICO_ALTURA - altura}
                      width={larguraBarra}
                      height={altura}
                      rx="4"
                    />
                    {faixa.quantidade > 0
                      ? <text x={x + larguraBarra / 2} y={EIXO_Y + GRAFICO_ALTURA - altura - 4} textAnchor="middle">{faixa.quantidade}</text>
                      : null}
                    <text x={x + larguraBarra / 2} y={ALTURA - 8} textAnchor="middle">
                      {faixa.de / 10}–{faixa.ate / 10}
                    </text>
                  </g>
                );
              })}
              <text x={EIXO_X + GRAFICO_LARGURA / 2} y={ALTURA + 12} textAnchor="middle">Nota final</text>
            </svg>
          </>
        ) : <div className="viz-vazio">Nenhuma nota registrada para os filtros atuais.</div>}
      </div>
      {tabelaDados(
        ['Faixa', 'Matrículas', 'Situação'],
        faixas.map((faixa) => [
          `${faixa.de / 10}–${faixa.ate / 10}`,
          faixa.quantidade,
          abaixoDoCorte(faixa) ? 'Abaixo do corte' : 'Aprovado',
        ]),
      )}
    </>
  );
}
