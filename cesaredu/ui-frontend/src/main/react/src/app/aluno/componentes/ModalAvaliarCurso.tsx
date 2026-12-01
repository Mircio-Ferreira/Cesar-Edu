import { useState } from 'react';
import { avaliacaoValida, COMENTARIO_MAXIMO } from '../../aprendizagem/avaliacao-curso-api';
import { useAvaliarCurso } from '../hooks/useAvaliarCurso';
import { ErroDaConsulta } from './Estados';
import { SeletorDeNota } from './Estrelas';

/**
 * Modal "Avaliar curso" da aula (protótipo): nota por estrelas e comentário opcional. Ao enviar, mostra o aviso
 * "Avaliação enviada". O componente é montado só enquanto o modal está aberto, então o estado começa sempre com a
 * nota e o comentário recebidos.
 */
export function ModalAvaliarCurso({
  curso,
  titulo,
  notaInicial,
  comentarioInicial,
  aoFechar,
}: {
  curso: string;
  titulo: string;
  notaInicial: number;
  comentarioInicial: string;
  aoFechar: () => void;
}) {
  const avaliar = useAvaliarCurso(curso);
  const [nota, setNota] = useState(notaInicial);
  const [comentario, setComentario] = useState(comentarioInicial);
  const [enviada, setEnviada] = useState(false);
  const valida = nota > 0 && avaliacaoValida(nota, comentario);

  if (enviada) {
    return (
      <div className="ce-modal aberto" onKeyDown={(e) => e.key === 'Escape' && aoFechar()}>
        <div
          className="box"
          role="dialog"
          aria-modal="true"
          aria-labelledby="titulo-avaliacao-enviada"
        >
          <h2 id="titulo-avaliacao-enviada">Avaliação enviada</h2>
          <p className="muted">Obrigado! Você pode ajustar sua nota e comentário quando quiser.</p>
          <div className="actions">
            <button type="button" className="ce-btn" onClick={aoFechar}>
              Fechar
            </button>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div
      className="ce-modal aberto"
      onClick={(evento) => evento.target === evento.currentTarget && aoFechar()}
      onKeyDown={(evento) => evento.key === 'Escape' && aoFechar()}
    >
      <form
        className="box"
        role="dialog"
        aria-modal="true"
        aria-labelledby="titulo-avaliar-curso"
        onSubmit={(evento) => {
          evento.preventDefault();
          avaliar.mutate({ nota, comentario }, { onSuccess: () => setEnviada(true) });
        }}
      >
        <h2 id="titulo-avaliar-curso">Avaliar curso</h2>
        <p className="muted">{titulo} · você pode avaliar sem concluir o curso.</p>
        <div>
          <SeletorDeNota nota={nota} aoMudar={setNota} />
          <span className="small muted">Clique em uma estrela para ajustar sua nota.</span>
        </div>
        <div className="field">
          <label htmlFor="comentario-modal">Comentário</label>
          <textarea
            id="comentario-modal"
            placeholder="Conte o que achou do curso (opcional)"
            style={{ minHeight: 100 }}
            value={comentario}
            onChange={(evento) => setComentario(evento.target.value)}
          />
          <span className="counter">
            {comentario.trim().length} / {COMENTARIO_MAXIMO}
          </span>
        </div>
        {avaliar.isError && <ErroDaConsulta erro={avaliar.error} />}
        <div className="actions">
          <button type="button" className="ce-btn ghost" onClick={aoFechar}>
            Cancelar
          </button>
          <button type="submit" className="ce-btn accent" disabled={!valida || avaliar.isPending}>
            Enviar avaliação
          </button>
        </div>
      </form>
    </div>
  );
}
