import { useMutation, useQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router';
import { consultaAutenticacao, mensagemErro, useNotificacoes } from '../../../d5';
import { Migalhas } from '../../aluno/componentes/Migalhas';
import {
  consultaAulas,
  consultaComentarios,
  consultaCurso,
  consultaMateriais,
  consultaModulos,
  removerAula,
} from '../api/professor-api';
import { CabecalhoDaPagina } from '../componentes/CabecalhoDaPagina';
import { DiscussaoDaAula } from '../componentes/DiscussaoDaAula';
import { estadoDasConsultas } from '../componentes/Estados';
import { MateriaisDaAula } from '../componentes/MateriaisDaAula';
import { ModalDeConfirmacao } from '../componentes/Modal';
import { ModalDeAula } from '../componentes/ModalDeAula';
import { invalidarProfessor } from '../hooks/invalidar';
import { formatarDuracao } from '../modelo/formatos';

/** Tela da aula (prof-aula.html): o vídeo, os detalhes, os materiais e os comentários dos alunos. */
export function AulaDoProfessor() {
  const { curso = '', modulo = '', aula = '' } = useParams();
  const navegar = useNavigate();
  const { publicar } = useNotificacoes();
  const autenticacao = useQuery(consultaAutenticacao);
  const dadosDoCurso = useQuery(consultaCurso(curso));
  const modulos = useQuery(consultaModulos(curso));
  const aulas = useQuery(consultaAulas(modulo));
  const materiais = useQuery(consultaMateriais(aula));
  const comentarios = useQuery(consultaComentarios(aula));
  const [editando, setEditando] = useState(false);
  const [excluindo, setExcluindo] = useState(false);
  const excluir = useMutation({
    mutationFn: () => removerAula(Number(aula)),
    onSuccess: async () => {
      await invalidarProfessor();
      navegar(`/professor/cursos/${curso}/modulos/${modulo}`);
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  const estado = estadoDasConsultas(
    [dadosDoCurso, modulos, aulas, materiais, comentarios],
    'Carregando a aula...',
  );
  if (estado) {
    return estado;
  }
  const doModulo = modulos.data!.find((item) => String(item.identificador) === modulo);
  const atual = aulas.data!.find((item) => String(item.identificador) === aula);
  if (!doModulo || !atual) {
    return (
      <div className="notice red" role="alert">
        <b>Aula não encontrada.</b>
      </div>
    );
  }
  const rotulo = `${doModulo.posicao}.${atual.posicao}`;
  const usuario = autenticacao.data?.usuario ?? '';
  const totalDeComentarios = comentarios.data!.reduce((s, c) => s + 1 + c.quantidadeRespostas, 0);
  const voltar = `/professor/cursos/${curso}/modulos/${modulo}`;

  return (
    <>
      <Migalhas
        itens={[
          { rotulo: 'Meus cursos', para: '/professor/cursos' },
          { rotulo: dadosDoCurso.data!.titulo, para: `/professor/cursos/${curso}` },
          { rotulo: `Módulo ${doModulo.posicao} · ${doModulo.titulo}`, para: voltar },
          { rotulo: `Aula ${rotulo}` },
        ]}
      />
      <CabecalhoDaPagina
        titulo={`${rotulo} ${atual.titulo}`}
        texto={`${dadosDoCurso.data!.titulo} · Módulo ${doModulo.posicao} · ${formatarDuracao(atual.duracaoMinutos)}`}
        acoes={
          <Link className="ce-btn sec" to={voltar}>
            ← Aulas do módulo
          </Link>
        }
      />
      <div className="grid2" style={{ gridTemplateColumns: '1fr 340px', alignItems: 'start' }}>
        <div className="video">
          <div className="play" />
          <div className="ctrl">
            <span>00:00</span>
            <div className="ce-progress">
              <i style={{ width: '0%' }} />
            </div>
            <span>{String(atual.duracaoMinutos).padStart(2, '0')}:00</span>
          </div>
        </div>
        <div className="ce-card">
          <h2>Detalhes da aula</h2>
          <div className="ce-col" style={{ gap: 10 }}>
            <div>
              <div className="small muted">Link do vídeo</div>
              <b className="strong" style={{ wordBreak: 'break-all' }}>
                {atual.conteudo}
              </b>
            </div>
            <div className="ce-row between">
              <span className="muted">Duração</span>
              <b className="strong">{formatarDuracao(atual.duracaoMinutos)}</b>
            </div>
            <div className="ce-row between">
              <span className="muted">Posição no módulo</span>
              <b className="strong">{atual.posicao}</b>
            </div>
          </div>
          <div className="ce-col" style={{ gap: 10 }}>
            <button type="button" className="ce-btn block" onClick={() => setEditando(true)}>
              Editar aula
            </button>
            <button
              type="button"
              className="ce-btn block"
              style={{ background: 'var(--vermelho-claro)', color: 'var(--vermelho)' }}
              onClick={() => setExcluindo(true)}
            >
              Excluir aula
            </button>
          </div>
        </div>
      </div>
      <div className="ce-row wrap" style={{ gap: 10 }}>
        <a className="chip on" href="#materiais">
          Materiais ({materiais.data!.length})
        </a>
        <a className="chip" href="#comentarios">
          Comentários ({totalDeComentarios})
        </a>
      </div>
      <MateriaisDaAula aula={aula} materiais={materiais.data!} />
      <DiscussaoDaAula
        aula={aula}
        titulo={`${rotulo} · ${atual.titulo}`}
        usuario={usuario}
        nomeDoUsuario={autenticacao.data?.nome ?? usuario}
        comentarios={comentarios.data!}
      />
      {editando && (
        <ModalDeAula
          modulo={modulo}
          aula={atual}
          proximaPosicao={atual.posicao}
          rotuloDaPosicao=""
          aoFechar={() => setEditando(false)}
        />
      )}
      {excluindo && (
        <ModalDeConfirmacao
          titulo="Excluir aula?"
          texto="A aula, os materiais e os comentários dela serão removidos definitivamente. Essa ação não pode ser desfeita."
          rotulo="Excluir aula"
          ocupado={excluir.isPending}
          aoConfirmar={() => excluir.mutate()}
          aoFechar={() => setExcluindo(false)}
        />
      )}
    </>
  );
}
