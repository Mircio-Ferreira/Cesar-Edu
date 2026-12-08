import { useEffect, useMemo, useState, type FormEvent, type KeyboardEvent } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Navigate } from 'react-router';
import { mensagemErro, useAutenticacao } from '../../d5';
import '../aluno/aluno.css';
import {
  consultarDashboard,
  listarAuditoria,
  salvarVisualizacao,
  type DashboardAuditoria,
  type DashboardDados,
  type FiltrosDashboard,
} from './dashboard-api';
import { GraficoEvolucao, GraficoHoras, GraficoNotas, GraficoStatus } from './DashboardGraficos';

const FILTROS_INICIAIS: FiltrosDashboard = { trilha: '', curso: '', periodo: '30', status: '' };
const MOEDA = new Intl.NumberFormat('pt-BR', { maximumFractionDigits: 1 });
const PERCENTUAL = new Intl.NumberFormat('pt-BR', { maximumFractionDigits: 1 });
const INTEIRO = new Intl.NumberFormat('pt-BR', { maximumFractionDigits: 0 });
const POR_PAGINA = 10;

type Modal = 'save' | 'audit' | null;
type ColunaOrdem = 'nome' | 'secretaria' | 'status' | 'avanco' | 'nota' | 'ultimo';
type DirecaoOrdem = 'asc' | 'desc';

interface Ordenacao {
  coluna: ColunaOrdem;
  direcao: DirecaoOrdem;
}

function mesmosFiltros(a: FiltrosDashboard, b: FiltrosDashboard): boolean {
  return a.trilha === b.trilha && a.curso === b.curso && a.periodo === b.periodo && a.status === b.status;
}

function normalizar(texto: string): string {
  return texto.normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLocaleLowerCase('pt-BR');
}

function leituraOrdenacao(layout: string): Ordenacao {
  try {
    const valor = JSON.parse(layout) as Partial<Ordenacao>;
    if (
      typeof valor.coluna === 'string'
      && ['nome', 'secretaria', 'status', 'avanco', 'nota', 'ultimo'].includes(valor.coluna)
      && (valor.direcao === 'asc' || valor.direcao === 'desc')
    ) {
      return { coluna: valor.coluna as ColunaOrdem, direcao: valor.direcao };
    }
  } catch {
    // Layout legado ou inválido: mantém a ordenação padrão.
  }
  return { coluna: 'avanco', direcao: 'desc' };
}

function iniciais(nome: string): string {
  const partes = nome.trim().split(/\s+/).filter(Boolean);
  if (partes.length === 0) return '—';
  return `${partes[0][0]}${partes.length > 1 ? partes[partes.length - 1][0] : ''}`.toLocaleUpperCase('pt-BR');
}

function dataRecife(data = new Date()): { ano: number; mes: number; dia: number } {
  const partes = new Intl.DateTimeFormat('en-CA', {
    timeZone: 'America/Recife',
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
  }).formatToParts(data);
  return {
    ano: Number(partes.find((parte) => parte.type === 'year')?.value),
    mes: Number(partes.find((parte) => parte.type === 'month')?.value),
    dia: Number(partes.find((parte) => parte.type === 'day')?.value),
  };
}

function dataRelativa(data: string | null): string {
  if (!data) return 'Sem atividade';
  const [ano, mes, dia] = data.split('-').map(Number);
  if (!ano || !mes || !dia) return '—';
  const hoje = dataRecife();
  const diferenca = Math.round(
    (Date.UTC(hoje.ano, hoje.mes - 1, hoje.dia) - Date.UTC(ano, mes - 1, dia)) / 86_400_000,
  );
  if (diferenca === 0) return 'hoje';
  if (diferenca === 1) return 'há 1 dia';
  if (diferenca > 1) return `há ${INTEIRO.format(diferenca)} dias`;
  if (diferenca === -1) return 'amanhã';
  return `em ${INTEIRO.format(-diferenca)} dias`;
}

