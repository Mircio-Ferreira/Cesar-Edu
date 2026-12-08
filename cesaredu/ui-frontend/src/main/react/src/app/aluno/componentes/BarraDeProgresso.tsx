/**
 * Barra de progresso do protótipo; verde quando completa. `grande` usa a versão `.lg`. `crescer` (`flex: 1`) só vale
 * para a barra ao lado de um texto numa linha; em card em coluna ela colapsaria e sumiria.
 */
export function BarraDeProgresso({
  percentual,
  grande = false,
  crescer = false,
  rotulo,
}: {
  percentual: number;
  grande?: boolean;
  crescer?: boolean;
  rotulo: string;
}) {
  const classes = ['ce-progress', percentual >= 100 ? 'green' : '', grande ? 'lg' : '', crescer ? 'grow' : '']
    .filter(Boolean)
    .join(' ');
  return (
    <div
      className={classes}
      role="progressbar"
      aria-label={rotulo}
      aria-valuemin={0}
      aria-valuemax={100}
      aria-valuenow={percentual}
    >
      <i style={{ width: `${percentual}%` }} />
    </div>
  );
}
