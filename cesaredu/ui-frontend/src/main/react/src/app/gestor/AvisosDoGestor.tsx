import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { consultaAutenticacao, mensagemErro, useNotificacoes } from '../../d5';
import { chavesAluno } from '../aluno/hooks/chaves';
import { Carregando, ErroDaConsulta } from '../aluno/componentes/Estados';
import { FeedDeAvisos } from '../aluno/componentes/FeedDeAvisos';
import type { AvisoDoFeed } from '../aprendizagem/feed-api';
import { AcoesDoModal, Modal } from '../professor/componentes/Modal';
import {
  CONTEUDO_MAXIMO,
  conteudoValido,
  consultaFeedDaTrilha,
  consultaTrilhasDoGestor,
  editarAviso,
  excluirAviso,
  publicarAviso,
} from './avisos-api';

/** Caixa de texto do protótipo (`.editor`), sem a barra de formatação: o backend guarda texto puro. */
function CaixaDoAviso({ rotulo, ...campo }: { rotulo: string } & React.ComponentProps<'textarea'>) {
  return (
    <div className="editor">
      <textarea aria-label={rotulo} {...campo} />
    </div>
  );
}

function ModalDeEdicao({
  aviso,
  ocupado,
  aoSalvar,
  aoFechar,
}: {
  aviso: AvisoDoFeed;
  ocupado: boolean;
  aoSalvar: (conteudo: string) => void;
  aoFechar: () => void;
}) {
  const { register, handleSubmit, watch } = useForm<{ conteudo: string }>({
    defaultValues: { conteudo: aviso.conteudo },
  });
  const texto = watch('conteudo');
  return (
    <Modal titulo="Editar aviso" aoFechar={aoFechar} aoEnviar={handleSubmit((c) => aoSalvar(c.conteudo))}>
      <CaixaDoAviso rotulo="Texto do aviso" {...register('conteudo')} />
      <p className="small muted">
        Ao salvar, o aviso passa a exibir o selo “editado” com a data da atualização.
      </p>
      <AcoesDoModal
        aoCancelar={aoFechar}
        rotulo="Salvar alteração"
        desabilitado={!conteudoValido(texto) || ocupado}
      />
    </Modal>
  );
}

/**
 * Tela "Feed de avisos da trilha" do gestor (gestor-avisos.html): publica, edita e exclui os avisos da trilha dele.
 * Usa a primeira trilha de que o gestor é responsável.
 */
