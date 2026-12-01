import { useQuery } from '@tanstack/react-query';
import { Link, useParams } from 'react-router';
import { consultaAutenticacao } from '../../../d5';
import { consultaComentarios } from '../../professor/api/professor-api';
import { DiscussaoDaAula } from '../../professor/componentes/DiscussaoDaAula';
import { Carregando, ErroDaConsulta } from '../componentes/Estados';
import { Migalhas } from '../componentes/Migalhas';
import { useAulasDoCurso } from '../hooks/useAulasDoCurso';
import { useMatriculaDoCurso } from '../hooks/useMatriculaDoCurso';

/** Tela "Comentários da aula" (aluno-comentarios.html): dúvidas e comentários com o professor e os colegas. */
export function ComentariosDaAula() {
  const { curso = '', aula: identificador = '' } = useParams();
  const { matricula } = useMatriculaDoCurso(curso);
  const aulas = useAulasDoCurso(curso);
  const comentarios = useQuery(consultaComentarios(identificador));
  const autenticacao = useQuery(consultaAutenticacao);

  if (aulas.isPending || comentarios.isPending) {
    return <Carregando texto="Carregando os comentários..." />;
  }
  if (aulas.isError || comentarios.isError) {
    return <ErroDaConsulta erro={aulas.error ?? comentarios.error} />;
  }
  const atual = aulas.data.aulas.find((item) => item.aula === identificador);
  if (!atual) {
    return (
      <>
        <div className="notice red" role="alert">
          <b>Aula não encontrada neste curso.</b>
        </div>
        <Link className="ce-btn sec" to={`/aluno/cursos/${curso}`}>
          Voltar ao curso
        </Link>
      </>
    );
  }
  const usuario = autenticacao.data?.usuario ?? '';
  const voltar = `/aluno/cursos/${curso}/aulas/${identificador}`;

  return (
    <>
      <Migalhas
        itens={[
          { rotulo: 'Trilhas', para: '/aluno/trilhas' },
          { rotulo: matricula?.cursoTitulo ?? 'Curso', para: `/aluno/cursos/${curso}` },
          { rotulo: `Aula ${atual.numero}`, para: voltar },
          { rotulo: 'Comentários' },
        ]}
      />
      <div className="page-head">
        <div>
          <h1>Comentários da aula</h1>
          <p>Tire dúvidas com o professor e com os colegas matriculados no curso.</p>
        </div>
        <div className="ce-row">
          <Link className="ce-btn sec" to={voltar}>
            ← Voltar para a aula
          </Link>
        </div>
      </div>
      <DiscussaoDaAula
        aula={identificador}
        titulo={`${atual.numero} ${atual.aulaTitulo}`}
        usuario={usuario}
        nomeDoUsuario={autenticacao.data?.nome ?? usuario}
        comentarios={comentarios.data}
        perfil="servidor"
      />
    </>
  );
}
