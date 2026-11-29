import { Navigate, Outlet, useLocation } from 'react-router';
import { useAutenticacao } from './autenticacao';

/**
 * O loader `exigirAutenticacao` barra quem chega sem sessão; este componente cobre a sessão que
 * termina com a página aberta (por exemplo, quando o usuário desiste de reautenticar).
 */
export function RotaProtegida() {
  const { autenticado, alteracaoCredencialPendente } = useAutenticacao();
  const { pathname, search } = useLocation();

  if (!autenticado) {
    return <Navigate to={`/login?retorno=${encodeURIComponent(pathname + search)}`} replace />;
  }
  if (alteracaoCredencialPendente && pathname !== '/trocar-credencial') {
    return <Navigate to="/trocar-credencial" replace />;
  }
  if (!alteracaoCredencialPendente && pathname === '/trocar-credencial') {
    return <Navigate to="/inicio" replace />;
  }
  return <Outlet />;
}
