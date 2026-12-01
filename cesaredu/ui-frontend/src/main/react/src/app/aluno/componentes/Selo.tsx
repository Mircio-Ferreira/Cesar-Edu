import type { Tom } from '../modelo/aulas';

const CLASSE: Record<Tom, string> = { verde: 'green', laranja: 'orange', neutro: '' };

/** Selo de situação (`.badge` do protótipo). */
export function Selo({ rotulo, tom }: { rotulo: string; tom: Tom }) {
  return <span className={`ce-badge ${CLASSE[tom]}`.trim()}>{rotulo}</span>;
}
