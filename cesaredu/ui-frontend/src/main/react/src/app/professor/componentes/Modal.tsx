import type { ReactNode } from 'react';
import { useId } from 'react';

/**
 * Modal do protótipo (`.modal > .box`). O protótipo o abre por âncora (`#novo`); aqui ele é montado só enquanto
 * está aberto, então os campos começam sempre do estado inicial. Esc e o clique no fundo o fecham.
 */
export function Modal({
  titulo,
  aoFechar,
  aoEnviar,
  children,
}: {
  titulo: string;
  aoFechar: () => void;
  /** Quando informado, o conteúdo vira um formulário que chama esta função ao ser enviado. */
  aoEnviar?: () => void;
  children: ReactNode;
}) {
  const idTitulo = useId();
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
        aria-labelledby={idTitulo}
        noValidate
        onSubmit={(evento) => {
          evento.preventDefault();
          aoEnviar?.();
        }}
      >
        <h2 id={idTitulo}>{titulo}</h2>
        {children}
      </form>
    </div>
  );
}

/** Rodapé do modal (`.actions`): o botão de cancelar e o botão principal, que envia o formulário. */
export function AcoesDoModal({
  aoCancelar,
  rotuloCancelar = 'Cancelar',
  rotulo,
  perigo = false,
  desabilitado = false,
}: {
  aoCancelar: () => void;
  rotuloCancelar?: string;
  rotulo: string;
  perigo?: boolean;
  desabilitado?: boolean;
}) {
  return (
    <div className="actions">
      <button type="button" className="ce-btn sec" onClick={aoCancelar}>
        {rotuloCancelar}
      </button>
      <button
        type="submit"
        className={`ce-btn ${perigo ? 'danger' : 'accent'}`}
        disabled={desabilitado}
      >
        {rotulo}
      </button>
    </div>
  );
}

/** Modal de confirmação do protótipo: um texto e os botões Cancelar e a ação (em vermelho nas exclusões). */
export function ModalDeConfirmacao({
  titulo,
  texto,
  rotulo,
  aoConfirmar,
  aoFechar,
  ocupado = false,
}: {
  titulo: string;
  texto: string;
  rotulo: string;
  aoConfirmar: () => void;
  aoFechar: () => void;
  ocupado?: boolean;
}) {
  return (
    <Modal titulo={titulo} aoFechar={aoFechar} aoEnviar={aoConfirmar}>
      <p className="muted">{texto}</p>
      <AcoesDoModal aoCancelar={aoFechar} rotulo={rotulo} perigo desabilitado={ocupado} />
    </Modal>
  );
}

/** Modal só de aviso, com o botão "Entendi" (protótipo: "Não é possível excluir"). */
export function ModalDeAviso({
  titulo,
  texto,
  aoFechar,
}: {
  titulo: string;
  texto: string;
  aoFechar: () => void;
}) {
  return (
    <Modal titulo={titulo} aoFechar={aoFechar}>
      <p className="muted">{texto}</p>
      <div className="actions">
        <button type="button" className="ce-btn" onClick={aoFechar}>
          Entendi
        </button>
      </div>
    </Modal>
  );
}
