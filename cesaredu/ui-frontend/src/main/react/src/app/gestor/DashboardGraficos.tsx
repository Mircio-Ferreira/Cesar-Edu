import type { DashboardDados } from './dashboard-api';

type Serie = DashboardDados['evolucao'][number];
type ResumoCurso = DashboardDados['resumoCursos'][number];

const LARGURA = 720;
const ALTURA = 210;
const EIXO_X = 42;
const EIXO_Y = 12;
const GRAFICO_LARGURA = LARGURA - EIXO_X - 12;
const GRAFICO_ALTURA = ALTURA - EIXO_Y - 36;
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
      <div className="dashboard-chart" role="img" aria-label="Matrículas novas e aulas concluídas nos últimos doze meses">
        <div className="legend">
          <span><i className="enrollments" />Novas matrículas</span>
          <span><i className="completions" />Aulas concluídas</span>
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
        ['Mês', 'Novas matrículas', 'Aulas concluídas'],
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
          <span><i className="bar-current" />Mês atual</span>
          <span><i className="bar-previous" />Meses anteriores</span>
          <span><i className="completions" />Meta mensal</span>
        </div>
        {temDados ? (
          <svg viewBox={`0 0 ${LARGURA} ${ALTURA}`} aria-hidden="true">
            {[0, 1, 2, 3, 4].map((passo) => {
              const y = EIXO_Y + GRAFICO_ALTURA * (1 - passo / 4);
              return <line key={passo} className="axis-grid" x1={EIXO_X} x2={LARGURA - 12} y1={y} y2={y} />;
            })}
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
            {meta > 0 ? <line className="goal-line" x1={EIXO_X} x2={LARGURA - 12} y1={topo} y2={topo} /> : null}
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

  return (
    <>
      <div className="dashboard-chart status" role="img" aria-label="Status das matrículas por curso">
        {cursos.length > 0 ? (
          <>
            <div className="dashboard-status-list">
              {cursos.map((curso) => {
                const total = curso.naoIniciadas + curso.emAndamento + curso.concluidas;
                return (
                  <div className="dashboard-status-row" key={curso.identificador}>
                    <span className="dashboard-status-name" title={curso.titulo}>{curso.titulo}</span>
                    <div className="dashboard-status-bar" aria-label={`${curso.titulo}: ${total} matrículas`}>
                      <i className="complete" style={{ width: `${100 * curso.concluidas / total}%` }} />
                      <i className="in-progress" style={{ width: `${100 * curso.emAndamento / total}%` }} />
                      <i className="not-started" style={{ width: `${100 * curso.naoIniciadas / total}%` }} />
                    </div>
                  </div>
                );
              })}
            </div>
            <div className="dashboard-status-legend">
              <span><i className="complete" />Concluído</span>
              <span><i className="in-progress" />Em andamento</span>
              <span><i className="not-started" />Não iniciado</span>
            </div>
          </>
        ) : <div className="viz-vazio">Sem matrículas para os filtros atuais.</div>}
      </div>
      {tabelaDados(
        ['Curso', 'Concluídas', 'Em andamento', 'Não iniciadas', 'Total'],
        cursos.map((curso) => [
          curso.titulo,
          curso.concluidas,
          curso.emAndamento,
          curso.naoIniciadas,
          curso.concluidas + curso.emAndamento + curso.naoIniciadas,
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
  const aprovadas = notas.filter((nota) => nota >= 70).length;
  const larguraBarra = 36;
  const espaco = GRAFICO_LARGURA / faixas.length;

  return (
    <>
      <div className="dashboard-chart" role="img" aria-label="Distribuição das notas finais">
        {notas.length > 0 ? (
          <>
            <p className="small muted">
              Média geral: {formatadorDecimal.format(media ?? 0)} / 100 · {aprovadas} aprovadas no corte de 70
            </p>
            <svg viewBox={`0 0 ${LARGURA} ${ALTURA}`} aria-hidden="true">
              {[0, 1, 2, 3, 4].map((passo) => {
                const y = EIXO_Y + GRAFICO_ALTURA * (1 - passo / 4);
                return <line key={passo} className="axis-grid" x1={EIXO_X} x2={LARGURA - 12} y1={y} y2={y} />;
              })}
              {faixas.map((faixa, indice) => {
                const altura = GRAFICO_ALTURA * faixa.quantidade / teto;
                const x = EIXO_X + espaco * indice + (espaco - larguraBarra) / 2;
                return (
                  <g key={faixa.de}>
                    <rect
                      className={faixa.ate <= 70 ? 'bar-below-cut' : 'bar-passed'}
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
            </svg>
            <div className="legend">
              <span><i className="enrollments" />Abaixo do corte (menos de 70)</span>
              <span><i className="bar-previous" />Aprovado</span>
            </div>
          </>
        ) : <div className="viz-vazio">Nenhuma nota registrada para os filtros atuais.</div>}
      </div>
      {tabelaDados(
        ['Faixa da nota', 'Matrículas'],
        faixas.map((faixa) => [`${formatadorInteiro.format(faixa.de)}–${formatadorInteiro.format(faixa.ate)}`, faixa.quantidade]),
      )}
    </>
  );
}
