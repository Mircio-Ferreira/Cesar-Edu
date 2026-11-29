import { useResumoDoCurso } from '../hooks/useResumoDoCurso';
import { formatarNota } from '../modelo/avaliacao';

/** Estrela e nota média do curso (AMANDA-F3 RN3). Sem avaliações, não mostra nada. */
export function NotaDoCurso({ curso }: { curso: string }) {
  const resumo = useResumoDoCurso(curso);
  if (!resumo.data || resumo.data.total === 0) {
    return null;
  }
  const nota = formatarNota(resumo.data.media);
  return (
    <span className="course-rate" title={`Nota ${nota} de 5`} aria-label={`Nota ${nota} de 5`}>
      <span style={{ color: 'var(--laranja)', fontSize: 16, lineHeight: 1 }}>★</span>
      <b>{nota}</b>
    </span>
  );
}
