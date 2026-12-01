import { Carregando, ErroDaConsulta } from '../componentes/Estados';
import { FeedDeAvisos } from '../componentes/FeedDeAvisos';
import { useFeedsDasTrilhas, useMinhasTrilhas } from '../hooks/useMinhasTrilhas';
import { useMinhasNotificacoes } from '../hooks/useNotificacoes';
import { formatarInstante } from '../modelo/notificacoes';

/**
 * Tela "Avisos" (aluno-avisos.html): o feed do gestor de cada trilha do servidor (MIRCIO-F3) e, abaixo, as
 * notificações do sistema para o usuário, da mais recente para a mais antiga (AMANDA-F1).
 */
export function Avisos() {
  const avisos = useMinhasNotificacoes();
  const trilhas = useMinhasTrilhas();
  const feeds = useFeedsDasTrilhas((trilhas.data ?? []).map((trilha) => trilha.trilha));

  return (
    <>
      <div className="page-head">
        <div>
          <h1>Avisos</h1>
          <p>Comunicados do gestor da sua trilha e do sistema para você.</p>
        </div>
      </div>

      {trilhas.isPending && <Carregando texto="Carregando as suas trilhas..." />}
      {trilhas.isError && <ErroDaConsulta erro={trilhas.error} />}
      {trilhas.isSuccess && trilhas.data.length === 0 && (
        <p className="muted">Você ainda não está matriculado em nenhuma trilha, então não há feed de avisos.</p>
      )}
      {(trilhas.data ?? []).map((trilha, indice) => {
        const feed = feeds[indice];
        return (
          <section className="ce-col" key={trilha.trilha} aria-label={`Feed da trilha ${trilha.nome}`}>
            <div className="ce-row between">
              <div>
                <h2>
                  Feed da trilha {trilha.nome}
                  {feed?.isSuccess &&
                    ` (${feed.data.length} ${feed.data.length === 1 ? 'aviso' : 'avisos'})`}
                </h2>
                <span className="small muted">Comunicados do gestor da sua trilha · {trilha.gestorNome}</span>
              </div>
              <span className="small muted">Mais recentes primeiro</span>
            </div>
            {feed?.isPending && <Carregando texto="Carregando o feed..." />}
            {feed?.isError && <ErroDaConsulta erro={feed.error} />}
            {feed?.isSuccess && <FeedDeAvisos avisos={feed.data} />}
          </section>
        );
      })}
      {avisos.isPending && <Carregando texto="Carregando os avisos..." />}
      {avisos.isError && <ErroDaConsulta erro={avisos.error} />}
      {avisos.isSuccess && (
        <>
          <div className="ce-row between">
            <h2>
              Meus avisos ({avisos.data.length} {avisos.data.length === 1 ? 'aviso' : 'avisos'})
            </h2>
            <span className="small muted">Mais recentes primeiro</span>
          </div>
          {avisos.data.length === 0 && <p className="muted">Você não tem avisos.</p>}
          <div className="ce-col">
            {avisos.data.map((aviso) => {
              const momento = formatarInstante(aviso.instante);
              return (
                <div className="ce-card post" key={aviso.identificador}>
                  <div className="meta">
                    <div className="who">
                      <span className="avatar lg navy" aria-hidden="true">
                        CE
                      </span>
                      <div>
                        <div className="ce-row" style={{ gap: 8 }}>
                          <b className="strong">CESAR EDU</b>
                          <span className="ce-badge orange">Sistema</span>
                        </div>
                        {momento && (
                          <span className="small muted">
                            Recebido em {momento.data} às {momento.hora}
                          </span>
                        )}
                      </div>
                    </div>
                  </div>
                  <p style={{ fontSize: 15, lineHeight: '24px' }}>{aviso.mensagem}</p>
                </div>
              );
            })}
          </div>
        </>
      )}
    </>
  );
}
