import { useQuery } from '@tanstack/react-query';
import { NavLink, Outlet, useNavigate } from 'react-router';
import { consultaAutenticacao, sair } from '../../../d5';
import { Logo } from '../../aluno/componentes/Logo';
import { iniciais } from '../modelo/formatos';
import '../../aluno/aluno.css';

/** Layout da área do professor (prof-*.html): barra lateral do protótipo e o conteúdo da tela à direita. */
export function LayoutProfessor() {
  const { data } = useQuery(consultaAutenticacao);
  const navegar = useNavigate();
  const nome = data?.nome ?? data?.usuario ?? '';

  async function aoSair() {
    await sair();
    navegar('/');
  }

  return (
    <div className="ce">
      <div className="app">
        <aside className="side">
          <Logo />
          <div className="sec">PROFESSOR</div>
          <nav aria-label="Menu do professor">
            <NavLink to="/professor/cursos" className={({ isActive }) => (isActive ? 'on' : '')}>
              <i />
              Meus cursos
            </NavLink>
          </nav>
          <div className="me">
            <span className="avatar navy">{iniciais(nome)}</span>
            <div>
              <b className="strong">{nome}</b>
              <small>{data?.trilha ? `Professor · Trilha ${data.trilha}` : 'Professor'}</small>
            </div>
          </div>
          <button type="button" className="exit" onClick={aoSair}>
            Sair
          </button>
        </aside>
        <main className="main">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
