import { Link } from 'react-router';

/** Modal "Aula concluída" do protótipo, com a volta ao curso e, se houver, a próxima aula. */
export function ModalAulaConcluida({
  aberto,
  curso,
  proxima,
  aoFechar,
}: {
  aberto: boolean;
  curso: string;
  proxima: string | undefined;
  aoFechar: () => void;
}) {
  if (!aberto) {
    return null;
  }
  return (
    <div
      className="ce-modal aberto"
      onClick={(evento) => evento.target === evento.currentTarget && aoFechar()}
      onKeyDown={(evento) => evento.key === 'Escape' && aoFechar()}
    >
      <div className="box" role="dialog" aria-modal="true" aria-labelledby="titulo-aula-concluida">
        <h2 id="titulo-aula-concluida">Aula concluída</h2>
        <p className="muted">
          Seu progresso foi atualizado e sua sequência de estudos de hoje foi registrada.
        </p>
        <div className="actions">
          <Link className="ce-btn sec" to={`/aluno/cursos/${curso}`}>
            Voltar ao curso
          </Link>
          {proxima ? (
            <Link
              className="ce-btn accent"
              to={`/aluno/cursos/${curso}/aulas/${proxima}`}
              onClick={aoFechar}
            >
              Próxima aula
            </Link>
          ) : (
            <button type="button" className="ce-btn accent" onClick={aoFechar}>
              Fechar
            </button>
          )}
        </div>
      </div>
    </div>
  );
}
