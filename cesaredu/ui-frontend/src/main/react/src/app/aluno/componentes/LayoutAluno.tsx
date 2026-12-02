import { useQuery } from '@tanstack/react-query';
import { NavLink, Outlet, useNavigate } from 'react-router';
import { consultaAutenticacao, sair } from '../../../d5';
import { iniciais } from '../../professor/modelo/formatos';
import { useMinhasTrilhas } from '../hooks/useMinhasTrilhas';
import { Logo } from './Logo';
import '../aluno.css';

const LINKS = [
  { para: '/aluno/trilhas', rotulo: 'Trilhas' },
  { para: '/aluno/avisos', rotulo: 'Avisos' },
  { para: '/aluno/solicitar', rotulo: 'Solicitar acesso' },
];

/** Layout da área do servidor: barra lateral do protótipo e o conteúdo da tela à direita. */
export function LayoutAluno() {
  const { data } = useQuery(consultaAutenticacao);
  const trilhas = useMinhasTrilhas();
  const navegar = useNavigate();
  // A conta tem nome cadastrado; só as contas fixas dos testes ficam sem, e então vale o login.
  const nome = data?.nome ?? data?.usuario ?? '';
  const nomesDasTrilhas = (trilhas.data ?? []).map((trilha) => trilha.nome).join(', ');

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
            <span className="avatar navy">{iniciais(nome)}</span>
            <div>
              <b className="strong">{nome}</b>
              <small>{nomesDasTrilhas ? `Servidor · Trilha ${nomesDasTrilhas}` : 'Servidor'}</small>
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