function resumoMeta(evolucao: DashboardDados['evolucao']) {
  if (evolucao.length === 0) return null;
  const atual = evolucao[evolucao.length - 1];
  const [ano, mes] = atual.mes.split('-').map(Number);
  const mesesAnteriores = evolucao.slice(Math.max(0, evolucao.length - 4), -1);
  const mediaAnterior = mesesAnteriores.length
    ? mesesAnteriores.reduce((soma, item) => soma + item.horasConcluidas, 0) / mesesAnteriores.length
    : 0;
  const referencia = new Intl.DateTimeFormat('pt-BR', {
    month: 'long',
    year: 'numeric',
    timeZone: 'UTC',
  }).format(new Date(Date.UTC(ano, mes - 1, 1)));
  const hoje = dataRecife();
  const diasNoMes = new Date(Date.UTC(ano, mes, 0)).getUTCDate();

  return {
    referencia,
    mediaAnterior,
    diasRestantes: ano === hoje.ano && mes === hoje.mes ? Math.max(0, diasNoMes - hoje.dia) : 0,
    metaSugerida: Math.max(10, Math.ceil(((mediaAnterior || atual.horasConcluidas || 10) * 1.1) / 10) * 10),
  };
}

function classeStatus(status: string): string {
  if (status === 'Concluído') return 'green';
  if (status === 'Em Andamento') return 'orange';
  return '';
}

function paginasVisiveis(total: number, atual: number): (number | '…')[] {
  if (total <= 7) return Array.from({ length: total }, (_, indice) => indice + 1);
  const inicio = Math.max(2, atual - 1);
  const fim = Math.min(total - 1, atual + 1);
  const resultado: (number | '…')[] = [1];
  if (inicio > 2) resultado.push('…');
  for (let pagina = inicio; pagina <= fim; pagina += 1) resultado.push(pagina);
  if (fim < total - 1) resultado.push('…');
  resultado.push(total);
  return resultado;
}

function Indicador({
  titulo,
  valor,
  detalhe,
  tom = '',
}: {
  titulo: string;
  valor: string | number;
  detalhe: string;
  tom?: string;
}) {
  return (
    <article className="ce-card kpi">
      <span className="small muted">{titulo}</span>
      <span className="v">{valor}</span>
      <span className={`d ${tom}`}>{detalhe}</span>
    </article>
  );
}

function TabelaAuditoria({ registros }: { registros: DashboardAuditoria[] }) {
  return (
    <table className="t">
      <thead><tr><th>Quando</th><th>Parâmetros</th><th>Tempo</th></tr></thead>
      <tbody>
        {registros.map((registro, indice) => (
          <tr key={`${registro.instante}-${indice}`}>
            <td>{new Date(registro.instante).toLocaleString('pt-BR')}</td>
            <td><code>{registro.parametros}</code></td>
            <td>{registro.tempoRespostaMilissegundos} ms</td>
          </tr>
        ))}
        {registros.length === 0 && <tr><td colSpan={3} className="muted">Nenhuma consulta registrada.</td></tr>}
      </tbody>
    </table>
  );
}

