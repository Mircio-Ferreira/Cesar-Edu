import { Link, Outlet, useMatches, useNavigate } from 'react-router';
import { NotificacoesProvider, sair, useAutenticacao } from '../d5';
import { Notificacoes } from '../d5/bootstrap/Notificacoes';
import { ReautenticacaoProvider } from '../d5/bootstrap/ReautenticacaoProvider';

/** Rotas com layout próprio (início, login, área do aluno e dashboard do gestor) marcam `semBarra`. */
export interface HandleDaRota {
  semBarra?: boolean;
}

export function App() {
  const { autenticado, autorizacoes, alteracaoCredencialPendente } = useAutenticacao();
  const podeVerConteudos = !autorizacoes.includes('GESTOR');
  const navegar = useNavigate();
  const semBarra = useMatches().some((rota) => (rota.handle as HandleDaRota | undefined)?.semBarra);

  async function aoSair() {
    await sair();
    navegar('/');
  }

  return (
    <NotificacoesProvider>
      <ReautenticacaoProvider>
        {!semBarra && (
          <nav className="navbar navbar-expand-lg navbar-dark bg-dark shadow-sm">
            <div className="container">
              <Link className="navbar-brand d-flex align-items-center gap-2" to="/">
                <strong>Cesaredu</strong>
              </Link>
              {autenticado && (
                <div className="navbar-collapse show">
                  {!alteracaoCredencialPendente && (
                    <ul className="navbar-nav">
                      {podeVerConteudos && (
                        <li className="nav-item">
                          <Link className="nav-link" to="/conteudo">
                            Cursos e conteúdos
                          </Link>
                        </li>
                      )}
                    </ul>
                  )}
                  <ul className="navbar-nav ms-auto">
                    <li className="nav-item">
                      <button className="btn btn-link nav-link" type="button" onClick={aoSair}>
                        Sair
                      </button>
                    </li>
                  </ul>
                </div>
              )}
            </div>
          </nav>
        )}
        <Notificacoes />
        <Outlet />
      </ReautenticacaoProvider>
    </NotificacoesProvider>
  );
}
