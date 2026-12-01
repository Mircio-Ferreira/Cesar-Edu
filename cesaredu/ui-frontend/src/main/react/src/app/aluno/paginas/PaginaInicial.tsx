import { Link, redirect } from 'react-router';
import { clienteConsultas, consultaAutenticacao } from '../../../d5';
import { Logo, Marca } from '../componentes/Logo';
import { destinoPadrao } from '../exigir-servidor';
import '../aluno.css';

/** Quem já tem sessão vai direto para a plataforma; a tela inicial é só para quem ainda não entrou. */
export async function redirecionarSeAutenticado() {
  const usuario = await clienteConsultas.ensureQueryData(consultaAutenticacao);
  if (usuario) {
    throw redirect(destinoPadrao(usuario.autorizacoes ?? []));
  }
  return null;
}

/** Tela inicial pública (docs/prototipo-telas/index.html). */
export function PaginaInicial() {
  return (
    <div className="ce">
      <div className="home-top">
        <Logo />
        <div className="ce-row">
          <Link className="ce-btn sec" to="/login">
            Entrar
          </Link>
        </div>
      </div>
      <section className="hero">
        <div>
          <span className="ce-badge orange">Prefeitura do Recife</span>
          <h1 style={{ marginTop: 16 }}>Formação contínua para quem serve a cidade.</h1>
          <p>
            O CESAR EDU reúne trilhas de aprendizagem por secretaria, com cursos, provas e
            acompanhamento de progresso para os servidores públicos municipais.
          </p>
          <div className="ce-row mt">
            <a className="ce-btn accent" href="#perfis">
              Acessar a plataforma
            </a>
          </div>
        </div>
        <div className="art">
          <Marca largura={320} />
        </div>
      </section>
      <section id="perfis" className="profiles">
        <div className="ce-card profile">
          <div className="ic">S</div>
          <h2>Sou servidor</h2>
          <p className="muted">
            Acesse sua trilha, assista às aulas, tire dúvidas e acompanhe sua sequência de estudos.
          </p>
          <p className="small muted">A conta é criada pelo gestor da sua secretaria.</p>
          <div className="actions">
            <Link className="ce-btn" to="/login">
              Entrar como servidor
            </Link>
          </div>
        </div>
        <div className="ce-card profile">
          <div className="ic">P</div>
          <h2>Sou professor</h2>
          <p className="muted">
            Gerencie seus cursos, módulos, aulas, materiais, provas e responda às dúvidas dos
            alunos.
          </p>
          <p className="small muted">
            A conta é criada pelo gestor da trilha à qual você será vinculado.
          </p>
          <div className="actions">
            <Link className="ce-btn" to="/login">
              Entrar como professor
            </Link>
          </div>
        </div>
        <div className="ce-card profile">
          <div className="ic">G</div>
          <h2>Sou gestor</h2>
          <p className="muted">
            Crie sua trilha, cadastre professores e servidores, homologue pedidos e acompanhe os
            indicadores.
          </p>
          <p className="small muted">Gestores entram com a conta que já possuem.</p>
          <div className="actions">
            <Link className="ce-btn" to="/login">
              Entrar
            </Link>
          </div>
        </div>
      </section>
      <div className="foot">
        CESAR EDU · Plataforma de formação contínua da Prefeitura do Recife
      </div>
    </div>
  );
}
