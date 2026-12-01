import type { ReactNode } from 'react';
import { iniciais } from '../../professor/modelo/formatos';
import type { AvisoDoFeed } from '../../aprendizagem/feed-api';
import { formatarInstante } from '../modelo/notificacoes';

/** Texto "Publicado em 14/10/2026 às 10:30", com "· editado em 15/10/2026 às 09:12" quando houve edição. */
function linhaDeData(aviso: AvisoDoFeed): string {
  const publicado = aviso.instante ? formatarInstante(aviso.instante) : null;
  const editado = aviso.editado && aviso.atualizadoEm ? formatarInstante(aviso.atualizadoEm) : null;
  const partes: string[] = [];
  if (publicado) {
    partes.push(`Publicado em ${publicado.data} às ${publicado.hora}`);
  }
  if (editado) {
    partes.push(`editado em ${editado.data} às ${editado.hora}`);
  }
  return partes.join(' · ');
}

/**
 * Feed da trilha (aluno-avisos.html e gestor-avisos.html): os avisos do gestor, do mais recente ao mais antigo. O
 * gestor passa `acoes` (Editar e Excluir) e o nome da trilha para a linha "Visível para"; o servidor só lê.
 */
export function FeedDeAvisos({
  avisos,
  acoes,
  visivelPara,
  vazio = 'O gestor ainda não publicou avisos nesta trilha.',
}: {
  avisos: AvisoDoFeed[];
  acoes?: (aviso: AvisoDoFeed) => ReactNode;
  visivelPara?: string;
  vazio?: string;
}) {
  if (avisos.length === 0) {
    return <p className="muted">{vazio}</p>;
  }
  return (
    <div className="ce-col">
      {avisos.map((aviso) => (
        <div className="ce-card post" key={aviso.identificador}>
          <div className="meta">
            <div className="who">
              <span className="avatar lg" aria-hidden="true">
                {iniciais(aviso.gestorNome)}
              </span>
              <div>
                <div className="ce-row" style={{ gap: 8 }}>
                  <b className="strong">{aviso.gestorNome}</b>
                  <span className="ce-badge orange">Gestor da Trilha</span>
                  {aviso.editado && <span className="ce-badge">editado</span>}
                </div>
                <span className="small muted">{linhaDeData(aviso)}</span>
              </div>
            </div>
            {acoes && (
              <div className="ce-row" style={{ gap: 8 }}>
                {acoes(aviso)}
              </div>
            )}
          </div>
          <p style={{ fontSize: 15, lineHeight: '24px' }}>{aviso.conteudo}</p>
          {visivelPara && (
            <div>
              <span className="vis">Visível para: Alunos da Trilha {visivelPara}</span>
            </div>
          )}
        </div>
      ))}
    </div>
  );
}
