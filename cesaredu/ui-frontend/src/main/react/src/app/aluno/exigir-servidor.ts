import { redirect } from 'react-router';
import { clienteConsultas, consultaAutenticacao } from '../../d5';

/** Destino de quem acabou de entrar: o servidor e o professor vão para a área deles, os demais para o início. */
export function destinoPadrao(autorizacoes: readonly string[]): string {
  if (autorizacoes.includes('GESTOR')) {
    return '/gestor/dashboard';
  }
  if (autorizacoes.includes('SERVIDOR')) {
    return '/aluno/trilhas';
  }
  return autorizacoes.includes('PROFESSOR') ? '/professor/cursos' : '/inicio';
}

/** A área do aluno é só para o servidor; os demais perfis voltam para o início. */
export async function exigirServidor() {
  const usuario = await clienteConsultas.ensureQueryData(consultaAutenticacao);
  if (!usuario?.autorizacoes?.includes('SERVIDOR')) {
    throw redirect('/inicio');
  }
  return null;
}
