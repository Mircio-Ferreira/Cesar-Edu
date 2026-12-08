import { Link } from 'react-router';
import type { AvisoDoFeed } from '../../aprendizagem/feed-api';
import { iniciais } from '../../professor/modelo/formatos';
import { useFeedsDasTrilhas, useMinhasTrilhas } from '../hooks/useMinhasTrilhas';
import { formatarInstante } from '../modelo/notificacoes';

export interface UltimoAviso {
  trilha: string;
  aviso: AvisoDoFeed;
}

/** O último aviso do gestor de cada trilha do servidor; vazio se não há trilha ou aviso. */
export function useUltimosAvisos(): UltimoAviso[] {
  const trilhas = useMinhasTrilhas();
  const feeds = useFeedsDasTrilhas((trilhas.data ?? []).map((trilha) => trilha.trilha));
  return (trilhas.data ?? []).flatMap((trilha, indice) => {
    const aviso = feeds[indice]?.data?.[0];
    return aviso ? [{ trilha: trilha.trilha, aviso }] : [];
  });
}

/**
 * "Mural de avisos" da tela Trilhas (aluno-trilha.html): um card com um atalho para o feed completo, que mostra
 * quem publicou o último aviso do gestor da trilha e quando.
 */
export function MuralDeAvisos({ ultimos }: { ultimos: UltimoAviso[] }) {
  return (
    <div className="ce-card compact" style={{ gap: 12 }}>
      <div className="ce-row between">
        <h2>Mural de avisos</h2>
      </div>
      {ultimos.map(({ trilha, aviso }) => {
        const momento = aviso.instante ? formatarInstante(aviso.instante) : null;
        return (
          <Link
            key={trilha}
            className="ce-card post"
            to="/aluno/avisos"
            style={{
              textDecoration: 'none',
              color: 'inherit',
              padding: 16,
              flex: 1,
              justifyContent: 'center',
            }}
          >
            <div className="meta">
              <div className="who">
                <span className="avatar lg" aria-hidden="true">
                  {iniciais(aviso.gestorNome)}
                </span>
                <div>
                  <div className="ce-row" style={{ gap: 8 }}>
                    <b className="strong">{aviso.gestorNome}</b>
                    <span className="ce-badge orange">Gestor da Trilha</span>
                  </div>
                  {momento && (
                    <span className="small muted">
                      Último aviso em {momento.data} às {momento.hora}
                    </span>
                  )}
                </div>
              </div>
            </div>
          </Link>
        );
      })}
    </div>
  );
}