export function AvisosDoGestor() {
  const { publicar } = useNotificacoes();
  const clienteConsultas = useQueryClient();
  const autenticacao = useQuery(consultaAutenticacao);
  const trilhas = useQuery(consultaTrilhasDoGestor);
  const trilha = trilhas.data?.[0];
  const feed = useQuery({ ...consultaFeedDaTrilha(trilha?.trilha ?? ''), enabled: Boolean(trilha) });
  const [editando, setEditando] = useState<AvisoDoFeed | null>(null);
  const [excluindo, setExcluindo] = useState<AvisoDoFeed | null>(null);
  const { register, handleSubmit, watch, reset } = useForm<{ conteudo: string }>({
    defaultValues: { conteudo: '' },
  });
  const texto = watch('conteudo');

  const atualizarFeed = () =>
    clienteConsultas.invalidateQueries({ queryKey: chavesAluno.feed(trilha?.trilha ?? '') });
  const aoFalhar = (erro: unknown) => publicar('erro', mensagemErro(erro));
  const novo = useMutation({
    mutationFn: (conteudo: string) =>
      publicarAviso(trilha!.trilha, autenticacao.data?.usuario ?? '', conteudo),
    onSuccess: async () => {
      reset({ conteudo: '' });
      await atualizarFeed();
    },
    onError: aoFalhar,
  });
  const editar = useMutation({
    mutationFn: ({ aviso, conteudo }: { aviso: AvisoDoFeed; conteudo: string }) =>
      editarAviso(aviso, conteudo),
    onSuccess: async () => {
      setEditando(null);
      await atualizarFeed();
    },
    onError: aoFalhar,
  });
  const excluir = useMutation({
    mutationFn: (aviso: AvisoDoFeed) => excluirAviso(aviso.identificador),
    onSuccess: async () => {
      setExcluindo(null);
      await atualizarFeed();
    },
    onError: aoFalhar,
  });

  if (trilhas.isPending) {
    return <Carregando texto="Carregando a sua trilha..." />;
  }
  if (trilhas.isError) {
    return <ErroDaConsulta erro={trilhas.error} />;
  }

  return (
    <>
      <div className="page-head">
        <div>
          <h1>Feed de avisos da trilha</h1>
          <p>Comunicados exibidos somente aos alunos com vínculo ativo na sua trilha.</p>
        </div>
      </div>

      {!trilha && (
        <div className="notice red" role="alert">
          <b>Seu perfil não é responsável por nenhuma trilha.</b>
          <p>Só o gestor responsável por uma trilha publica avisos para ela.</p>
        </div>
      )}

      {trilha && (
        <>
          <form
            className="ce-card"
            noValidate
            onSubmit={handleSubmit((campos) => novo.mutate(campos.conteudo))}
          >
            <h2>Criar novo aviso</h2>
            <CaixaDoAviso
              rotulo="Novo aviso"
              placeholder="Escreva aqui o aviso ou orientação para os alunos da trilha..."
              {...register('conteudo')}
            />
            <div className="ce-row between">
              <span className="small muted">O campo não pode ser publicado em branco.</span>
              <div className="ce-row">
                <span className="counter">
                  {texto.trim().length} / {CONTEUDO_MAXIMO} caracteres
                </span>
                <button
                  type="submit"
                  className="ce-btn accent"
                  disabled={!conteudoValido(texto) || novo.isPending}
                >
                  Publicar no Feed
                </button>
              </div>
            </div>
          </form>

          <div className="ce-row between">
            <h2>
              Feed da Trilha{feed.isSuccess && ` (${feed.data.length} ${feed.data.length === 1 ? 'aviso ativo' : 'avisos ativos'})`}
            </h2>
            <span className="small muted">Mais recentes primeiro</span>
          </div>
          {feed.isPending && <Carregando texto="Carregando o feed..." />}
          {feed.isError && <ErroDaConsulta erro={feed.error} />}
          {feed.isSuccess && (
            <FeedDeAvisos
              avisos={feed.data}
              visivelPara={trilha.nome}
              vazio="Você ainda não publicou avisos nesta trilha."
              acoes={(aviso) => (
                <>
                  <button type="button" className="ce-btn sec sm" onClick={() => setEditando(aviso)}>
                    Editar
                  </button>
                  <button
                    type="button"
                    className="ce-btn sm"
                    style={{ background: 'var(--vermelho-claro)', color: 'var(--vermelho)' }}
                    onClick={() => setExcluindo(aviso)}
                  >
                    Excluir
                  </button>
                </>
              )}
            />
          )}
        </>
      )}

      {editando && (
        <ModalDeEdicao
          aviso={editando}
          ocupado={editar.isPending}
          aoSalvar={(conteudo) => editar.mutate({ aviso: editando, conteudo })}
          aoFechar={() => setEditando(null)}
        />
      )}
      {excluindo && (
        <Modal
          titulo="Excluir aviso?"
          aoFechar={() => setExcluindo(null)}
          aoEnviar={() => excluir.mutate(excluindo)}
        >
          <p className="muted">
            Esta ação removerá permanentemente este comunicado do feed de todos os alunos da trilha.
          </p>
          <AcoesDoModal
            aoCancelar={() => setExcluindo(null)}
            rotulo="Confirmar exclusão"
            perigo
            desabilitado={excluir.isPending}
          />
        </Modal>
      )}
    </>
  );
}
