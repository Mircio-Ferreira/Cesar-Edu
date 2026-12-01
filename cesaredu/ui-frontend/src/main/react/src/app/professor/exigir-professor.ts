import { redirect } from 'react-router';
import { clienteConsultas, consultaAutenticacao } from '../../d5';

/** A área do professor é só para o papel PROFESSOR; os demais perfis voltam para o início. */
export async function exigirProfessor() {
  const usuario = await clienteConsultas.ensureQueryData(consultaAutenticacao);
  if (!usuario?.autorizacoes?.includes('PROFESSOR')) {
    throw redirect('/inicio');
  }
  return null;
}
