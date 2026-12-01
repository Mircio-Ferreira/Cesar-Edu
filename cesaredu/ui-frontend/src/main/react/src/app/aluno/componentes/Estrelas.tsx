import { NOTA_MAXIMA } from '../../aprendizagem/avaliacao-curso-api';

const NOTAS = Array.from({ length: NOTA_MAXIMA }, (_, i) => i + 1);

function rotuloDaNota(nota: number): string {
  return `${nota} de ${NOTA_MAXIMA} estrelas`;
}

/** Estrelas só de leitura (`.stars` do protótipo), cheias até a nota arredondada. */
export function EstrelasFixas({ nota, tamanho }: { nota: number; tamanho?: number }) {
  const cheias = Math.round(nota);
  return (
    <div className="stars" style={tamanho ? { fontSize: tamanho } : undefined} aria-hidden="true">
      {NOTAS.map((n) =>
        n <= cheias ? (
          '★'
        ) : (
          <span key={n} className="off">
            ★
          </span>
        ),
      )}
    </div>
  );
}

/** Estrelas grandes em que o aluno escolhe a nota (a tela "Avaliar curso"). */
export function EstrelasEditaveis({
  nota,
  aoMudar,
}: {
  nota: number;
  aoMudar: (nota: number) => void;
}) {
  return (
    <div className="stars" role="group" aria-label="Nota do curso">
      {NOTAS.map((n) => (
        <button
          key={n}
          type="button"
          className={n <= nota ? 'on' : ''}
          aria-label={rotuloDaNota(n)}
          aria-pressed={n === nota}
          onClick={() => aoMudar(n)}
        >
          ★
        </button>
      ))}
    </div>
  );
}

/** Seletor de nota do modal do protótipo (`.rate-pick`: radios de 5 a 1, preenchidos da direita para a esquerda). */
export function SeletorDeNota({
  nota,
  aoMudar,
}: {
  nota: number;
  aoMudar: (nota: number) => void;
}) {
  return (
    <div className="rate-pick" role="radiogroup" aria-label="Nota do curso">
      {[...NOTAS].reverse().map((n) => (
        <span key={n} style={{ display: 'contents' }}>
          <input
            type="radio"
            name="nota"
            id={`nota-${n}`}
            value={n}
            checked={n === nota}
            aria-label={rotuloDaNota(n)}
            onChange={() => aoMudar(n)}
          />
          <label htmlFor={`nota-${n}`} title={rotuloDaNota(n)} aria-hidden="true">
            ★
          </label>
        </span>
      ))}
    </div>
  );
}

/** Atalho de estrelas da aula (`.rate-stars`): ao clicar em uma, abre a avaliação já com aquela nota. */
export function EstrelasDeAtalho({
  nota,
  aoEscolher,
}: {
  nota: number;
  aoEscolher: (nota: number) => void;
}) {
  return (
    <div className="rate-stars" title="Avalie este curso">
      {[...NOTAS].reverse().map((n) => (
        <a
          key={n}
          href="#avaliar"
          role="button"
          className={n <= nota ? 'on' : ''}
          title={rotuloDaNota(n)}
          aria-label={`Avaliar com ${rotuloDaNota(n)}`}
          onClick={(evento) => {
            evento.preventDefault();
            aoEscolher(n);
          }}
        >
          ★
        </a>
      ))}
    </div>
  );
}

export { rotuloDaNota };
