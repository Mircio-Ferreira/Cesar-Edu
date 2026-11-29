import { redirect } from 'react-router';
import { clienteConsultas, consultaAutenticacao } from '../../d5';

/** Destino de quem acabou de entrar: o servidor vai para a área dele, os demais para o início. */
export function destinoPadrao(autorizacoes: readonly string[]): string {
  return autorizacoes.includes('SERVIDOR') ? '/aluno/trilhas' : '/inicio';
}

/** A área do aluno é só para o servidor; os demais perfis voltam para o início. */
export async function exigirServidor() {
  const usuario = await clienteConsultas.ensureQueryData(consultaAutenticacao);
  if (!usuario?.autorizacoes?.includes('SERVIDOR')) {
    throw redirect('/inicio');
  }
  return null;
}
