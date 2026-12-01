import { Link } from 'react-router';

export interface Migalha {
  rotulo: string;
  para?: string;
}

/** Caminho de navegação (`.crumbs` do protótipo): os itens com `para` são links, o último é o texto da tela. */
export function Migalhas({ itens }: { itens: Migalha[] }) {
  return (
    <nav className="crumbs" aria-label="Caminho">
      {itens.map((item, indice) => (
        <span key={item.rotulo}>
          {indice > 0 && ' / '}
          {item.para ? <Link to={item.para}>{item.rotulo}</Link> : item.rotulo}
        </span>
      ))}
    </nav>
  );
}
