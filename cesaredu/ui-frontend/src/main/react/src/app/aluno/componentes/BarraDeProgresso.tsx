/** Barra de progresso do protótipo; verde quando completa. `grande` usa a versão `.lg`. */
export function BarraDeProgresso({
  percentual,
  grande = false,
  rotulo,
}: {
  percentual: number;
  grande?: boolean;
  rotulo: string;
}) {
  const classes = ['ce-progress', percentual >= 100 ? 'green' : '', grande ? 'lg' : '', 'grow']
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
