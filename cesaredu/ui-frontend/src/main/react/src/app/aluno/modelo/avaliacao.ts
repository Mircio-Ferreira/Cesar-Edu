/** Nota média com uma casa decimal e vírgula, como no protótipo ("4,7"). */
export function formatarNota(media: number): string {
  return media.toFixed(1).replace('.', ',');
}

/** "1 avaliação" ou "184 avaliações". */
export function rotuloDeAvaliacoes(total: number): string {
  return total === 1 ? '1 avaliação' : `${total} avaliações`;
}

/** "1 aula" ou "9 aulas". */
export function rotuloDeAulas(total: number): string {
  return total === 1 ? '1 aula' : `${total} aulas`;
}
