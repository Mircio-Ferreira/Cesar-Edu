import { NavLink, Outlet, useNavigate } from 'react-router';
import { sair, useAutenticacao } from '../../../d5';
import { Logo } from './Logo';
import '../aluno.css';

const LINKS = [
  { para: '/aluno/trilhas', rotulo: 'Trilhas' },
  { para: '/aluno/avisos', rotulo: 'Avisos' },
  { para: '/aluno/solicitar', rotulo: 'Solicitar acesso' },
];

/** Duas primeiras letras do usuário, para o avatar. */
function iniciais(usuario: string | null): string {
  return (usuario ?? '?').slice(0, 2).toUpperCase();
}

/** Layout da área do servidor: barra lateral do protótipo e o conteúdo da tela à direita. */
export function LayoutAluno() {
  const { usuario } = useAutenticacao();
  const navegar = useNavigate();

  async function aoSair() {
    await sair();
    navegar('/');
  }

  return (
    <div className="ce">
      <div className="app">
        <aside className="side">
          <Logo />
          <div className="sec">SERVIDOR</div>
          <nav aria-label="Menu do servidor">
            {LINKS.map((link) => (
              <NavLink
                key={link.para}
                to={link.para}
                className={({ isActive }) => (isActive ? 'on' : '')}
              >
                <i />
                {link.rotulo}
              </NavLink>
            ))}
          </nav>
          <div className="me">
            <span className="avatar navy">{iniciais(usuario)}</span>
            <div>
              <b className="strong">{usuario}</b>
              <small>Servidor</small>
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
