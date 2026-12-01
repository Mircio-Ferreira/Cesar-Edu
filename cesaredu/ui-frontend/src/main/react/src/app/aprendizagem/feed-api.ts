import { chamarApi } from '../../d5';

/**
 * Chamadas ao backend do feed de avisos do gestor da trilha, lido pelo servidor (MIRCIO-F3 RN3): as trilhas dele e o
 * feed de cada uma. Só o gestor responsável e os alunos com matrícula ativa leem o feed.
 */

/** Trilha em que o servidor tem matrícula ativa, com o gestor responsável. Os identificadores chegam como texto. */
export interface MinhaTrilha {
  trilha: string;
  nome: string;
  gestorNome: string;
}

/** Aviso do feed. `instante` e `atualizadoEm` são ISO-8601; `editado` só é verdadeiro depois de uma edição. */
export interface AvisoDoFeed {
  identificador: string;
  trilha: string;
  gestor: string;
  conteudo: string;
  instante: string | null;
  atualizadoEm: string | null;
  editado: boolean;
  gestorNome: string;
}

export function listarMinhasTrilhas(): Promise<MinhaTrilha[]> {
  return chamarApi('/backend/cesaredu/minha-trilha');
}

/** O feed da trilha, do aviso mais recente ao mais antigo. */
export async function buscarFeed(trilha: string): Promise<AvisoDoFeed[]> {
  const feed = await chamarApi<{ avisos: AvisoDoFeed[] }>(
    `/backend/cesaredu/aviso/feed?trilha=${encodeURIComponent(trilha)}`,
  );
  return feed.avisos;
}
