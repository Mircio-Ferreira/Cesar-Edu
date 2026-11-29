import { Link, Outlet, useNavigate } from 'react-router';
import { NotificacoesProvider, sair, useAutenticacao } from '../d5';
import { Notificacoes } from '../d5/bootstrap/Notificacoes';
import { ReautenticacaoProvider } from '../d5/bootstrap/ReautenticacaoProvider';

export function App() {
  const { autenticado, autorizacoes, alteracaoCredencialPendente } = useAutenticacao();
  const podeGerenciarContas = autorizacoes.includes('GESTOR') && !alteracaoCredencialPendente;
  const navegar = useNavigate();

  async function aoSair() {
    await sair();
    navegar('/login');
  }

  return (
    <NotificacoesProvider>
      <ReautenticacaoProvider>
        <nav className="navbar navbar-expand-lg navbar-dark bg-dark shadow-sm">
          <div className="container">
            <Link className="navbar-brand d-flex align-items-center gap-2" to="/">
              <strong>Cesaredu</strong>
            </Link>
            {autenticado && (
              <div className="navbar-collapse show">
                {!alteracaoCredencialPendente && (
                  <ul className="navbar-nav">
                    <li className="nav-item">
                      <Link className="nav-link" to="/conteudo">
                        Cursos e conteúdos
                      </Link>
                    </li>
                    {podeGerenciarContas && (
                      <li className="nav-item">
                        <Link className="nav-link" to="/gestor/contas">
                          Contas da trilha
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
        <Notificacoes />
        <Outlet />
      </ReautenticacaoProvider>
    </NotificacoesProvider>
  );
}
