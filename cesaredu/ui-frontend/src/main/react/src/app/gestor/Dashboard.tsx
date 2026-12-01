import { useState, type FormEvent } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Alert, Button, Card, Form, Table } from 'react-bootstrap';
import { Link, Navigate } from 'react-router';
import { mensagemErro, useAutenticacao } from '../../d5';
import {
  consultarDashboard,
  listarAuditoria,
  salvarVisualizacao,
  type DashboardAuditoria,
  type FiltrosDashboard,
} from './dashboard-api';

const FILTROS_INICIAIS: FiltrosDashboard = { trilha: '', curso: '', periodo: '30', status: '' };
const MOEDA = new Intl.NumberFormat('pt-BR', { maximumFractionDigits: 1 });
const PERCENTUAL = new Intl.NumberFormat('pt-BR', { maximumFractionDigits: 1 });

export function Dashboard() {
  const { autorizacoes, alteracaoCredencialPendente } = useAutenticacao();
  const [filtros, setFiltros] = useState<FiltrosDashboard>(FILTROS_INICIAIS);
  const [rascunho, setRascunho] = useState<FiltrosDashboard>(FILTROS_INICIAIS);
  const [nomeVisualizacao, setNomeVisualizacao] = useState('');
  const [metaHoras, setMetaHoras] = useState<number | null>(null);
  const [busca, setBusca] = useState('');
  const [mostrarAuditoria, setMostrarAuditoria] = useState(false);
  const consulta = useQuery({
    queryKey: ['dashboard-gestor', filtros],
    queryFn: () => consultarDashboard(filtros),
  });
  const auditoria = useQuery({
    queryKey: ['dashboard-auditoria'],
    queryFn: listarAuditoria,
    enabled: mostrarAuditoria,
  });
  const cliente = useQueryClient();
  const salvar = useMutation({
    mutationFn: (dados: { nome: string; filtros: FiltrosDashboard; metaHoras: number }) =>
      salvarVisualizacao(dados.nome, dados.filtros, dados.metaHoras),
    onSuccess: async () => {
      setNomeVisualizacao('');
      await cliente.invalidateQueries({ queryKey: ['dashboard-gestor'] });
    },
  });

  if (!autorizacoes.includes('GESTOR') || alteracaoCredencialPendente) {
    return <Navigate to="/inicio" replace />;
  }

  function aplicarFiltros(evento: FormEvent) {
    evento.preventDefault();
    setFiltros(rascunho);
  }

  function selecionarVisualizacao(nome: string) {
    const visualizacao = consulta.data?.visualizacoes.find((item) => item.nome === nome);
    if (!visualizacao) return;
    setRascunho(visualizacao.filtros);
    setFiltros(visualizacao.filtros);
    setMetaHoras(visualizacao.metaHorasMensais);
  }

  function enviarVisualizacao(evento: FormEvent) {
    evento.preventDefault();
    salvar.mutate({
      nome: nomeVisualizacao,
      filtros,
      metaHoras: metaHoras ?? consulta.data?.metaHorasMensais ?? 0,
    });
  }

  if (consulta.isLoading) {
    return <main className="container py-5"><p role="status">Carregando indicadores…</p></main>;
  }

  if (consulta.isError) {
    return (
      <main className="container py-5">
        <Alert variant="danger" role="alert">
          Não foi possível carregar o dashboard. {mensagemErro(consulta.error)}
        </Alert>
        <Button onClick={() => void consulta.refetch()}>Tentar novamente</Button>
      </main>
    );
  }

  const dados = consulta.data;
  if (!dados) return null;
  const metaAtual = metaHoras ?? dados.metaHorasMensais;
  const servidores = dados.servidores.filter((servidor) =>
    `${servidor.nome} ${servidor.secretaria}`.toLocaleLowerCase('pt-BR').includes(busca.toLocaleLowerCase('pt-BR')),
  );
  const cursosFiltrados = dados.cursos.filter(
    (curso) => !rascunho.trilha || curso.trilhaIdentificador === rascunho.trilha,
  );

  return (
    <main className="container py-4">
      <header className="d-flex flex-wrap justify-content-between align-items-start gap-3 mb-4">
        <div>
          <p className="text-uppercase small fw-semibold text-primary mb-2">Área do gestor</p>
          <h1>Dashboard analítico</h1>
          <p className="text-muted mb-0">Indicadores das trilhas e dos servidores sob sua responsabilidade.</p>
        </div>
        <div className="d-flex gap-2">
          <Button variant="outline-secondary" onClick={() => setMostrarAuditoria((mostrar) => !mostrar)}>
            {mostrarAuditoria ? 'Ocultar auditoria' : 'Auditoria'}
          </Button>
          <Button variant="outline-primary" onClick={() => window.print()}>Imprimir relatório</Button>
        </div>
      </header>

      <Card className="mb-4">
        <Card.Body>
          <Form onSubmit={aplicarFiltros}>
            <div className="row g-3 align-items-end">
              <Form.Group className="col-md" controlId="dashboard-trilha">
                <Form.Label>Trilha / secretaria</Form.Label>
                <Form.Select
                  value={rascunho.trilha}
                  onChange={(evento) => setRascunho({ ...rascunho, trilha: evento.target.value, curso: '' })}
                >
                  <option value="">Todas as minhas trilhas</option>
                  {dados.trilhas.map((trilha) => (
                    <option key={trilha.identificador} value={trilha.identificador}>{trilha.nome}</option>
                  ))}
                </Form.Select>
              </Form.Group>
              <Form.Group className="col-md" controlId="dashboard-periodo">
                <Form.Label>Período</Form.Label>
                <Form.Select
                  value={rascunho.periodo}
                  onChange={(evento) =>
                    setRascunho({ ...rascunho, periodo: evento.target.value as FiltrosDashboard['periodo'] })
                  }
                >
                  <option value="30">Últimos 30 dias</option>
                  <option value="90">Últimos 90 dias</option>
                  <option value="ano">Ano atual</option>
                  <option value="todos">Todo o histórico</option>
                </Form.Select>
              </Form.Group>
              <Form.Group className="col-md" controlId="dashboard-curso">
                <Form.Label>Curso</Form.Label>
                <Form.Select
                  value={rascunho.curso}
                  onChange={(evento) => setRascunho({ ...rascunho, curso: evento.target.value })}
                >
                  <option value="">Todos os cursos</option>
                  {cursosFiltrados.map((curso) => (
                    <option key={curso.identificador} value={curso.identificador}>{curso.titulo}</option>
                  ))}
                </Form.Select>
              </Form.Group>
              <Form.Group className="col-md" controlId="dashboard-status">
                <Form.Label>Status</Form.Label>
                <Form.Select
                  value={rascunho.status}
                  onChange={(evento) =>
                    setRascunho({ ...rascunho, status: evento.target.value as FiltrosDashboard['status'] })
                  }
                >
                  <option value="">Todos os status</option>
                  <option value="nao_iniciado">Não iniciado</option>
                  <option value="andamento">Em andamento</option>
                  <option value="concluido">Concluído</option>
                </Form.Select>
              </Form.Group>
              <div className="col-auto">
                <Button type="submit">Aplicar filtros</Button>
              </div>
            </div>
          </Form>
        </Card.Body>
      </Card>

      <section className="mb-4" aria-label="Visualizações salvas">
        <div className="row g-2 align-items-end">
          <Form.Group className="col-md-4" controlId="dashboard-visualizacao">
            <Form.Label>Visualizações salvas</Form.Label>
            <Form.Select defaultValue="" onChange={(evento) => selecionarVisualizacao(evento.target.value)}>
              <option value="">Selecionar visualização</option>
              {dados.visualizacoes.map((visualizacao) => (
                <option key={visualizacao.nome} value={visualizacao.nome}>{visualizacao.nome}</option>
              ))}
            </Form.Select>
          </Form.Group>
          <Form onSubmit={enviarVisualizacao} className="col">
            <div className="row g-2 align-items-end">
              <Form.Group className="col-md-5" controlId="dashboard-nome-visualizacao">
                <Form.Label>Salvar visualização atual</Form.Label>
                <Form.Control
                  required
                  maxLength={60}
                  value={nomeVisualizacao}
                  onChange={(evento) => setNomeVisualizacao(evento.target.value)}
                  placeholder="Nome"
                />
              </Form.Group>
              <Form.Group className="col-md-4" controlId="dashboard-meta-horas">
                <Form.Label>Meta mensal de horas</Form.Label>
                <Form.Control
                  type="number"
                  min={0}
                  value={metaHoras ?? dados.metaHorasMensais}
                  onChange={(evento) => setMetaHoras(Number(evento.target.value))}
                />
              </Form.Group>
              <div className="col-auto">
                <Button type="submit" variant="outline-primary" disabled={salvar.isPending}>
                  {salvar.isPending ? 'Salvando…' : 'Salvar'}
                </Button>
              </div>
            </div>
          </Form>
        </div>
        {salvar.isError && <Alert className="mt-2 mb-0" variant="danger">{mensagemErro(salvar.error)}</Alert>}
        {salvar.isSuccess && <p className="text-success mt-2 mb-0" role="status">Visualização salva.</p>}
      </section>

      <section className="row g-3 mb-4" aria-label="Indicadores principais">
        <Indicador titulo="Servidores ativos" valor={dados.indicadores.servidoresAtivos} />
        <Indicador titulo="Conclusão das matrículas" valor={`${PERCENTUAL.format(dados.indicadores.taxaConclusao)}%`} />
        <Indicador titulo="Aprovação na 1ª tentativa" valor={`${PERCENTUAL.format(dados.indicadores.aprovacaoPrimeiraTentativa)}%`} />
        <Indicador titulo="Evasão / inatividade" valor={`${PERCENTUAL.format(dados.indicadores.evasao)}%`} />
      </section>

      <Card className="mb-4">
        <Card.Body>
          <div className="d-flex justify-content-between align-items-baseline">
            <h2 className="h5">Horas concluídas neste mês</h2>
            <strong>{MOEDA.format(dados.horasConcluidasMes)} / {MOEDA.format(metaAtual)} h</strong>
          </div>
          <div className="progress" role="progressbar" aria-label="Progresso da meta mensal"
            aria-valuenow={metaAtual === 0 ? 0 : Math.min(100, 100 * dados.horasConcluidasMes / metaAtual)}
            aria-valuemin={0} aria-valuemax={100}>
            <div
              className="progress-bar"
              style={{ width: `${metaAtual === 0 ? 0 : Math.min(100, 100 * dados.horasConcluidasMes / metaAtual)}%` }}
            />
          </div>
          {metaAtual === 0 && <p className="text-muted small mt-2 mb-0">Salve uma visualização para definir a meta mensal.</p>}
        </Card.Body>
      </Card>

      <div className="row g-4 mb-4">
        <div className="col-lg-6">
          <Card className="h-100">
            <Card.Body>
              <h2 className="h5">Progresso mensal</h2>
              <Table responsive size="sm">
                <thead><tr><th>Mês</th><th>Aulas concluídas</th><th>Horas</th></tr></thead>
                <tbody>
                  {dados.evolucao.map((mes) => (
                    <tr key={mes.mes}><td>{mes.mes}</td><td>{mes.aulasConcluidas}</td><td>{mes.horasConcluidas}</td></tr>
                  ))}
                </tbody>
              </Table>
            </Card.Body>
          </Card>
        </div>
        <div className="col-lg-6">
          <Card className="h-100">
            <Card.Body>
              <h2 className="h5">Comparativo entre trilhas</h2>
              <Table responsive size="sm">
                <thead><tr><th>Trilha</th><th>Matrículas</th><th>Média final</th><th>Satisfação</th></tr></thead>
                <tbody>
                  {dados.comparativoTrilhas.map((trilha) => (
                    <tr key={trilha.trilha}>
                      <td>{trilha.trilha}</td><td>{trilha.matriculas}</td><td>{MOEDA.format(trilha.mediaFinal)}</td>
                      <td>{MOEDA.format(trilha.satisfacao)} / 5</td>
                    </tr>
                  ))}
                </tbody>
              </Table>
            </Card.Body>
          </Card>
        </div>
      </div>

      <Card className="mb-4">
        <Card.Body>
          <h2 className="h5">Média e reprovação por curso</h2>
          <Table responsive>
            <thead><tr><th>Curso</th><th>Matrículas</th><th>Média final</th><th>Reprovação</th><th>Aprovação na 1ª tentativa</th></tr></thead>
            <tbody>
              {dados.resumoCursos.map((curso) => (
                <tr key={curso.identificador}>
                  <td>{curso.titulo}</td><td>{curso.matriculas}</td><td>{MOEDA.format(curso.mediaFinal)}</td>
                  <td>{PERCENTUAL.format(curso.indiceReprovacao)}%</td>
                  <td>{PERCENTUAL.format(curso.aprovacaoPrimeiraTentativa)}%</td>
                </tr>
              ))}
              {dados.resumoCursos.length === 0 && <tr><td colSpan={5}>Nenhum curso encontrado para estes filtros.</td></tr>}
            </tbody>
          </Table>
        </Card.Body>
      </Card>

      <Card className="mb-4">
        <Card.Body>
          <div className="d-flex flex-wrap justify-content-between align-items-center gap-2">
            <h2 className="h5 mb-0">Acompanhamento dos servidores</h2>
            <Form.Control
              className="w-auto"
              aria-label="Buscar servidor"
              placeholder="Buscar servidor"
              value={busca}
              onChange={(evento) => setBusca(evento.target.value)}
            />
          </div>
          <Table responsive className="mt-3">
            <thead><tr><th>Servidor</th><th>Secretaria</th><th>Status</th><th>Avanço</th><th>Nota final</th><th>Último acesso</th><th>Alerta</th></tr></thead>
            <tbody>
              {servidores.map((servidor) => (
                <tr key={servidor.identificador}>
                  <td>{servidor.nome}</td><td>{servidor.secretaria}</td><td>{servidor.status}</td>
                  <td>{PERCENTUAL.format(servidor.avancoTrilha)}%</td><td>{MOEDA.format(servidor.notaFinal)}</td>
                  <td>{servidor.ultimoAcesso ?? 'Sem atividade'}</td>
                  <td>{servidor.estagnado ? <span className="badge text-bg-warning">Mais de 15 dias</span> : '—'}</td>
                </tr>
              ))}
              {servidores.length === 0 && <tr><td colSpan={7}>Nenhum servidor encontrado.</td></tr>}
            </tbody>
          </Table>
        </Card.Body>
      </Card>

      <Card className="mb-4" id="homologacao">
        <Card.Body>
          <div className="d-flex justify-content-between align-items-center gap-2">
            <h2 className="h5 mb-0">Fila de homologação</h2>
            <Link className="btn btn-outline-primary btn-sm" to="/gestor/homologacao">Abrir módulo de homologação</Link>
          </div>
          <p className="text-muted small mt-2">Solicitações pendentes das trilhas sob sua responsabilidade.</p>
          {dados.solicitacoesPendentes.length === 0 ? (
            <p className="mb-0">Não há solicitações pendentes.</p>
          ) : (
            <ul className="mb-0">
              {dados.solicitacoesPendentes.map((pedido) => (
                <li key={pedido.identificador}><strong>{pedido.servidor}</strong> · {pedido.trilha} — {pedido.justificativa}</li>
              ))}
            </ul>
          )}
        </Card.Body>
      </Card>

      {mostrarAuditoria && (
        <Card>
          <Card.Body>
            <h2 className="h5">Auditoria das consultas</h2>
            {auditoria.isLoading ? <p role="status">Carregando auditoria…</p> : auditoria.isError ? (
              <Alert variant="danger">{mensagemErro(auditoria.error)}</Alert>
            ) : <TabelaAuditoria registros={auditoria.data ?? []} />}
          </Card.Body>
        </Card>
      )}
    </main>
  );
}

function Indicador({ titulo, valor }: { titulo: string; valor: string | number }) {
  return (
    <div className="col-6 col-xl-3">
      <Card className="h-100"><Card.Body>
        <p className="small text-muted mb-2">{titulo}</p>
        <strong className="fs-3">{valor}</strong>
      </Card.Body></Card>
    </div>
  );
}

function TabelaAuditoria({ registros }: { registros: DashboardAuditoria[] }) {
  return (
    <Table responsive size="sm">
      <thead><tr><th>Quando</th><th>Parâmetros</th><th>Tempo</th></tr></thead>
      <tbody>
        {registros.map((registro, indice) => (
          <tr key={`${registro.instante}-${indice}`}>
            <td>{new Date(registro.instante).toLocaleString('pt-BR')}</td>
            <td><code>{registro.parametros}</code></td>
            <td>{registro.tempoRespostaMilissegundos} ms</td>
          </tr>
        ))}
        {registros.length === 0 && <tr><td colSpan={3}>Nenhuma consulta registrada.</td></tr>}
      </tbody>
    </Table>
  );
}
