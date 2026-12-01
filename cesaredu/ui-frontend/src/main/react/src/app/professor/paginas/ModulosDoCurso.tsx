import { useMutation, useQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { Link, useParams } from 'react-router';
import { mensagemErro, useNotificacoes } from '../../../d5';
import { Migalhas } from '../../aluno/componentes/Migalhas';
import {
  consultaCurso,
  consultaModulos,
  consultaProvaDoCurso,
  excluirModulo,
  type ModuloProfessor,
} from '../api/professor-api';
import { CabecalhoDaPagina } from '../componentes/CabecalhoDaPagina';
import { estadoDasConsultas } from '../componentes/Estados';
import { ModalDeConfirmacao, ModalDeAviso } from '../componentes/Modal';
import { ModalDeModulo } from '../componentes/ModalDeModulo';
import { invalidarProfessor } from '../hooks/invalidar';
import { contar, formatarDuracao } from '../modelo/formatos';

const SITUACAO_NO_TEXTO = {
  PUBLICADO: 'Curso publicado',
  RASCUNHO: 'Curso em rascunho',
  ARQUIVADO: 'Curso arquivado',
} as const;

function Kpi({ rotulo, valor }: { rotulo: string; valor: string | number }) {
  return (
    <div className="ce-card kpi">
      <span className="small muted">{rotulo}</span>
      <span className="v">{valor}</span>
    </div>
  );
}

/** Tela de módulos do curso (prof-modulos.html): indicadores, módulos em ordem e o card da prova. */
export function ModulosDoCurso() {
  const { curso = '' } = useParams();
  const dadosDoCurso = useQuery(consultaCurso(curso));
  const modulos = useQuery(consultaModulos(curso));
  const prova = useQuery(consultaProvaDoCurso(curso));
  const { publicar } = useNotificacoes();
  const [criando, setCriando] = useState(false);
  const [editando, setEditando] = useState<ModuloProfessor | null>(null);
  const [excluindo, setExcluindo] = useState<ModuloProfessor | null>(null);
  const [comAulas, setComAulas] = useState(false);
  const excluir = useMutation({
    mutationFn: (modulo: ModuloProfessor) => excluirModulo(modulo.identificador),
    onSuccess: async () => {
      await invalidarProfessor();
      setExcluindo(null);
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  const estado = estadoDasConsultas([dadosDoCurso, modulos, prova], 'Carregando o curso...');
  if (estado) {
    return estado;
  }
  const dados = dadosDoCurso.data!;
  const lista = modulos.data!;
  const provaDoCurso = prova.data;
  // A maior posição mais 1: excluir um módulo do meio não pode repetir uma posição que ainda existe.
  const proximaPosicao = Math.max(0, ...lista.map((modulo) => modulo.posicao)) + 1;

  function pedirExclusao(modulo: ModuloProfessor) {
    // Módulo com aulas não é excluído (GABRIEL-F2 RN4): a tela só avisa, como o protótipo.
    if (modulo.quantidadeAulas > 0) {
      setComAulas(true);
    } else {
      setExcluindo(modulo);
    }
  }

  return (
    <>
      <Migalhas
        itens={[{ rotulo: 'Meus cursos', para: '/professor/cursos' }, { rotulo: dados.titulo }]}
      />
      <CabecalhoDaPagina
        titulo={dados.titulo}
        texto={`${SITUACAO_NO_TEXTO[dados.situacao]} · escolha um módulo para ver as aulas ou gerencie a prova do curso.`}
        acoes={
          <>
            <Link className="ce-btn sec" to="/professor/cursos">
              ← Meus cursos
            </Link>
            <button type="button" className="ce-btn accent" onClick={() => setCriando(true)}>
              + Novo módulo
            </button>
          </>
        }
      />
      <div className="grid4">
        <Kpi rotulo="Módulos" valor={dados.quantidadeModulos} />
        <Kpi rotulo="Aulas" valor={dados.quantidadeAulas} />
        <Kpi rotulo="Carga horária (soma das aulas)" valor={formatarDuracao(dados.duracaoMinutos)} />
        <Kpi
          rotulo="Alunos matriculados"
          valor={dados.quantidadeAlunos === 0 ? '—' : dados.quantidadeAlunos}
        />
      </div>
      <div>
        <h2>Módulos</h2>
        <p className="small muted">
          Os módulos seguem a ordem em que foram criados, e essa ordem é a que o aluno enxerga.
        </p>
      </div>
      <div className="ce-col">
        {lista.length === 0 && <p className="muted">Este curso ainda não tem módulos.</p>}
        {lista.map((modulo) => (
          <div
            key={modulo.identificador}
            className="ce-card"
            style={{ flexDirection: 'row', alignItems: 'center', gap: 16 }}
          >
            <span className="avatar lg navy">{modulo.posicao}</span>
            <div className="grow">
              <h3>
                Módulo {modulo.posicao} · {modulo.titulo}
              </h3>
              <span className="small muted">
                {contar(modulo.quantidadeAulas, 'aula', 'aulas')} ·{' '}
                {formatarDuracao(modulo.duracaoMinutos)}
              </span>
            </div>
            <button type="button" className="ce-btn sec sm" onClick={() => setEditando(modulo)}>
              Editar
            </button>
            <button
              type="button"
              className="ce-btn sec sm"
              title="Módulos com aulas não podem ser excluídos"
              onClick={() => pedirExclusao(modulo)}
            >
              Excluir
            </button>
            <Link
              className="ce-btn"
              to={`/professor/cursos/${curso}/modulos/${modulo.identificador}`}
            >
              Abrir módulo
            </Link>
          </div>
        ))}
      </div>
      <div
        className="ce-card"
        style={{ flexDirection: 'row', alignItems: 'center', gap: 16 }}
      >
        <div className="grow">
          <div className="ce-row" style={{ gap: 10 }}>
            <h2>Prova do curso</h2>
            <span className={`ce-badge ${provaDoCurso ? 'green' : ''}`}>
              {provaDoCurso ? 'Cadastrada' : 'Não criada'}
            </span>
          </div>
          <span className="small muted">
            {provaDoCurso
              ? `${contar(provaDoCurso.quantidadeQuestoes, 'questão', 'questões')} · nota de corte de ${provaDoCurso.notaCorte}% · cada curso tem uma única prova`
              : 'Este curso ainda não tem prova · cada curso tem uma única prova'}
          </span>
        </div>
        <Link
          className={provaDoCurso ? 'ce-btn sec' : 'ce-btn accent'}
          to={`/professor/cursos/${curso}/prova`}
        >
          {provaDoCurso ? 'Ver prova' : 'Criar prova'}
        </Link>
      </div>
      {criando && (
        <ModalDeModulo
          curso={curso}
          modulo={null}
          proximaPosicao={proximaPosicao}
          aoFechar={() => setCriando(false)}
        />
      )}
      {editando && (
        <ModalDeModulo
          curso={curso}
          modulo={editando}
          proximaPosicao={editando.posicao}
          aoFechar={() => setEditando(null)}
        />
      )}
      {excluindo && (
        <ModalDeConfirmacao
          titulo="Excluir módulo?"
          texto="O módulo não tem aulas e será removido definitivamente."
          rotulo="Excluir módulo"
          ocupado={excluir.isPending}
          aoConfirmar={() => excluir.mutate(excluindo)}
          aoFechar={() => setExcluindo(null)}
        />
      )}
      {comAulas && (
        <ModalDeAviso
          titulo="Não é possível excluir"
          texto="Este módulo possui aulas. Trate as aulas antes de excluí-lo."
          aoFechar={() => setComAulas(false)}
        />
      )}
    </>
  );
}