export function Dashboard() {
  const { autorizacoes, alteracaoCredencialPendente } = useAutenticacao();
  const [filtros, setFiltros] = useState<FiltrosDashboard>(FILTROS_INICIAIS);
  const [rascunho, setRascunho] = useState<FiltrosDashboard>(FILTROS_INICIAIS);
  const [secretaria, setSecretaria] = useState('');
  const [secretariaRascunho, setSecretariaRascunho] = useState('');
  const [nomeVisualizacao, setNomeVisualizacao] = useState('');
  const [metaHoras, setMetaHoras] = useState<number | null>(null);
  const [erroMeta, setErroMeta] = useState('');
  const [erroNome, setErroNome] = useState('');
  const [busca, setBusca] = useState('');
  const [modal, setModal] = useState<Modal>(null);
  const [toast, setToast] = useState('');
  const [pagina, setPagina] = useState(1);
  const [ordenacao, setOrdenacao] = useState<Ordenacao>({ coluna: 'avanco', direcao: 'desc' });
  const consulta = useQuery({
    queryKey: ['dashboard-gestor', filtros],
    queryFn: () => consultarDashboard(filtros),
  });
  const auditoria = useQuery({
    queryKey: ['dashboard-auditoria'],
    queryFn: listarAuditoria,
    enabled: modal === 'audit',
  });
  const cliente = useQueryClient();
  const salvar = useMutation({
    mutationFn: (dados: { nome: string; filtros: FiltrosDashboard; metaHoras: number; layout: string }) =>
      salvarVisualizacao(dados.nome, dados.filtros, dados.metaHoras, dados.layout),
    onSuccess: async () => {
      setNomeVisualizacao('');
      setErroMeta('');
      setErroNome('');
      setModal(null);
      setToast('Visualização salva.');
      await cliente.invalidateQueries({ queryKey: ['dashboard-gestor'] });
    },
  });

  useEffect(() => {
    if (!toast) return;
    const temporizador = window.setTimeout(() => setToast(''), 3500);
    return () => window.clearTimeout(temporizador);
  }, [toast]);

  useEffect(() => {
    setPagina(1);
  }, [busca, secretaria, ordenacao, filtros]);

  const dados = consulta.data;
  const servidores = useMemo(() => {
    const termo = normalizar(busca.trim());
    const registros = (dados?.servidores ?? []).filter((servidor) => {
      if (secretaria && servidor.secretaria !== secretaria) return false;
      return !termo || normalizar(`${servidor.nome} ${servidor.identificador} ${servidor.secretaria}`).includes(termo);
    });
    const statusOrdem: Record<string, number> = {
      'Não Iniciado': 0,
      'Em Andamento': 1,
      'Concluído': 2,
    };
    const valor = (servidor: DashboardDados['servidores'][number]): string | number => {
      switch (ordenacao.coluna) {
        case 'nome': return servidor.nome;
        case 'secretaria': return servidor.secretaria;
        case 'status': return statusOrdem[servidor.status] ?? -1;
        case 'avanco': return servidor.avancoTrilha;
        case 'nota': return servidor.notaFinal;
        case 'ultimo': return servidor.ultimoAcesso ?? '';
      }
    };
    return registros.sort((a, b) => {
      const primeiro = valor(a);
      const segundo = valor(b);
      const comparacao = typeof primeiro === 'string' && typeof segundo === 'string'
        ? primeiro.localeCompare(segundo, 'pt-BR', { sensitivity: 'base' })
        : Number(primeiro) - Number(segundo);
      return ordenacao.direcao === 'asc' ? comparacao : -comparacao;
    });
  }, [busca, dados?.servidores, ordenacao, secretaria]);

  if (!autorizacoes.includes('GESTOR') || alteracaoCredencialPendente) {
    return <Navigate to="/inicio" replace />;
  }

  function selecionarTrilha(identificador: string) {
    const trilha = dados?.trilhas.find((item) => item.identificador === identificador);
    setRascunho({ ...rascunho, trilha: identificador, curso: '' });
    setSecretariaRascunho(trilha?.nome ?? '');
  }

  function selecionarSecretaria(nome: string) {
    const trilha = dados?.trilhas.find((item) => item.nome === nome);
    setSecretariaRascunho(nome);
    setRascunho({ ...rascunho, trilha: trilha?.identificador ?? '', curso: '' });
  }

  function aplicarFiltros(evento: FormEvent) {
    evento.preventDefault();
    setFiltros({ ...rascunho });
    setSecretaria(secretariaRascunho);
  }

  function selecionarVisualizacao(nome: string) {
    if (nome === '') {
      setFiltros(FILTROS_INICIAIS);
      setRascunho(FILTROS_INICIAIS);
      setSecretaria('');
      setSecretariaRascunho('');
      setMetaHoras(null);
      setOrdenacao({ coluna: 'avanco', direcao: 'desc' });
      return;
    }
    const visualizacao = dados?.visualizacoes.find((item) => item.nome === nome);
    if (!visualizacao || !dados) return;
    const trilhaSelecionada = dados.trilhas.find((item) => item.identificador === visualizacao.filtros.trilha);
    setFiltros(visualizacao.filtros);
    setRascunho(visualizacao.filtros);
    setSecretaria(trilhaSelecionada?.nome ?? '');
    setSecretariaRascunho(trilhaSelecionada?.nome ?? '');
    setMetaHoras(visualizacao.metaHorasMensais);
    setOrdenacao(leituraOrdenacao(visualizacao.layout));
  }

  function enviarVisualizacao(evento: FormEvent) {
    evento.preventDefault();
    const nome = nomeVisualizacao.trim();
    if (nome.length < 3) {
      setErroNome('Informe um nome com pelo menos 3 caracteres.');
      return;
    }
    const metaAtual = metaHoras
      ?? (dados?.metaHorasMensais || resumoMeta(dados?.evolucao ?? [])?.metaSugerida || 0);
    if (metaAtual < 1) {
      setErroMeta('Defina uma meta mensal de pelo menos 1 hora.');
      return;
    }
    salvar.mutate({
      nome,
      filtros,
      metaHoras: metaAtual,
      layout: JSON.stringify(ordenacao),
    });
  }

  function ordenar(coluna: ColunaOrdem) {
    setOrdenacao((atual) => ({
      coluna,
      direcao: atual.coluna === coluna
        ? atual.direcao === 'asc' ? 'desc' : 'asc'
        : coluna === 'nome' || coluna === 'secretaria' ? 'asc' : 'desc',
    }));
  }

  function tecladoOrdenar(evento: KeyboardEvent<HTMLTableCellElement>, coluna: ColunaOrdem) {
    if (evento.key === 'Enter' || evento.key === ' ') {
      evento.preventDefault();
      ordenar(coluna);
    }
  }

  function exportarRelatorio() {
    const cabecalho = ['id_servidor', 'nome', 'secretaria', 'status', 'avanco_pct', 'nota_final', 'ultimo_acesso'];
    const escapar = (valor: string | number | null) => `"${String(valor ?? '').replace(/"/g, '""')}"`;
    const linhas = servidores.map((servidor) => [
      servidor.identificador,
      servidor.nome,
      servidor.secretaria,
      servidor.status,
      Math.round(servidor.avancoTrilha),
      servidor.notaFinal.toFixed(1),
      servidor.ultimoAcesso ?? '',
    ].map(escapar).join(','));
    const arquivo = new Blob(['\uFEFF', [cabecalho.join(','), ...linhas].join('\n')], {
      type: 'text/csv;charset=utf-8',
    });
    const url = URL.createObjectURL(arquivo);
    const link = document.createElement('a');
    link.href = url;
    link.download = `relatorio-dashboard-${new Date().toISOString().slice(0, 10)}.csv`;
    link.click();
    window.setTimeout(() => URL.revokeObjectURL(url), 0);
    setToast(`Relatório exportado com ${INTEIRO.format(servidores.length)} servidores.`);
  }

  const paginas = Math.max(1, Math.ceil(servidores.length / POR_PAGINA));
  const paginaAtual = Math.min(pagina, paginas);
  const servidoresDaPagina = servidores.slice((paginaAtual - 1) * POR_PAGINA, paginaAtual * POR_PAGINA);
  const secretariaOpcoes = [...new Set((dados?.trilhas ?? []).map((trilha) => trilha.nome))]
    .sort((a, b) => a.localeCompare(b, 'pt-BR'));
  const detalhesMeta = dados ? resumoMeta(dados.evolucao) : null;
  const metaInicial = dados?.metaHorasMensais || detalhesMeta?.metaSugerida || 0;
  const metaAtual = metaHoras ?? metaInicial;
  const horasAtuais = dados?.horasConcluidasMes ?? 0;
  const progressoMeta = metaAtual > 0 ? Math.min(100, 100 * horasAtuais / metaAtual) : 0;
  const totalMatriculas = (dados?.resumoCursos ?? []).reduce((soma, curso) => soma + curso.matriculas, 0);
  const matriculasConcluidas = (dados?.resumoCursos ?? [])
    .reduce((soma, curso) => soma + curso.concluidas, 0);
  const horasFaltantes = Math.max(0, metaAtual - horasAtuais);
  const rodapeMeta = detalhesMeta
    ? [
      metaAtual > 0
        ? horasFaltantes > 0
          ? `Faltam ${INTEIRO.format(horasFaltantes)} h para a meta`
          : 'Meta atingida'
        : 'Defina a meta mensal',
      `${INTEIRO.format(detalhesMeta.diasRestantes)} dias restantes no mês`,
      `média dos 3 meses anteriores: ${INTEIRO.format(detalhesMeta.mediaAnterior)} h`,
      !dados?.metaHorasMensais && metaHoras === null ? '(meta sugerida: média + 10%)' : '',
    ].filter(Boolean).join(' · ')
    : '';
  const visualizacaoGeralAtiva = mesmosFiltros(filtros, FILTROS_INICIAIS);

  return (
    <div className="gestor-page dashboard-page">
          <header className="page-head dashboard-page-head">
            <div>
              <h1>Dashboard</h1>
              <p>
                {dados
                  ? `${dados.trilhas.length} ${dados.trilhas.length === 1 ? 'trilha' : 'trilhas'} sob gestão · ${dados.cursos.length} ${dados.cursos.length === 1 ? 'curso' : 'cursos'}`
                  : 'Indicadores das trilhas e dos servidores sob sua responsabilidade.'}
              </p>
            </div>
            <div className="actions">
              <button className="ce-btn sec" type="button" onClick={exportarRelatorio} disabled={!dados}>
                Exportar relatório
              </button>
              <button className="ce-btn ghost" type="button" onClick={() => setModal('audit')}>
                Log de auditoria ({auditoria.data?.length ?? 0})
              </button>
              <button
                className="ce-btn accent"
                type="button"
                onClick={() => {
                  salvar.reset();
                  setErroMeta('');
                  setErroNome('');
                  setModal('save');
                }}
              >
                Salvar visualização
              </button>
            </div>
          </header>

          {consulta.isLoading && (
            <div className="notice blue" role="status">
              <b>Carregando indicadores…</b>
              <p>Buscando os dados das trilhas e dos servidores sob sua responsabilidade.</p>
            </div>
          )}
          {consulta.isError && (
            <div className="notice red" role="alert">
              <b>Não foi possível carregar o dashboard.</b>
              <p>{mensagemErro(consulta.error)}</p>
              <button className="ce-btn sm" type="button" onClick={() => void consulta.refetch()}>Tentar novamente</button>
            </div>
          )}

          {dados && (
            <>
              <section className="dashboard-views" aria-label="Visualizações salvas">
                <b className="small muted">Visualizações salvas:</b>
                <button
                  className={`chip${visualizacaoGeralAtiva ? ' on' : ''}`}
                  type="button"
                  onClick={() => selecionarVisualizacao('')}
                >
                  Visão geral
                </button>
                {dados.visualizacoes.map((visualizacao) => (
                  <button
                    className={`chip${mesmosFiltros(filtros, visualizacao.filtros) ? ' on' : ''}`}
                    key={visualizacao.nome}
                    type="button"
                    onClick={() => selecionarVisualizacao(visualizacao.nome)}
                  >
                    {visualizacao.nome}
                  </button>
                ))}
              </section>

              <form className="ce-card dashboard-filter-form" onSubmit={aplicarFiltros}>
                <div className="field">
                  <label htmlFor="dashboard-trilha">Trilha</label>
                  <select
                    id="dashboard-trilha"
                    value={rascunho.trilha}
                    onChange={(evento) => selecionarTrilha(evento.target.value)}
                  >
                    <option value="">Todas as minhas trilhas</option>
                    {dados.trilhas.map((trilha) => (
                      <option key={trilha.identificador} value={trilha.identificador}>{trilha.nome}</option>
                    ))}
                  </select>
                </div>
                <div className="field">
                  <label htmlFor="dashboard-periodo">Período</label>
                  <select
                    id="dashboard-periodo"
                    value={rascunho.periodo}
                    onChange={(evento) => setRascunho({
                      ...rascunho,
                      periodo: evento.target.value as FiltrosDashboard['periodo'],
                    })}
                  >
                    <option value="30">Últimos 30 dias</option>
                    <option value="90">Últimos 90 dias</option>
                    <option value="ano">Ano atual</option>
                    <option value="todos">Todo o histórico</option>
                  </select>
                </div>
                <div className="field">
                  <label htmlFor="dashboard-curso">Curso</label>
                  <select
                    id="dashboard-curso"
                    value={rascunho.curso}
                    onChange={(evento) => setRascunho({ ...rascunho, curso: evento.target.value })}
                  >
                    <option value="">Todos os cursos</option>
                    {dados.cursos
                      .filter((curso) => !rascunho.trilha || curso.trilhaIdentificador === rascunho.trilha)
                      .map((curso) => (
                        <option key={curso.identificador} value={curso.identificador}>{curso.titulo}</option>
                      ))}
                  </select>
                </div>
                <div className="field">
                  <label htmlFor="dashboard-secretaria">Secretaria</label>
                  <select
                    id="dashboard-secretaria"
                    value={secretariaRascunho}
                    onChange={(evento) => selecionarSecretaria(evento.target.value)}
                  >
                    <option value="">Todas as secretarias</option>
                    {secretariaOpcoes.map((nome) => <option key={nome} value={nome}>{nome}</option>)}
                  </select>
                </div>
                <div className="field">
                  <label htmlFor="dashboard-status">Status</label>
                  <select
                    id="dashboard-status"
                    value={rascunho.status}
                    onChange={(evento) => setRascunho({
                      ...rascunho,
                      status: evento.target.value as FiltrosDashboard['status'],
                    })}
                  >
                    <option value="">Todos os status</option>
                    <option value="nao_iniciado">Não iniciado</option>
                    <option value="andamento">Em andamento</option>
                    <option value="concluido">Concluído</option>
                  </select>
                </div>
                <button className="ce-btn" type="submit">Aplicar filtros</button>
              </form>

              <section className="dashboard-kpis" aria-label="Indicadores principais">
                <Indicador
                  titulo="Servidores ativos na trilha"
                  valor={dados.indicadores.servidoresAtivos}
                  detalhe={`${dados.trilhas.length} ${dados.trilhas.length === 1 ? 'trilha' : 'trilhas'} sob gestão`}
                />
                <Indicador
                  titulo="Conclusão da trilha"
                  valor={`${PERCENTUAL.format(dados.indicadores.taxaConclusao)}%`}
                  detalhe={`${INTEIRO.format(matriculasConcluidas)} de ${INTEIRO.format(totalMatriculas)} matrículas concluídas`}
                  tom="neu"
                />
                <Indicador
                  titulo="Aprovação na 1ª tentativa"
                  valor={`${PERCENTUAL.format(dados.indicadores.aprovacaoPrimeiraTentativa)}%`}
                  detalhe="Com base nas tentativas registradas"
                  tom={dados.indicadores.aprovacaoPrimeiraTentativa < 60 ? 'neg' : ''}
                />
                <Indicador
                  titulo="Taxa de evasão"
                  valor={`${PERCENTUAL.format(dados.indicadores.evasao)}%`}
                  detalhe="Inatividade estimada > 15 dias"
                  tom={dados.indicadores.evasao > 10 ? 'neg' : ''}
                />
              </section>

              <section className="ce-card dashboard-meta-card" aria-label="Meta mensal de horas de capacitação">
                <div className="card-head">
                  <h2>Meta mensal de horas de capacitação</h2>
                  <span className={`ce-badge ${metaAtual > 0 && progressoMeta >= 100 ? 'green' : 'orange'}`}>
                    {metaAtual > 0 ? `${PERCENTUAL.format(100 * horasAtuais / metaAtual)}% da meta` : 'Meta não definida'}
                  </span>
                </div>
                <div className="ce-row between wrap">
                  <h2>{INTEIRO.format(horasAtuais)} h concluídas</h2>
                  <label className="ce-row small muted" htmlFor="dashboard-meta-horas">
                    <span>{detalhesMeta ? `Meta de ${detalhesMeta.referencia}:` : 'Meta do mês:'}</span>
                    <span className="field" style={{ width: 110 }}>
                      <input
                        id="dashboard-meta-horas"
                        type="number"
                        min={1}
                        step={10}
                        value={metaHoras ?? metaInicial}
                        onChange={(evento) => {
                          setErroMeta('');
                          setMetaHoras(evento.target.value === '' ? 0 : Number(evento.target.value));
                        }}
                      />
                    </span>
                    <span>h</span>
                  </label>
                </div>
                <div className={`ce-progress lg${progressoMeta >= 100 && metaAtual > 0 ? ' green' : ''}`} role="progressbar"
                  aria-label="Progresso da meta mensal"
                  aria-valuenow={progressoMeta}
                  aria-valuemin={0}
                  aria-valuemax={100}>
                  <i style={{ width: `${progressoMeta}%` }} />
                </div>
                <span className="small muted">{rodapeMeta}</span>
              </section>

              <section className="dashboard-grid" aria-label="Evolução e horas">
                <article className="ce-card dashboard-chart-card">
                  <h2>Matrículas e aulas concluídas por mês</h2>
                  <GraficoEvolucao dados={dados.evolucao} />
                </article>
                <article className="ce-card dashboard-chart-card">
                  <h2>Horas de capacitação concluídas por mês</h2>
                  <GraficoHoras dados={dados.evolucao} meta={metaAtual} />
                </article>
              </section>

              <section className="dashboard-grid" aria-label="Status e notas">
                <article className="ce-card dashboard-chart-card">
                  <h2>Status das matrículas por curso</h2>
                  <GraficoStatus dados={dados.resumoCursos} />
                </article>
                <article className="ce-card dashboard-chart-card">
                  <h2>Distribuição das notas finais</h2>
                  <GraficoNotas notas={dados.notasFinais} />
                </article>
              </section>

              <section className="ce-card flat" aria-labelledby="dashboard-cursos-titulo">
                <div className="dashboard-table-heading"><h2 id="dashboard-cursos-titulo">Média e reprovação por curso</h2></div>
                <div className="dashboard-table-scroll">
                  <table className="t">
                    <thead>
                      <tr><th>Curso</th><th>Média</th><th>Reprovação</th><th>1ª tentativa</th></tr>
                    </thead>
                    <tbody>
                      {[...dados.resumoCursos]
                        .sort((a, b) => b.indiceReprovacao - a.indiceReprovacao)
                        .map((curso) => {
                          const cor = curso.indiceReprovacao <= 10
                            ? 'green'
                            : curso.indiceReprovacao <= 20 ? 'yellow' : 'red';
                          return (
                            <tr key={curso.identificador}>
                              <td>
                                <b className="strong">{curso.titulo}</b>
                                <br />
                                <span className="small muted">{INTEIRO.format(curso.matriculas)} matrículas</span>
                              </td>
                              <td className="strong">{MOEDA.format(curso.mediaFinal)}</td>
                              <td><span className={`ce-badge ${cor}`}>{PERCENTUAL.format(curso.indiceReprovacao)}%</span></td>
                              <td>{PERCENTUAL.format(curso.aprovacaoPrimeiraTentativa)}%</td>
                            </tr>
                          );
                        })}
                      {dados.resumoCursos.length === 0 && (
                        <tr><td colSpan={4} className="muted">Sem cursos para os filtros atuais.</td></tr>
                      )}
                    </tbody>
                  </table>
                </div>
              </section>

              <section className="ce-card flat" aria-labelledby="dashboard-servidores-titulo">
                <div className="dashboard-table-top">
                  <div><h2 id="dashboard-servidores-titulo">Acompanhamento dos servidores</h2></div>
                  <div className="field">
                    <label className="visually-hidden" htmlFor="dashboard-busca">Buscar servidor ou matrícula</label>
                    <input
                      id="dashboard-busca"
                      aria-label="Buscar servidor ou matrícula"
                      placeholder="Buscar servidor ou matrícula"
                      value={busca}
                      onChange={(evento) => setBusca(evento.target.value)}
                    />
                  </div>
                </div>
                <div className="dashboard-table-scroll">
                  <table className="t">
                    <thead>
                      <tr>
                        {([
                          ['nome', 'Servidor'],
                          ['secretaria', 'Secretaria'],
                          ['status', 'Status'],
                          ['avanco', 'Avanço na trilha'],
                          ['nota', 'Nota'],
                          ['ultimo', 'Último acesso'],
                        ] as [ColunaOrdem, string][]).map(([coluna, rotulo]) => (
                          <th
                            className="sort"
                            data-dir={ordenacao.coluna === coluna ? ordenacao.direcao : ''}
                            aria-sort={ordenacao.coluna === coluna
                              ? ordenacao.direcao === 'asc' ? 'ascending' : 'descending'
                              : 'none'}
                            key={coluna}
                            onClick={() => ordenar(coluna)}
                            onKeyDown={(evento) => tecladoOrdenar(evento, coluna)}
                            tabIndex={0}
                          >
                            {rotulo}
                          </th>
                        ))}
                      </tr>
                    </thead>
                    <tbody>
                      {servidoresDaPagina.map((servidor) => (
                        <tr key={servidor.identificador}>
                          <td>
                            <div className="who">
                              <span className="avatar">{iniciais(servidor.nome)}</span>
                              <div>
                                <b className="strong">{servidor.nome}</b>
                                <small>{servidor.identificador}</small>
                              </div>
                            </div>
                          </td>
                          <td>{servidor.secretaria}</td>
                          <td><span className={`ce-badge ${classeStatus(servidor.status)}`}>{servidor.status}</span></td>
                          <td>
                            <div className="bar">
                              <div className={`ce-progress${servidor.avancoTrilha >= 100 ? ' green' : ''}`}>
                                <i style={{ width: `${Math.min(100, Math.max(0, servidor.avancoTrilha))}%` }} />
                              </div>
                              <b className="small">{PERCENTUAL.format(servidor.avancoTrilha)}%</b>
                            </div>
                          </td>
                          <td className="strong">{MOEDA.format(servidor.notaFinal)}</td>
                          <td className="muted">{dataRelativa(servidor.ultimoAcesso)}</td>
                        </tr>
                      ))}
                      {servidoresDaPagina.length === 0 && (
                        <tr><td colSpan={6} className="muted">Nenhum servidor encontrado para os filtros atuais.</td></tr>
                      )}
                    </tbody>
                  </table>
                </div>
                <div className="dashboard-pagination">
                  <span className="small muted">
                    {servidores.length === 0
                      ? 'Nenhum servidor'
                      : `Mostrando ${(paginaAtual - 1) * POR_PAGINA + 1}–${Math.min(paginaAtual * POR_PAGINA, servidores.length)} de ${INTEIRO.format(servidores.length)} servidores`}
                  </span>
                  <div className="pages" aria-label="Paginação dos servidores">
                    <button type="button" disabled={paginaAtual <= 1} onClick={() => setPagina(paginaAtual - 1)}>
                      Anterior
                    </button>
                    {paginasVisiveis(paginas, paginaAtual).map((item, indice) => item === '…'
                      ? <span className="small muted" key={`ellipsis-${indice}`}>…</span>
                      : (
                        <button
                          className={item === paginaAtual ? 'on' : ''}
                          type="button"
                          aria-current={item === paginaAtual ? 'page' : undefined}
                          aria-label={`Página ${item}`}
                          key={item}
                          onClick={() => setPagina(item)}
                        >
                          {item}
                        </button>
                      ))}
                    <button type="button" disabled={paginaAtual >= paginas} onClick={() => setPagina(paginaAtual + 1)}>
                      Próxima
                    </button>
                  </div>
                </div>
              </section>
            </>
          )}
        {modal && (
          <div
            className="ce-modal dashboard-modal aberto"
            onMouseDown={(evento) => {
              if (evento.target === evento.currentTarget) setModal(null);
            }}
          >
            {modal === 'save' ? (
              <form
                className="box"
                role="dialog"
                aria-modal="true"
                aria-labelledby="dashboard-modal-salvar-titulo"
                onSubmit={enviarVisualizacao}
              >
                <h2 id="dashboard-modal-salvar-titulo">Salvar visualização</h2>
                <p className="muted">
                  Guarda os filtros e a meta mensal atuais. Usar um nome existente atualiza a visualização.
                </p>
                <div className={`field${erroNome || erroMeta || salvar.isError ? ' error' : ''}`}>
                  <label htmlFor="dashboard-nome-visualizacao">Nome da visualização</label>
                  <input
                    id="dashboard-nome-visualizacao"
                    type="text"
                    placeholder="Ex.: Educação · último trimestre"
                    maxLength={60}
                    minLength={3}
                    required
                    value={nomeVisualizacao}
                    onChange={(evento) => {
                      setNomeVisualizacao(evento.target.value);
                      setErroNome('');
                    }}
                  />
                </div>
                {(erroNome || erroMeta || salvar.isError) && (
                  <p className="erro" role="alert">{erroNome || erroMeta || mensagemErro(salvar.error)}</p>
                )}
                <div className="actions">
                  <button className="ce-btn sec" type="button" onClick={() => setModal(null)}>Cancelar</button>
                  <button className="ce-btn accent" type="submit" disabled={salvar.isPending}>
                    {salvar.isPending ? 'Salvando…' : 'Salvar'}
                  </button>
                </div>
              </form>
            ) : (
              <section
                className="box"
                role="dialog"
                aria-modal="true"
                aria-labelledby="dashboard-modal-auditoria-titulo"
              >
                <div className="card-head">
                  <h2 id="dashboard-modal-auditoria-titulo">Auditoria de consultas do dashboard</h2>
                  <button className="ce-btn ghost sm" type="button" onClick={() => setModal(null)}>Fechar</button>
                </div>
                <p className="muted">Consultas recentes registradas para o dashboard.</p>
                <div className="audit-table">
                  {auditoria.isLoading
                    ? <p className="p-3" role="status">Carregando auditoria…</p>
                    : auditoria.isError
                      ? <p className="p-3 red-text" role="alert">{mensagemErro(auditoria.error)}</p>
                      : <TabelaAuditoria registros={auditoria.data ?? []} />}
                </div>
                <div className="actions">
                  <button className="ce-btn sec" type="button" onClick={() => setModal(null)}>Fechar</button>
                </div>
              </section>
            )}
          </div>
        )}

        {toast && <div className="dashboard-toast" role="status">{toast}</div>}
    </div>
  );
}
