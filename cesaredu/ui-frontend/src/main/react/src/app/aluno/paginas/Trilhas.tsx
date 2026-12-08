import { useState } from 'react';
import { useNavigate } from 'react-router';
import type { CursoDisponivelProjecao } from '../../aprendizagem/aprendizagem-api';
import { BarraDeProgresso } from '../componentes/BarraDeProgresso';
import { CartaoDeCurso } from '../componentes/CartaoDeCurso';
import { CartaoDeCursoDisponivel } from '../componentes/CartaoDeCursoDisponivel';
import { Carregando, ErroDaConsulta } from '../componentes/Estados';
import { ModalIniciarCurso } from '../componentes/ModalIniciarCurso';
import { MuralDeAvisos, useUltimosAvisos } from '../componentes/MuralDeAvisos';
import { OutrasTrilhas } from '../componentes/OutrasTrilhas';
import { useCursosDisponiveis } from '../hooks/useCursosDisponiveis';
import { useMatricular } from '../hooks/useMatricular';
import { useMeusCursos } from '../hooks/useMeusCursos';
import { useSequenciaDeEstudo } from '../hooks/useSequenciaDeEstudo';

/**
 * Tela "Trilhas" do protótipo (aluno-trilha.html), com o que o backend entrega: o progresso nos meus cursos, a
 * sequência de dias de estudo, os cursos em andamento ou concluídos e os cursos que o aluno pode iniciar.
 */
export function Trilhas() {
  const meusCursos = useMeusCursos();
  const disponiveis = useCursosDisponiveis();
  const sequencia = useSequenciaDeEstudo();
  const ultimos = useUltimosAvisos();
  const matricular = useMatricular();
  const navegar = useNavigate();
  const [escolhido, setEscolhido] = useState<CursoDisponivelProjecao | null>(null);

  function fechar() {
    matricular.reset();
    setEscolhido(null);
  }

  function confirmar(curso: CursoDisponivelProjecao) {
    matricular.mutate(curso.curso, {
      onSuccess: () => {
        setEscolhido(null);
        navegar(`/aluno/cursos/${curso.curso}`);
      },
    });
  }

  const matriculas = meusCursos.data ?? [];
  const concluidos = matriculas.filter((m) => m.situacao === 'CONCLUIDA').length;
  const emAndamento = matriculas.filter(
    (m) => m.situacao === 'ATIVA' && m.percentualConclusao > 0,
  ).length;
  const media =
    matriculas.length === 0
      ? 0
      : Math.floor(
          matriculas.reduce((soma, m) => soma + m.percentualConclusao, 0) / matriculas.length,
        );
  const dias = sequencia.data?.dias ?? 0;

  return (
    <>
      <div className="page-head">
        <div>
          <h1>Trilhas</h1>
          <p>Acompanhe seus cursos e comece novos.</p>
        </div>
      </div>

      {(ultimos.length > 0 || (meusCursos.isSuccess && matriculas.length > 0)) && (
        <div
          className="grid3"
          style={{
            gridTemplateColumns: ultimos.length > 0 && matriculas.length > 0 ? '1fr 2fr' : '1fr',
            alignItems: 'stretch',
          }}
        >
          {ultimos.length > 0 && <MuralDeAvisos ultimos={ultimos} />}
          {meusCursos.isSuccess && matriculas.length > 0 && (
            <div className="ce-card">
              <div className="ce-row between">
                <div>
                  <span className="ce-badge navy">Seu progresso</span>
                  <h2 style={{ marginTop: 8 }}>Meus cursos</h2>
                  <span className="small muted">
                    {concluidos} de {matriculas.length}{' '}
                    {matriculas.length === 1 ? 'curso concluído' : 'cursos concluídos'} ·{' '}
                    {emAndamento} em andamento
                  </span>
                </div>
                <b style={{ fontSize: 28 }}>{media}%</b>
              </div>
              <BarraDeProgresso
                percentual={media}
                grande
                rotulo="Progresso médio nos meus cursos"
              />
              <span className="small muted">
                Sequência de estudo: <b>{dias}</b> {dias === 1 ? 'dia' : 'dias'} seguidos concluindo
                ao menos uma aula.
              </span>
            </div>
          )}
        </div>
      )}

      <div>
        <h2>Meus cursos</h2>
      </div>
      {meusCursos.isPending && <Carregando texto="Carregando seus cursos..." />}
      {meusCursos.isError && <ErroDaConsulta erro={meusCursos.error} />}
      {meusCursos.isSuccess && matriculas.length === 0 && (
        <p className="muted">Você ainda não iniciou nenhum curso.</p>
      )}
      {matriculas.length > 0 && (
        <div className="grid2" style={{ gridTemplateColumns: 'repeat(2,1fr)' }}>
          {matriculas.map((matricula) => (
            <CartaoDeCurso key={matricula.identificador} matricula={matricula} />
          ))}
        </div>
      )}

      <div>
        <h2>Cursos disponíveis</h2>
        <p className="muted">Cursos publicados que você ainda não iniciou.</p>
      </div>
      {disponiveis.isPending && <Carregando texto="Carregando os cursos disponíveis..." />}
      {disponiveis.isError && <ErroDaConsulta erro={disponiveis.error} />}
      {disponiveis.isSuccess && disponiveis.data.length === 0 && (
        <p className="muted">Não há outros cursos disponíveis no momento.</p>
      )}
      {disponiveis.isSuccess && disponiveis.data.length > 0 && (
        <div className="grid2" style={{ gridTemplateColumns: 'repeat(2,1fr)' }}>
          {disponiveis.data.map((curso) => (
            <CartaoDeCursoDisponivel key={curso.curso} curso={curso} aoAbrir={setEscolhido} />
          ))}
        </div>
      )}

      <OutrasTrilhas />

      <ModalIniciarCurso
        curso={escolhido}
        pendente={matricular.isPending}
        erro={matricular.error}
        aoConfirmar={confirmar}
        aoFechar={fechar}
      />
    </>
  );
}
