import { useEffect, useMemo, useState, type FormEvent } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { chamarApi, mensagemErro } from '../../d5';
import '../aluno/aluno.css';
import { buscarSolicitacoesPendentes, FormatoRespostaApiInvalido } from './gestor-api';

const POR_PAGINA = 10;

type Decisao = { identificador: string; parecer?: string };

function paginasVisiveis(total: number, atual: number): (number | '…')[] {
  if (total <= 7) return Array.from({ length: total }, (_, indice) => indice + 1);
  const inicio = Math.max(2, atual - 1);
  const fim = Math.min(total - 1, atual + 1);
  const paginas: (number | '…')[] = [1];
  if (inicio > 2) paginas.push('…');
  for (let pagina = inicio; pagina <= fim; pagina += 1) paginas.push(pagina);
  if (fim < total - 1) paginas.push('…');
  paginas.push(total);
  return paginas;
}

function iniciais(nome: string): string {
  const partes = nome.trim().split(/\s+/).filter(Boolean);
  return partes.length > 1
    ? `${partes[0]![0]}${partes[partes.length - 1]![0]}`.toLocaleUpperCase('pt-BR')
    : (partes[0]?.slice(0, 1).toLocaleUpperCase('pt-BR') ?? '—');
}

function mensagemFalhaSolicitacoes(erro: unknown): string {
  return erro instanceof FormatoRespostaApiInvalido ? erro.message : mensagemErro(erro);
}

