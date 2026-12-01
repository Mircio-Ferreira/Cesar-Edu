import { redirect } from 'react-router';
import { clienteConsultas, consultaAutenticacao } from '../../d5';

export async function exigirGestor() {
  const usuario = await clienteConsultas.ensureQueryData(consultaAutenticacao);
  if (!usuario?.autorizacoes?.includes('GESTOR') || usuario.alteracaoCredencialPendente) {
    throw redirect('/inicio');
  }
  return null;
}
