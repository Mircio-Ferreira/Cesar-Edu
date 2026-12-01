import { useMutation, useQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { Link } from 'react-router';
import { mensagemErro, useNotificacoes } from '../../../d5';
import { consultaMeusCursos, removerCurso, type CursoProfessor } from '../api/professor-api';
import { CabecalhoDaPagina } from '../componentes/CabecalhoDaPagina';
import { estadoDasConsultas } from '../componentes/Estados';
import { ModalDeConfirmacao } from '../componentes/Modal';
import { ModalDeCurso } from '../componentes/ModalDeCurso';
import { invalidarProfessor } from '../hooks/invalidar';
import { contar } from '../modelo/formatos';

const SELO: Record<CursoProfessor['situacao'], { classe: string; rotulo: string }> = {
  PUBLICADO: { classe: 'green', rotulo: 'Publicado' },
  RASCUNHO: { classe: 'yellow', rotulo: 'Rascunho' },
  ARQUIVADO: { classe: '', rotulo: 'Arquivado' },
};

function textoDeAlunos(curso: CursoProfessor): string {
  if (curso.quantidadeAlunos === 0) {
    return '—';
  }
  const alunos = contar(curso.quantidadeAlunos, 'aluno', 'alunos');
  return curso.situacao === 'ARQUIVADO' ? `${alunos} · com histórico` : alunos;
}

/** Tela "Meus cursos" (prof-cursos.html): os cursos do professor, com criação, edição e arquivamento. */
export function MeusCursos() {
  const cursos = useQuery(consultaMeusCursos);
  const { publicar } = useNotificacoes();
  const [novo, setNovo] = useState(false);
  const [editando, setEditando] = useState<CursoProfessor | null>(null);
  const [arquivando, setArquivando] = useState<CursoProfessor | null>(null);
  const arquivar = useMutation({
    mutationFn: (curso: CursoProfessor) => removerCurso(curso.identificador),
    onSuccess: async () => {
      await invalidarProfessor();
      setArquivando(null);
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  const estado = estadoDasConsultas([cursos], 'Carregando seus cursos...');
  if (estado) {
    return estado;
  }

  return (
    <>
      <CabecalhoDaPagina
        titulo="Meus cursos"
        texto="Você é o professor responsável por estes cursos. Abra um curso para gerenciar módulos, aulas, materiais, comentários e prova."
        acoes={
          <button type="button" className="ce-btn accent" onClick={() => setNovo(true)}>
            + Novo curso
          </button>
        }
      />
      <div className="ce-card flat">
        <table className="t">
          <thead>
            <tr>
              <th>Curso</th>
              <th>Situação</th>
              <th>Alunos</th>
              <th />
            </tr>
          </thead>
          <tbody>
            {cursos.data!.map((curso) => {
              const selo = SELO[curso.situacao];
              return (
                <tr key={curso.identificador}>
                  <td>
                    <b className="strong">{curso.titulo}</b>
                    <br />
                    <span className="small muted">
                      {contar(curso.quantidadeModulos, 'módulo', 'módulos')} ·{' '}
                      {contar(curso.quantidadeAulas, 'aula', 'aulas')}
                    </span>
                  </td>
                  <td>
                    <span className={`ce-badge ${selo.classe}`}>{selo.rotulo}</span>
                  </td>
                  <td className="muted">{textoDeAlunos(curso)}</td>
                  <td>
                    <div className="ce-row end" style={{ gap: 8 }}>
                      <Link className="ce-btn sm" to={`/professor/cursos/${curso.identificador}`}>
                        Abrir curso
                      </Link>
                      <button
                        type="button"
                        className="ce-btn sec sm"
                        onClick={() => setEditando(curso)}
                      >
                        Editar
                      </button>
                      {curso.situacao !== 'ARQUIVADO' && (
                        <button
                          type="button"
                          className="ce-btn sm"
                          style={{ background: 'var(--vermelho-claro)', color: 'var(--vermelho)' }}
                          onClick={() => setArquivando(curso)}
                        >
                          Arquivar
                        </button>
                      )}
                    </div>
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
        {cursos.data!.length === 0 && (
          <p className="muted" style={{ padding: 24 }}>
            Você ainda não tem cursos. Crie o primeiro em “+ Novo curso”.
          </p>
        )}
      </div>
      {novo && <ModalDeCurso curso={null} aoFechar={() => setNovo(false)} />}
      {editando && <ModalDeCurso curso={editando} aoFechar={() => setEditando(null)} />}
      {arquivando && (
        <ModalDeConfirmacao
          titulo="Arquivar curso?"
          texto="Cursos com matrículas, progresso ou certificados não são excluídos: são arquivados e preservam o histórico dos alunos."
          rotulo="Arquivar curso"
          ocupado={arquivar.isPending}
          aoConfirmar={() => arquivar.mutate(arquivando)}
          aoFechar={() => setArquivando(null)}
        />
      )}
    </>
  );
}
