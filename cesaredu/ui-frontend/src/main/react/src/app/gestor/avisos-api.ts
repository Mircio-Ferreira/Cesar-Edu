import { queryOptions } from '@tanstack/react-query';
import { chamarApi } from '../../d5';
import {
  buscarFeed,
  listarMinhasTrilhas,
  type AvisoDoFeed,
} from '../aprendizagem/feed-api';
import { chavesAluno } from '../aluno/hooks/chaves';

/**
 * Chamadas ao backend dos avisos do gestor para os alunos da trilha (MIRCIO-F3): a trilha dele, o feed e as ações de
 * publicar, editar e excluir. As regras (só o gestor responsável, texto de 1 a 2000 caracteres) são do backend; as
 * conferências daqui só evitam pedidos que ele recusaria.
 */

/** Tamanho máximo do aviso, sem contar os espaços das pontas (RN2). */
export const CONTEUDO_MAXIMO = 2000;

export function conteudoValido(texto: string): boolean {
  const tamanho = texto.trim().length;
  return tamanho >= 1 && tamanho <= CONTEUDO_MAXIMO;
}

/** As trilhas de que o gestor autenticado é responsável. */
export const consultaTrilhasDoGestor = queryOptions({
  queryKey: ['gestor', 'trilhas-de-avisos'],
  queryFn: listarMinhasTrilhas,
});

/** O feed da trilha, na mesma chave que o servidor usa, para uma mudança do gestor chegar ao feed dele. */
export function consultaFeedDaTrilha(trilha: string) {
  return queryOptions({ queryKey: chavesAluno.feed(trilha), queryFn: () => buscarFeed(trilha) });
}

export function publicarAviso(trilha: string, gestor: string, conteudo: string): Promise<void> {
  return chamarApi('/backend/cesaredu/aviso/incluir', {
    method: 'POST',
    corpo: { trilha, gestor, conteudo: conteudo.trim() },
  });
}

/** Troca só o conteúdo; o aviso passa a exibir "editado" com a data da atualização (RN4). */
export function editarAviso(aviso: AvisoDoFeed, conteudo: string): Promise<void> {
  return chamarApi(`/backend/cesaredu/aviso/${encodeURIComponent(aviso.identificador)}/alterar`, {
    method: 'POST',
    corpo: {
      identificador: aviso.identificador,
      trilha: aviso.trilha,
      gestor: aviso.gestor,
      conteudo: conteudo.trim(),
    },
  });
}

/** Remove o aviso do feed de todos os alunos da trilha, de forma permanente (RN5). */
export function excluirAviso(identificador: string): Promise<void> {
  return chamarApi(`/backend/cesaredu/aviso/${encodeURIComponent(identificador)}/excluir`, {
    method: 'POST',
  });
}
