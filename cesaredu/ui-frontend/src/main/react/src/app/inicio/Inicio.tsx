import { Link } from 'react-router';
import { useAutenticacao } from '../../d5';

export function Inicio() {
  const { usuario } = useAutenticacao();

  return (
    <div className="container py-5">
      <p className="text-uppercase small fw-semibold text-primary mb-2">Portal de aprendizagem</p>
      <h1 className="display-6 fw-bold">Bem-vindo ao Cesaredu</h1>
      <p className="text-muted">
        Você está autenticado como <strong>{usuario}</strong>.
      </p>
      <div className="card border-0 shadow-sm mt-4">
        <div className="card-body p-4 d-flex flex-column flex-md-row align-items-md-center justify-content-between gap-3">
          <div>
            <h2 className="h5 mb-1">Gestão de cursos e conteúdos</h2>
            <p className="text-muted mb-0">
              Organize cursos, módulos, aulas e materiais em um único fluxo.
            </p>
          </div>
          <Link className="btn btn-primary" to="/conteudo">
            Acessar gestão
          </Link>
        </div>
      </div>
    </div>
  );
}
