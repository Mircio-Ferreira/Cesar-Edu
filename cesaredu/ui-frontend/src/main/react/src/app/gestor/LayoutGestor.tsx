import { useQuery } from '@tanstack/react-query';
import { NavLink, Outlet, useNavigate } from 'react-router';
import { sair } from '../../d5';
import { Logo } from '../aluno/componentes/Logo';
import '../aluno/aluno.css';
import { consultarDashboard } from './dashboard-api';
import { FILTROS_GESTOR_INICIAIS } from './gestor-api';

export function LayoutGestor() {
  const navegar = useNavigate();
  const dashboard = useQuery({
    queryKey: ['dashboard-gestor', FILTROS_GESTOR_INICIAIS],
    queryFn: () => consultarDashboard(FILTROS_GESTOR_INICIAIS),
  });

  async function sairDaConta() {
    await sair();
    navegar('/');
  }

  return (
    <div className="ce">
      <div className="app">
        <aside className="side">
          <Logo />
          <div className="sec">GESTOR</div>
          <nav aria-label="Navegação do gestor">
            <NavLink to="dashboard" end className={({ isActive }) => (isActive ? 'on' : '')}>
              <i aria-hidden="true" />
              Dashboard
            </NavLink>
            <NavLink to="homologacao" className={({ isActive }) => (isActive ? 'on' : '')}>
              <i aria-hidden="true" />
              Homologação
              <span
                className="cnt"
                aria-label={
                  dashboard.isError
                    ? 'Não foi possível carregar as solicitações pendentes'
                    : `${dashboard.data?.solicitacoesPendentes.length ?? '—'} solicitações pendentes`
                }
              >
                {dashboard.isError ? '!' : (dashboard.data?.solicitacoesPendentes.length ?? '—')}
              </span>
            </NavLink>
            <NavLink to="avisos" className={({ isActive }) => (isActive ? 'on' : '')}>
              <i aria-hidden="true" />
              Avisos
            </NavLink>
            <NavLink to="professores" className={({ isActive }) => (isActive ? 'on' : '')}>
              <i aria-hidden="true" />
              Cadastro de professor
            </NavLink>
            <NavLink to="alunos" className={({ isActive }) => (isActive ? 'on' : '')}>
              <i aria-hidden="true" />
              Cadastro de aluno
            </NavLink>
          </nav>
          <div className="me">
            <span className="avatar navy">GE</span>
            <div>
              <b className="strong">Gestor</b>
              <small>Área de gestão</small>
            </div>
          </div>
          <button className="exit" type="button" onClick={() => void sairDaConta()}>
            Sair
          </button>
        </aside>
        <div className="main">
          <Outlet />
        </div>
      </div>
    </div>
  );
}
