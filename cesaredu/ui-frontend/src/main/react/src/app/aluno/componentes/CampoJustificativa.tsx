import type { UseFormRegisterReturn } from 'react-hook-form';
import {
  JUSTIFICATIVA_MAXIMO,
  JUSTIFICATIVA_MINIMO,
} from '../../aprendizagem/solicitacao-trilha-api';

/** Campo "Justificativa" do protótipo, com a dica da regra e o contador de caracteres (sem contar os espaços das pontas). */
export function CampoJustificativa({
  id,
  registro,
  texto,
}: {
  id: string;
  registro: UseFormRegisterReturn;
  texto: string;
}) {
  return (
    <>
      <div className="field">
        <label htmlFor={id}>Justificativa</label>
        <textarea
          id={id}
          placeholder={`Explique por que você precisa desta trilha (${JUSTIFICATIVA_MINIMO} a ${JUSTIFICATIVA_MAXIMO} caracteres)`}
          {...registro}
        />
        <span className="help">
          Mínimo de {JUSTIFICATIVA_MINIMO} e máximo de {JUSTIFICATIVA_MAXIMO} caracteres. Texto em
          branco ou só com espaços não é aceito.
        </span>
      </div>
      <div className="counter">
        {texto.trim().length} / {JUSTIFICATIVA_MAXIMO}
      </div>
    </>
  );
}
