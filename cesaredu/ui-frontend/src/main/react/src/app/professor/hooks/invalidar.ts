import { clienteConsultas } from '../../../d5';

/** Refaz as consultas das telas do professor depois de uma ação que alterou cursos, módulos, aulas, prova ou comentários. */
export function invalidarProfessor() {
  return clienteConsultas.invalidateQueries({ queryKey: ['professor'] });
}
