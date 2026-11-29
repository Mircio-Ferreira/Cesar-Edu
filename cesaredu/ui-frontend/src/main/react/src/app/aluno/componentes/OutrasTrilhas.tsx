import { useState } from 'react';
import type {
  OutraTrilhaProjecao,
  SituacaoDoPedido,
} from '../../aprendizagem/solicitacao-trilha-api';
import { useOutrasTrilhas } from '../hooks/useOutrasTrilhas';
import { Carregando, ErroDaConsulta } from './Estados';
import { ModalSolicitarAcesso } from './ModalSolicitarAcesso';

const SELO: Record<SituacaoDoPedido, { rotulo: string; classe: string }> = {
  DISPONIVEL: { rotulo: 'Disponível', classe: '' },
  PENDENTE: { rotulo: 'Solicitação pendente', classe: 'yellow' },
  REJEITADA: { rotulo: 'Solicitação indeferida', classe: 'red' },
};

/** Seção "Outras trilhas" (aluno-trilha.html): o pedido de acesso a cada trilha e a situação dele (AMANDA-F1). */
export function OutrasTrilhas() {
  const trilhas = useOutrasTrilhas();
  const [escolhida, setEscolhida] = useState<OutraTrilhaProjecao | null>(null);

  return (
    <>
      <div>
        <h2>Outras trilhas</h2>
        <p className="muted">
          Trilhas de outras secretarias. Peça acesso diretamente na trilha que quiser.
        </p>
      </div>
      {trilhas.isPending && <Carregando texto="Carregando as outras trilhas..." />}
      {trilhas.isError && <ErroDaConsulta erro={trilhas.error} />}
      {trilhas.isSuccess && trilhas.data.length === 0 && (
        <p className="muted">Não há outras trilhas disponíveis no momento.</p>
      )}
      {trilhas.isSuccess && trilhas.data.length > 0 && (
        <div className="grid2" style={{ gridTemplateColumns: 'repeat(2,1fr)' }}>
          {trilhas.data.map((trilha) => {
            const selo = SELO[trilha.situacaoDoPedido];
            return (
              <div className="ce-card course" key={trilha.trilha}>
                <div className="cover" />
                <div className="ce-row between">
                  <h3>{trilha.nome}</h3>
                  <span className={`ce-badge ${selo.classe}`.trim()}>{selo.rotulo}</span>
                </div>
                <div className="ce-row end">
                  {trilha.situacaoDoPedido === 'PENDENTE' ? (
                    <span
                      className="ce-btn sec sm"
                      style={{ opacity: 0.55, pointerEvents: 'none' }}
                    >
                      Aguardando análise
                    </span>
                  ) : (
                    <button
                      type="button"
                      className={`ce-btn ${trilha.situacaoDoPedido === 'REJEITADA' ? 'sec' : 'accent'} sm`}
                      onClick={() => setEscolhida(trilha)}
                    >
                      {trilha.situacaoDoPedido === 'REJEITADA'
                        ? 'Solicitar novamente'
                        : 'Solicitar acesso'}{' '}
                      <span className="visually-hidden">{trilha.nome}</span>
                    </button>
                  )}
                </div>
              </div>
            );
          })}
        </div>
      )}
      {escolhida && <ModalSolicitarAcesso trilha={escolhida} aoFechar={() => setEscolhida(null)} />}
    </>
  );
}
