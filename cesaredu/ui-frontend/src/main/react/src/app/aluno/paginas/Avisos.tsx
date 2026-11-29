import { Carregando, ErroDaConsulta } from '../componentes/Estados';
import { useMinhasNotificacoes } from '../hooks/useNotificacoes';
import { formatarInstante } from '../modelo/notificacoes';

/** Tela "Avisos" (aluno-avisos.html): as notificações do sistema para o usuário, da mais recente para a mais antiga. */
export function Avisos() {
  const avisos = useMinhasNotificacoes();

  return (
    <>
      <div className="page-head">
        <div>
          <h1>Avisos</h1>
          <p>Comunicados do sistema para você, como o andamento dos seus pedidos de acesso.</p>
        </div>
      </div>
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
