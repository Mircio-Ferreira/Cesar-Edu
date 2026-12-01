import type { ReactNode } from 'react';

/** Cabeçalho das telas (`.page-head`): o título e o texto de apoio à esquerda e as ações à direita. */
export function CabecalhoDaPagina({
  titulo,
  texto,
  acoes,
}: {
  titulo: string;
  texto: string;
  acoes?: ReactNode;
}) {
  return (
    <div className="page-head">
      <div>
        <h1>{titulo}</h1>
        <p>{texto}</p>
      </div>
      {acoes && <div className="ce-row">{acoes}</div>}
    </div>
  );
}