export function Homologacao() {
  const [busca, setBusca] = useState('');
  const [trilha, setTrilha] = useState('');
  const [pagina, setPagina] = useState(1);
  const [solicitacaoAtual, setSolicitacaoAtual] = useState<string | null>(null);
  const [acaoAtual, setAcaoAtual] = useState<'aprovar' | 'indeferir' | null>(null);
  const [parecer, setParecer] = useState('');
  const [toast, setToast] = useState('');
  const cliente = useQueryClient();
  const pedidos = useQuery({
    queryKey: ['solicitacoes-pendentes-gestor'],
    queryFn: buscarSolicitacoesPendentes,
  });
  const decidir = useMutation({
    mutationFn: ({ identificador, parecer: justificativa }: Decisao) =>
      chamarApi(
        `/backend/cesaredu/solicitacao-acesso-trilha/${encodeURIComponent(identificador)}/${justificativa === undefined ? 'aprovar' : 'rejeitar'}`,
        {
          method: 'POST',
          ...(justificativa === undefined ? {} : { corpo: { parecer: justificativa } }),
        },
      ),
    onSuccess: async (_resultado, variaveis) => {
      setSolicitacaoAtual(null);
      setAcaoAtual(null);
      setParecer('');
      setToast(
        variaveis.parecer === undefined ? 'Solicitação aprovada.' : 'Solicitação indeferida.',
      );
      await Promise.all([
        cliente.invalidateQueries({ queryKey: ['solicitacoes-pendentes-gestor'] }),
        cliente.invalidateQueries({ queryKey: ['dashboard-gestor'] }),
      ]);
    },
  });

  const itens = useMemo(() => {
    const termo = busca
      .trim()
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '')
      .toLocaleLowerCase('pt-BR');
    return (pedidos.data ?? [])
      .filter((pedido) => !trilha || pedido.trilhaId === trilha)
      .filter(
        (pedido) =>
          !termo ||
          [
            pedido.servidorNome,
            pedido.servidorId,
            pedido.identificador,
            pedido.trilhaNome,
            ...pedido.areasOrigem,
            pedido.justificativa,
          ]
            .join(' ')
            .normalize('NFD')
            .replace(/[\u0300-\u036f]/g, '')
            .toLocaleLowerCase('pt-BR')
            .includes(termo),
      );
  }, [busca, pedidos.data, trilha]);
  const trilhasDisponiveis = useMemo(
    () =>
      [...new Map((pedidos.data ?? []).map((pedido) => [pedido.trilhaId, pedido.trilhaNome])).entries()]
        .map(([identificador, nome]) => ({ identificador, nome }))
        .sort((a, b) => a.nome.localeCompare(b.nome, 'pt-BR')),
    [pedidos.data],
  );
  const totalPaginas = Math.max(1, Math.ceil(itens.length / POR_PAGINA));
  const paginaAtual = Math.min(pagina, totalPaginas);
  const itensDaPagina = itens.slice((paginaAtual - 1) * POR_PAGINA, paginaAtual * POR_PAGINA);
  const pedidoSelecionado = pedidos.data?.find((item) => item.identificador === solicitacaoAtual);

  useEffect(() => setPagina(1), [busca, trilha]);
  useEffect(() => {
    if (!toast) return;
    const temporizador = window.setTimeout(() => setToast(''), 3500);
    return () => window.clearTimeout(temporizador);
  }, [toast]);

  function confirmarIndeferimento(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault();
    const texto = parecer.trim();
    if (!solicitacaoAtual || acaoAtual !== 'indeferir' || texto.length < 10) return;
    decidir.mutate({ identificador: solicitacaoAtual, parecer: texto });
  }

  return (
    <div className="gestor-page">
      <header className="page-head">
        <div>
          <h1>Homologação de solicitações</h1>
          <p>Pedidos de servidores para ingressar nas trilhas sob sua responsabilidade.</p>
        </div>
        <div className="ce-row">
          <span className="ce-badge orange">{pedidos.data?.length ?? '—'} pendentes</span>
        </div>
      </header>

      <div className="ce-row wrap">
        <span className="chip on" aria-current="page">
          Pendentes ({pedidos.data?.length ?? '—'})
        </span>
      </div>

      {pedidos.isError && (
        <div className="notice red" role="alert">
          {mensagemFalhaSolicitacoes(pedidos.error)}
        </div>
      )}
      {decidir.isError && (
        <div className="notice red" role="alert">
          {mensagemErro(decidir.error)}
        </div>
      )}

      <div className="ce-card gestor-filtros">
        <div className="field grow">
          <label htmlFor="busca-homologacao">Buscar</label>
          <input
            id="busca-homologacao"
            placeholder="Servidor, identificador ou trilha"
            value={busca}
            onChange={(evento) => setBusca(evento.target.value)}
          />
        </div>
        <div className="field grow">
          <label htmlFor="filtro-trilha">Trilha solicitada</label>
          <select
            id="filtro-trilha"
            value={trilha}
            onChange={(evento) => setTrilha(evento.target.value)}
          >
            <option value="">Todas as trilhas</option>
            {trilhasDisponiveis.map((item) => (
              <option value={item.identificador} key={item.identificador}>
                {item.nome}
              </option>
            ))}
          </select>
        </div>
      </div>

      {pedidos.isLoading && <p role="status">Carregando solicitações…</p>}
      {!pedidos.isLoading && !pedidos.isError && (
        <>
          <div className="ce-col">
            {itensDaPagina.map((pedido) => (
              <article className="ce-card" key={pedido.identificador}>
                <div className="card-head">
                  <div className="who">
                    <span className="avatar">{iniciais(pedido.servidorNome)}</span>
                    <div>
                      <b className="strong">{pedido.servidorNome}</b>
                      <small>
                        Área atual:{' '}
                        {pedido.areasOrigem.length
                          ? pedido.areasOrigem.join(', ')
                          : 'sem área ativa'}
                      </small>
                    </div>
                  </div>
                  <span className="ce-badge orange">{pedido.trilhaNome}</span>
                </div>
                <div
                  className="notice blue"
                  style={{ gap: 6, padding: '16px 18px' }}
                >
                  <b
                    className="small"
                    style={{ textTransform: 'uppercase', letterSpacing: '0.05em', opacity: 0.65 }}
                  >
                    Solicitação de acesso
                  </b>
                  <p style={{ fontSize: 15, fontWeight: 600, lineHeight: '22px' }}>
                    Área solicitada: {pedido.trilhaNome}
                  </p>
                  <p style={{ fontSize: 12, lineHeight: '16px', opacity: 0.65 }}>
                    Identificador {pedido.identificador}
                  </p>
                  <div
                    style={{
                      display: 'flex',
                      flexDirection: 'column',
                      gap: 4,
                      marginTop: 6,
                      paddingTop: 12,
                      borderTop: '1px solid var(--creme2)',
                    }}
                  >
                    <span className="small" style={{ fontWeight: 600, opacity: 0.65 }}>
                      Justificativa
                    </span>
                    <p style={{ fontSize: 14, lineHeight: '22px' }}>{pedido.justificativa}</p>
                  </div>
                </div>
                <div className="ce-row end">
                  <button
                    className="ce-btn danger sm"
                    type="button"
                    onClick={() => {
                      setSolicitacaoAtual(pedido.identificador);
                      setAcaoAtual('indeferir');
                      setParecer('');
                      decidir.reset();
                    }}
                  >
                    Indeferir
                  </button>
                  <button
                    className="ce-btn accent sm"
                    type="button"
                    onClick={() => {
                      setSolicitacaoAtual(pedido.identificador);
                      setAcaoAtual('aprovar');
                      setParecer('');
                      decidir.reset();
                    }}
                  >
                    Aprovar
                  </button>
                </div>
              </article>
            ))}
            {itensDaPagina.length === 0 && (
              <div className="ce-card">
                <p className="muted">Nenhuma solicitação pendente para os filtros atuais.</p>
              </div>
            )}
          </div>

          <div className="ce-card flat">
            <div className="ce-row between gestor-lista-foot">
              <span className="small muted">
                {itens.length
                  ? `Mostrando ${(paginaAtual - 1) * POR_PAGINA + 1}–${Math.min(paginaAtual * POR_PAGINA, itens.length)} de ${itens.length} solicitações`
                  : 'Nenhuma solicitação'}
              </span>
              <div className="ce-row pager" aria-label="Paginação das solicitações">
                <button
                  type="button"
                  disabled={paginaAtual <= 1}
                  onClick={() => setPagina(paginaAtual - 1)}
                >
                  Anterior
                </button>
                {paginasVisiveis(totalPaginas, paginaAtual).map((item, indice) =>
                  item === '…' ? (
                    <span className="small muted" key={`reticencias-${indice}`}>
                      …
                    </span>
                  ) : (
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
                  ),
                )}
                <button
                  type="button"
                  disabled={paginaAtual >= totalPaginas}
                  onClick={() => setPagina(paginaAtual + 1)}
                >
                  Próxima
                </button>
              </div>
            </div>
          </div>
        </>
      )}

      {solicitacaoAtual && pedidoSelecionado && (
        <div
          className="ce-modal aberto"
          onMouseDown={(evento) => {
            if (evento.target === evento.currentTarget) {
              setSolicitacaoAtual(null);
              setAcaoAtual(null);
            }
          }}
        >
          {acaoAtual === 'aprovar' ? (
            <section
              className="box"
              role="dialog"
              aria-modal="true"
              aria-labelledby="aprovar-solicitacao"
            >
              <h2 id="aprovar-solicitacao">Aprovar solicitação?</h2>
              <p className="muted">
                A solicitação será aprovada e uma matrícula ativa será criada na trilha{' '}
                {pedidoSelecionado.trilhaNome}
                .
              </p>
              {decidir.isError && (
                <p className="red-text" role="alert">
                  {mensagemErro(decidir.error)}
                </p>
              )}
              <div className="actions">
                <button
                  className="ce-btn sec"
                  type="button"
                  onClick={() => {
                    setSolicitacaoAtual(null);
                    setAcaoAtual(null);
                  }}
                >
                  Cancelar
                </button>
                <button
                  className="ce-btn accent"
                  type="button"
                  disabled={decidir.isPending}
                  onClick={() => decidir.mutate({ identificador: solicitacaoAtual })}
                >
                  {decidir.isPending ? 'Aprovando…' : 'Confirmar aprovação'}
                </button>
                <button
                  className="ce-btn danger"
                  type="button"
                  onClick={() => {
                    setAcaoAtual('indeferir');
                    setParecer('');
                    decidir.reset();
                  }}
                >
                  Indeferir
                </button>
              </div>
            </section>
          ) : (
            <form
              className="box"
              role="dialog"
              aria-modal="true"
              aria-labelledby="indeferir-solicitacao"
              onSubmit={confirmarIndeferimento}
            >
              <h2 id="indeferir-solicitacao">Indeferir solicitação</h2>
              <p className="muted">
                {pedidoSelecionado.servidorNome} · {pedidoSelecionado.trilhaNome}
              </p>
              <div
                className={`field${parecer.trim().length > 0 && parecer.trim().length < 10 ? ' error' : ''}`}
              >
                <label htmlFor="parecer-indeferimento">Justificativa do indeferimento</label>
                <textarea
                  id="parecer-indeferimento"
                  maxLength={1000}
                  minLength={10}
                  placeholder="Explique o motivo da recusa (mínimo de 10 caracteres)"
                  value={parecer}
                  onChange={(evento) => setParecer(evento.target.value)}
                />
                <span className="help">
                  Escreva pelo menos 10 caracteres. Atual: {parecer.trim().length}.
                </span>
              </div>
              {decidir.isError && (
                <p className="red-text" role="alert">
                  {mensagemErro(decidir.error)}
                </p>
              )}
              <p className="small muted">A decisão é definitiva e não poderá ser reaberta.</p>
              <div className="actions">
                <button
                  className="ce-btn sec"
                  type="button"
                  onClick={() => {
                    setSolicitacaoAtual(null);
                    setAcaoAtual(null);
                  }}
                >
                  Cancelar
                </button>
                <button
                  className="ce-btn danger"
                  type="submit"
                  disabled={decidir.isPending || parecer.trim().length < 10}
                >
                  {decidir.isPending ? 'Indeferindo…' : 'Confirmar indeferimento'}
                </button>
              </div>
            </form>
          )}
        </div>
      )}

      {toast && (
        <div className="ce-toast on" role="status">
          {toast}
        </div>
      )}
    </div>
  );
}
