import { Link } from 'react-router';
import { iniciais } from '../../professor/modelo/formatos';
import { useFeedsDasTrilhas, useMinhasTrilhas } from '../hooks/useMinhasTrilhas';
import { formatarInstante } from '../modelo/notificacoes';

/**
 * "Mural de avisos" da tela Trilhas (aluno-trilha.html): o último aviso do gestor de cada trilha do servidor, com o
 * atalho para o feed completo. Sem trilha ou sem aviso, o mural não aparece.
 */
export function MuralDeAvisos() {
  const trilhas = useMinhasTrilhas();
  const feeds = useFeedsDasTrilhas((trilhas.data ?? []).map((trilha) => trilha.trilha));

  const ultimos = (trilhas.data ?? []).flatMap((trilha, indice) => {
    const aviso = feeds[indice]?.data?.[0];
    return aviso ? [{ trilha, aviso }] : [];
  });
  if (ultimos.length === 0) {
    return null;
  }
  return (
    <div className="ce-col">
      <h2>Mural de avisos</h2>
      {ultimos.map(({ trilha, aviso }) => {
        const momento = aviso.instante ? formatarInstante(aviso.instante) : null;
        return (
          <div className="ce-card compact" key={trilha.trilha}>
            <div className="ce-row between">
              <div className="ce-row" style={{ gap: 12 }}>
                <span className="avatar" aria-hidden="true">
                  {iniciais(aviso.gestorNome)}
                </span>
                <div>
                  <b className="strong">{aviso.gestorNome}</b>
                  <div className="small muted">
                    Trilha {trilha.nome}
                    {momento && ` · último aviso em ${momento.data} às ${momento.hora}`}
                  </div>
                </div>
              </div>
              <Link to="/aluno/avisos">Ver todos os avisos</Link>
            </div>
            <p style={{ fontSize: 15, lineHeight: '24px' }}>{aviso.conteudo}</p>
          </div>
        );
      })}
    </div>
  );
}
