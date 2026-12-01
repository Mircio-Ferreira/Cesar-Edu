import { mensagemErro } from '../../../d5';

/** Indicador de carregamento das consultas, anunciado aos leitores de tela como `status`. */
export function Carregando({ texto = 'Carregando...' }: { texto?: string }) {
  return (
    <p className="muted" role="status">
      {texto}
    </p>
  );
}

/** Mostra a mensagem do backend (ou uma genérica) quando uma consulta ou uma operação falha. */
export function ErroDaConsulta({ erro }: { erro: unknown }) {
  return (
    <div className="notice red" role="alert">
      <b>{mensagemErro(erro)}</b>
    </div>
  );
}
