import { Link } from 'react-router';

/** Marca do CESAR EDU: o círculo escuro com os três círculos laranja do protótipo. */
export function Marca({ largura = 44 }: { largura?: number }) {
  return (
    <svg viewBox="0 0 600 555" style={{ width: largura }} aria-hidden="true">
      <circle cx="277" cy="277" r="277" fill="#13222F" />
      <circle cx="508" cy="150" r="92" fill="#EE7440" />
      <circle cx="312" cy="283" r="64" fill="#EE7440" />
      <circle cx="159" cy="370" r="42" fill="#EE7440" />
    </svg>
  );
}

/** Marca com o nome, que leva à tela inicial. */
export function Logo() {
  return (
    <Link className="logo" to="/">
      <Marca />
      <span>CESAR EDU</span>
    </Link>
  );
}
