import { useMutation, useQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { Link, useParams } from 'react-router';
import { mensagemErro, useNotificacoes } from '../../../d5';
import { Migalhas } from '../../aluno/componentes/Migalhas';
import {
  consultaAulas,
  consultaCurso,
  consultaModulos,
  removerAula,
  type AulaProfessor,
} from '../api/professor-api';
import { CabecalhoDaPagina } from '../componentes/CabecalhoDaPagina';
import { estadoDasConsultas } from '../componentes/Estados';
import { ModalDeConfirmacao } from '../componentes/Modal';
import { ModalDeAula } from '../componentes/ModalDeAula';
import { invalidarProfessor } from '../hooks/invalidar';
import { formatarDuracao } from '../modelo/formatos';

/** Tela de aulas do módulo (prof-aulas.html): as aulas ativas, com criação, edição e exclusão. */
export function AulasDoModulo() {
  const { curso = '', modulo = '' } = useParams();
  const dadosDoCurso = useQuery(consultaCurso(curso));
  const modulos = useQuery(consultaModulos(curso));
  const aulas = useQuery(consultaAulas(modulo));
  const { publicar } = useNotificacoes();
  const [criando, setCriando] = useState(false);
  const [editando, setEditando] = useState<AulaProfessor | null>(null);
  const [excluindo, setExcluindo] = useState<AulaProfessor | null>(null);
  const excluir = useMutation({
    mutationFn: (aula: AulaProfessor) => removerAula(aula.identificador),
    onSuccess: async () => {
      await invalidarProfessor();
      setExcluindo(null);
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  const estado = estadoDasConsultas([dadosDoCurso, modulos, aulas], 'Carregando o módulo...');
  if (estado) {
    return estado;
  }
  const atual = modulos.data!.find((item) => String(item.identificador) === modulo);
  if (!atual) {
    return (
      <div className="notice red" role="alert">
        <b>Módulo não encontrado.</b>
      </div>
    );
  }
  const lista = aulas.data!;
  // A maior posição mais 1: excluir uma aula do meio não pode repetir uma posição que ainda existe.
  const proximaPosicao = Math.max(0, ...lista.map((aula) => aula.posicao)) + 1;

  return (
    <>
      <Migalhas
        itens={[
          { rotulo: 'Meus cursos', para: '/professor/cursos' },
          { rotulo: dadosDoCurso.data!.titulo, para: `/professor/cursos/${curso}` },
          { rotulo: `Módulo ${atual.posicao}` },
        ]}
      />
      <CabecalhoDaPagina
        titulo={`Módulo ${atual.posicao} · ${atual.titulo}`}
        texto={`${dadosDoCurso.data!.titulo} · cada aula reúne materiais e comentários dos alunos.`}
        acoes={
          <>
            <Link className="ce-btn sec" to={`/professor/cursos/${curso}`}>
              ← Módulos
            </Link>
            <button type="button" className="ce-btn accent" onClick={() => setCriando(true)}>
              + Nova aula
            </button>
          </>
        }
      />
      <div className="ce-col">
        {lista.length === 0 && <p className="muted">Este módulo ainda não tem aulas.</p>}
        {lista.map((aula) => (
          <div
            key={aula.identificador}
            className="ce-card"
            style={{ flexDirection: 'row', alignItems: 'center', gap: 16 }}
          >
            <span className="avatar lg">
              {atual.posicao}.{aula.posicao}
            </span>
            <div className="grow">
              <h3>{aula.titulo}</h3>
              <span className="small muted">{formatarDuracao(aula.duracaoMinutos)}</span>
            </div>
            <button type="button" className="ce-btn sec sm" onClick={() => setEditando(aula)}>
              Editar
            </button>
            <button
              type="button"
              className="ce-btn sm"
              style={{ background: 'var(--vermelho-claro)', color: 'var(--vermelho)' }}
              onClick={() => setExcluindo(aula)}
            >
              Excluir
            </button>
            <Link
              className="ce-btn"
              to={`/professor/cursos/${curso}/modulos/${modulo}/aulas/${aula.identificador}`}
            >
              Abrir aula
            </Link>
          </div>
        ))}
      </div>
      <div className="notice">
        <b>Sobre exclusão</b>
        <p>
          Ao excluir uma aula, os materiais e os comentários dela também são removidos. A ação não
          pode ser desfeita.
        </p>
      </div>
      {criando && (
        <ModalDeAula
          modulo={modulo}
          aula={null}
          proximaPosicao={proximaPosicao}
          rotuloDaPosicao={`Aula ${atual.posicao}.${proximaPosicao}`}
          aoFechar={() => setCriando(false)}
        />
      )}
      {editando && (
        <ModalDeAula
          modulo={modulo}
          aula={editando}
          proximaPosicao={editando.posicao}
          rotuloDaPosicao=""
          aoFechar={() => setEditando(null)}
        />
      )}
      {excluindo && (
        <ModalDeConfirmacao
          titulo="Excluir aula?"
          texto="A aula, os materiais e os comentários dela serão removidos definitivamente. Essa ação não pode ser desfeita."
          rotulo="Excluir aula"
          ocupado={excluir.isPending}
          aoConfirmar={() => excluir.mutate(excluindo)}
          aoFechar={() => setExcluindo(null)}
        />
      )}
    </>
  );
}
