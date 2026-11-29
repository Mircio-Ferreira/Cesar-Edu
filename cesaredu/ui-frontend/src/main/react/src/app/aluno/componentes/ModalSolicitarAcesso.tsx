import { useForm } from 'react-hook-form';
import {
  justificativaValida,
  type OutraTrilhaProjecao,
} from '../../aprendizagem/solicitacao-trilha-api';
import { useSolicitarAcesso } from '../hooks/useSolicitarAcesso';
import { CampoJustificativa } from './CampoJustificativa';
import { ErroDaConsulta } from './Estados';

/**
 * Modal "Solicitar acesso" da lista de outras trilhas (protótipo). É montado só enquanto está aberto, então o
 * formulário começa sempre vazio. Ao enviar, mostra "Solicitação enviada".
 */
export function ModalSolicitarAcesso({
  trilha,
  aoFechar,
}: {
  trilha: OutraTrilhaProjecao;
  aoFechar: () => void;
}) {
  const solicitar = useSolicitarAcesso();
  const { register, handleSubmit, watch } = useForm<{ justificativa: string }>({
    defaultValues: { justificativa: '' },
  });
  const justificativa = watch('justificativa');

  if (solicitar.isSuccess) {
    return (
      <div className="ce-modal aberto" onKeyDown={(e) => e.key === 'Escape' && aoFechar()}>
        <div
          className="box"
          role="dialog"
          aria-modal="true"
          aria-labelledby="titulo-solicitacao-enviada"
        >
          <h2 id="titulo-solicitacao-enviada">Solicitação enviada</h2>
          <p className="muted">O gestor da trilha foi notificado e vai analisar seu pedido.</p>
          <div className="actions">
            <button type="button" className="ce-btn" onClick={aoFechar}>
              Voltar para trilhas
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
        aria-labelledby="titulo-solicitar-acesso"
        noValidate
        onSubmit={handleSubmit((campos) =>
          solicitar.mutate({ trilha: trilha.trilha, justificativa: campos.justificativa }),
        )}
      >
        <h2 id="titulo-solicitar-acesso">Solicitar acesso · {trilha.nome}</h2>
        <p className="muted">O gestor da trilha vai analisar seu pedido.</p>
        <CampoJustificativa
          id="justificativa-modal"
          registro={register('justificativa')}
          texto={justificativa}
        />
        {solicitar.isError && <ErroDaConsulta erro={solicitar.error} />}
        <div className="actions">
          <button type="button" className="ce-btn sec" onClick={aoFechar}>
            Cancelar
          </button>
          <button
            type="submit"
            className="ce-btn accent"
            disabled={!justificativaValida(justificativa) || solicitar.isPending}
          >
            Enviar solicitação
          </button>
        </div>
      </form>
    </div>
  );
}
