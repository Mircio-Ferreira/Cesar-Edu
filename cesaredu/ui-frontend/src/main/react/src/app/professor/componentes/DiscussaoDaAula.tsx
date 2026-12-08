import { useMutation, useQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { Link } from 'react-router';
import { mensagemErro, useNotificacoes } from '../../../d5';
import {
  consultaRespostas,
  editarComentario,
  excluirComentario,
  publicarComentario,
  type ComentarioDaAula,
} from '../api/professor-api';
import { invalidarProfessor } from '../hooks/invalidar';
import { iniciais, tempoRelativo } from '../modelo/formatos';
import { AcoesDoModal, Modal } from './Modal';

/** Tamanho máximo do comentário (MIRCIO-F2 RN2). */
const CONTEUDO_MAXIMO = 1000;

function conteudoValido(texto: string): boolean {
  const aparado = texto.trim();
  return aparado.length > 0 && aparado.length <= CONTEUDO_MAXIMO;
}

function nomeDoAutor(comentario: ComentarioDaAula): string {
  return comentario.autorNome ?? comentario.autor;
}

/** Trecho citado nos modais de resposta e de exclusão (`.notice` creme do protótipo). */
function Citacao({ comentario }: { comentario: ComentarioDaAula }) {
  return (
    <div className="notice" style={{ background: 'var(--creme)', color: 'var(--navy)' }}>
      <b>{nomeDoAutor(comentario)}</b>
      <p style={{ fontSize: 13, lineHeight: '18px' }}>{comentario.conteudo}</p>
    </div>
  );
}

type ModalAberto =
  | { tipo: 'responder'; comentario: ComentarioDaAula; pai: string }
  | { tipo: 'editar'; comentario: ComentarioDaAula }
  | { tipo: 'excluir'; comentario: ComentarioDaAula };

function ModalDeTexto({
  titulo,
  rotuloDoCampo,
  ajuda,
  inicial,
  rotulo,
  citacao,
  aoEnviar,
  aoFechar,
  ocupado,
}: {
  titulo: string;
  rotuloDoCampo: string;
  ajuda: string;
  inicial: string;
  rotulo: string;
  citacao?: ComentarioDaAula;
  aoEnviar: (conteudo: string) => void;
  aoFechar: () => void;
  ocupado: boolean;
}) {
  const { register, handleSubmit, watch } = useForm<{ conteudo: string }>({
    defaultValues: { conteudo: inicial },
  });
  return (
    <Modal titulo={titulo} aoFechar={aoFechar} aoEnviar={handleSubmit((c) => aoEnviar(c.conteudo))}>
      {citacao && <Citacao comentario={citacao} />}
      <div className="field">
        <label htmlFor="comentario-texto">{rotuloDoCampo}</label>
        <textarea
          id="comentario-texto"
          placeholder={citacao ? 'Escreva sua resposta...' : ''}
          {...register('conteudo')}
        />
        <span className="help">{ajuda}</span>
      </div>
      <AcoesDoModal
        aoCancelar={aoFechar}
        rotulo={rotulo}
        desabilitado={!conteudoValido(watch('conteudo')) || ocupado}
      />
    </Modal>
  );
}

/** Um comentário ou uma resposta, com o selo "Professor" e as ações permitidas ao usuário. */
function Mensagem({
  comentario,
  usuario,
  aoAcionar,
}: {
  comentario: ComentarioDaAula;
  usuario: string;
  aoAcionar: (acao: 'responder' | 'editar' | 'excluir') => void;
}) {
  const nome = nomeDoAutor(comentario);
  function acionar(acao: 'responder' | 'editar' | 'excluir') {
    return (evento: { preventDefault: () => void }) => {
      evento.preventDefault();
      aoAcionar(acao);
    };
  }
  return (
    <div className={`cm ${comentario.professor ? 'prof' : ''}`}>
      <span className={`avatar ${comentario.professor ? 'navy' : ''}`}>{iniciais(nome)}</span>
      <div className="body">
        <div className="head">
          <b className="strong">{nome}</b>
          {comentario.professor && <span className="ce-badge orange">Professor</span>}
          <span className="small muted">{tempoRelativo(comentario.instante)}</span>
          {comentario.editado && <span className="ce-badge">editado</span>}
        </div>
        <p>{comentario.conteudo}</p>
        <div className="acts">
          <a href="#responder" role="button" onClick={acionar('responder')}>
            Responder
          </a>
          {comentario.autor === usuario && (
            <>
              <a href="#editar" role="button" onClick={acionar('editar')}>
                Editar
              </a>
              <a href="#excluir" role="button" onClick={acionar('excluir')}>
                Excluir
              </a>
            </>
          )}
        </div>
      </div>
    </div>
  );
}

function Respostas({
  aula,
  pai,
  usuario,
  aoAcionar,
}: {
  aula: string;
  pai: ComentarioDaAula;
  usuario: string;
  aoAcionar: (acao: 'responder' | 'editar' | 'excluir', comentario: ComentarioDaAula) => void;
}) {
  const respostas = useQuery(consultaRespostas(aula, pai.identificador));
  if (!respostas.data?.length) {
    return null;
  }
  return (
    <div className="replies mt">
      {respostas.data.map((resposta) => (
        <div key={resposta.identificador}>
          <Mensagem
            comentario={resposta}
            usuario={usuario}
            aoAcionar={(acao) => aoAcionar(acao, resposta)}
          />
        </div>
      ))}
    </div>
  );
}

/**
 * Aba "Comentários" da aula (prof-aula.html): a caixa de publicação, os comentários com suas respostas (um único
 * nível) e os modais de responder, editar e excluir. Só o autor edita ou exclui a própria mensagem.
 */
export function DiscussaoDaAula({
  aula,
  titulo,
  usuario,
  nomeDoUsuario,
  comentarios,
  perfil = 'professor',
  variante = 'completa',
  curso,
}: {
  aula: string;
  titulo: string;
  usuario: string;
  nomeDoUsuario: string;
  comentarios: ComentarioDaAula[];
  /** Muda só os textos de apoio: o selo "Professor" é do professor responsável, quem quer que esteja lendo. */
  perfil?: 'professor' | 'servidor';
  /** "resumo" é o card da tela da aula do servidor (aluno-aula.html): título com o total e o link para todos. */
  variante?: 'completa' | 'resumo';
  /** Curso da aula; o link "Ver todos os comentários" da variante "resumo" precisa dele. */
  curso?: string;
}) {
  const resumo = variante === 'resumo';
  const professor = perfil === 'professor';
  const { publicar } = useNotificacoes();
  const [aberto, setAberto] = useState<ModalAberto | null>(null);
  const { register, handleSubmit, watch, reset } = useForm<{ conteudo: string }>({
    defaultValues: { conteudo: '' },
  });
  const texto = watch('conteudo');
  const total = comentarios.reduce((soma, c) => soma + 1 + c.quantidadeRespostas, 0);

  const concluir = async () => {
    await invalidarProfessor();
    setAberto(null);
  };
  const aoFalhar = (erro: unknown) => publicar('erro', mensagemErro(erro));
  const novo = useMutation({
    mutationFn: (conteudo: string) => publicarComentario(aula, usuario, conteudo.trim()),
    onSuccess: async () => {
      reset({ conteudo: '' });
      await concluir();
    },
    onError: aoFalhar,
  });
  const responder = useMutation({
    mutationFn: ({ conteudo, pai }: { conteudo: string; pai: string }) =>
      publicarComentario(aula, usuario, conteudo.trim(), pai),
    onSuccess: concluir,
    onError: aoFalhar,
  });
  const editar = useMutation({
    mutationFn: ({ comentario, conteudo }: { comentario: ComentarioDaAula; conteudo: string }) =>
      editarComentario(comentario, conteudo.trim()),
    onSuccess: concluir,
    onError: aoFalhar,
  });
  const excluir = useMutation({
    mutationFn: (comentario: ComentarioDaAula) => excluirComentario(comentario.identificador),
    onSuccess: concluir,
    onError: aoFalhar,
  });

  return (
    <section id="comentarios" className="ce-col">
      {!resumo && (
        <>
          <h2>Comentários e dúvidas</h2>
          <p className="small muted" style={{ marginTop: -8 }}>
            {professor
              ? 'Suas respostas aparecem com o selo “Professor” e fundo destacado.'
              : 'Tire dúvidas com o professor e com os colegas matriculados no curso.'}
          </p>
        </>
      )}
      <div className="ce-card">
        {resumo ? (
          <div className="ce-row between">
            <h2>{total === 1 ? '1 comentário' : `${total} comentários`}</h2>
            <Link className="ce-btn sec sm" to={`/aluno/cursos/${curso}/aulas/${aula}/comentarios`}>
              Ver todos os comentários
            </Link>
          </div>
        ) : (
          <div className="ce-row between">
            <h2>Dúvidas e comentários ({total})</h2>
            <span className="small muted">Aula {titulo}</span>
          </div>
        )}
        <form
          className="ce-row"
          style={{ alignItems: 'flex-start' }}
          noValidate
          onSubmit={handleSubmit((campos) => novo.mutate(campos.conteudo))}
        >
          <span className={`avatar ${professor ? 'navy' : ''}`}>{iniciais(nomeDoUsuario)}</span>
          <div className="grow ce-col" style={{ gap: 8 }}>
            <div className="field">
              <textarea
                aria-label="Novo comentário"
                placeholder="Escreva um comentário ou dúvida..."
                {...register('conteudo')}
              />
            </div>
            <div className="ce-row between">
              <span className="small muted">
                {texto.trim().length} / {CONTEUDO_MAXIMO} caracteres · não pode ficar em branco
              </span>
              <button
                type="submit"
                className="ce-btn accent sm"
                disabled={!conteudoValido(texto) || novo.isPending}
              >
                Publicar comentário
              </button>
            </div>
          </div>
        </form>
        <div className="ce-col" style={{ gap: 20 }}>
          {comentarios.length === 0 && (
            <p className="muted">Ainda não há comentários nesta aula.</p>
          )}
          {comentarios.map((comentario) => (
            <div key={comentario.identificador}>
              <Mensagem
                comentario={comentario}
                usuario={usuario}
                aoAcionar={(acao) =>
                  setAberto({ tipo: acao, comentario, pai: comentario.identificador } as ModalAberto)
                }
              />
              {comentario.quantidadeRespostas > 0 && (
                <Respostas
                  aula={aula}
                  pai={comentario}
                  usuario={usuario}
                  aoAcionar={(acao, resposta) =>
                    setAberto({
                      tipo: acao,
                      comentario: resposta,
                      pai: comentario.identificador,
                    } as ModalAberto)
                  }
                />
              )}
            </div>
          ))}
        </div>
      </div>
      {aberto?.tipo === 'responder' && (
        <ModalDeTexto
          titulo="Responder comentário"
          rotuloDoCampo="Sua resposta"
          ajuda={`Não pode ficar em branco · até 1.000 caracteres.${professor ? ' Sua resposta será publicada com o selo “Professor”.' : ''}`}
          inicial=""
          rotulo="Publicar resposta"
          citacao={aberto.comentario}
          ocupado={responder.isPending}
          aoEnviar={(conteudo) => responder.mutate({ conteudo, pai: aberto.pai })}
          aoFechar={() => setAberto(null)}
        />
      )}
      {aberto?.tipo === 'editar' && (
        <ModalDeTexto
          titulo="Editar comentário"
          rotuloDoCampo="Seu comentário"
          ajuda="Só você pode editar este comentário. Ao salvar, ele passa a exibir o selo “editado”."
          inicial={aberto.comentario.conteudo}
          rotulo="Salvar alteração"
          ocupado={editar.isPending}
          aoEnviar={(conteudo) => editar.mutate({ comentario: aberto.comentario, conteudo })}
          aoFechar={() => setAberto(null)}
        />
      )}
      {aberto?.tipo === 'excluir' && (
        <Modal
          titulo="Excluir comentário?"
          aoFechar={() => setAberto(null)}
          aoEnviar={() => excluir.mutate(aberto.comentario)}
        >
          <Citacao comentario={aberto.comentario} />
          <p className="muted">Esta ação remove o comentário permanentemente.</p>
          <AcoesDoModal
            aoCancelar={() => setAberto(null)}
            rotulo="Confirmar exclusão"
            perigo
            desabilitado={excluir.isPending}
          />
        </Modal>
      )}
    </section>
  );
}
