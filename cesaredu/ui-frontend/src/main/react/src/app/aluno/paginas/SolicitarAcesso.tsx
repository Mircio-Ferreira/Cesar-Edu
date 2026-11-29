import { useForm } from 'react-hook-form';
import { Link } from 'react-router';
import { justificativaValida } from '../../aprendizagem/solicitacao-trilha-api';
import { CampoJustificativa } from '../componentes/CampoJustificativa';
import { Carregando, ErroDaConsulta } from '../componentes/Estados';
import { useOutrasTrilhas } from '../hooks/useOutrasTrilhas';
import { useSolicitarAcesso } from '../hooks/useSolicitarAcesso';

interface Campos {
  trilha: string;
  justificativa: string;
}

/** Tela "Solicitar acesso a outra trilha" (aluno-solicitar.html): o novo pedido, com a justificativa validada (AMANDA-F1). */
export function SolicitarAcesso() {
  const trilhas = useOutrasTrilhas();
  const solicitar = useSolicitarAcesso();
  const { register, handleSubmit, watch } = useForm<Campos>({
    defaultValues: { trilha: '', justificativa: '' },
  });
  const justificativa = watch('justificativa');
  const escolhida = watch('trilha');
  // Só se pede de novo uma trilha sem pedido ou com pedido indeferido; a pendente espera a análise.
  const pedidas = (trilhas.data ?? []).filter((trilha) => trilha.situacaoDoPedido !== 'PENDENTE');
  const trilha = escolhida || pedidas[0]?.trilha || '';

  return (
    <>
      <div className="page-head">
        <div>
          <h1>Solicitar acesso a outra trilha</h1>
          <p>
            Peça inscrição em trilhas de outras secretarias. O gestor responsável analisa o pedido.
          </p>
        </div>
      </div>
      {trilhas.isPending && <Carregando texto="Carregando as trilhas..." />}
      {trilhas.isError && <ErroDaConsulta erro={trilhas.error} />}
      {trilhas.isSuccess && (
        <div className="grid2" style={{ gridTemplateColumns: '1fr', maxWidth: 640 }}>
          <form
            className="ce-card"
            noValidate
            onSubmit={handleSubmit((campos) =>
              solicitar.mutate({ trilha, justificativa: campos.justificativa }),
            )}
          >
            <h2>Novo pedido</h2>
            {pedidas.length === 0 ? (
              <p className="muted">Não há trilhas para solicitar no momento.</p>
            ) : (
              <>
                <div className="field">
                  <label htmlFor="trilha">Trilha desejada</label>
                  <select id="trilha" value={trilha} {...register('trilha')}>
                    {pedidas.map((item) => (
                      <option key={item.trilha} value={item.trilha}>
                        {item.nome}
                        {item.situacaoDoPedido === 'REJEITADA' ? ' (solicitação indeferida)' : ''}
                      </option>
                    ))}
                  </select>
                </div>
                <CampoJustificativa
                  id="justificativa"
                  registro={register('justificativa')}
                  texto={justificativa}
                />
                {solicitar.isError && <ErroDaConsulta erro={solicitar.error} />}
                <div className="ce-row end">
                  <button
                    type="submit"
                    className="ce-btn accent"
                    disabled={!justificativaValida(justificativa) || solicitar.isPending}
                  >
                    Enviar solicitação
                  </button>
                </div>
              </>
            )}
            <span className="small muted">
              Não é possível pedir uma trilha que já tem pedido pendente ou matrícula ativa.
            </span>
          </form>
        </div>
      )}
      {solicitar.isSuccess && (
        <div className="ce-modal aberto">
          <div
            className="box"
            role="dialog"
            aria-modal="true"
            aria-labelledby="titulo-solicitacao-enviada"
          >
            <h2 id="titulo-solicitacao-enviada">Solicitação enviada</h2>
            <p className="muted">O gestor da trilha foi notificado e vai analisar seu pedido.</p>
            <div className="actions">
              <Link className="ce-btn" to="/aluno/trilhas">
                Voltar para trilhas
              </Link>
            </div>
          </div>
        </div>
      )}
    </>
  );
}
