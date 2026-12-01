/** Data e hora de uma notificação (`instante` ISO-8601) no formato brasileiro, no fuso do navegador. */
export function formatarInstante(instante: string): { data: string; hora: string } | null {
  const momento = new Date(instante);
  if (Number.isNaN(momento.getTime())) {
    return null;
  }
  const dois = (valor: number) => String(valor).padStart(2, '0');
  return {
    data: `${dois(momento.getDate())}/${dois(momento.getMonth() + 1)}/${momento.getFullYear()}`,
    hora: `${dois(momento.getHours())}:${dois(momento.getMinutes())}`,
  };
}
