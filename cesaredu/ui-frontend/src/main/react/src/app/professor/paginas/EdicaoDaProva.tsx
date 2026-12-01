import { useMutation, useQuery } from '@tanstack/react-query';
import { Navigate, useNavigate, useParams } from 'react-router';
import { mensagemErro, useNotificacoes } from '../../../d5';
import { Migalhas } from '../../aluno/componentes/Migalhas';
import {
  alterarProva,
  consultaCurso,
  consultaProva,
  consultaProvaDoCurso,
} from '../api/professor-api';
import { estadoDasConsultas } from '../componentes/Estados';
import { FormularioDaProva } from '../componentes/FormularioDaProva';
import { invalidarProfessor } from '../hooks/invalidar';
import { provaDe, rascunhoDe, type ProvaRascunho } from '../modelo/prova';

/** Carrega a prova completa e abre o formulário já preenchido. */
function Edicao({ curso, cursoTitulo, prova }: { curso: string; cursoTitulo: string; prova: string }) {
  const completa = useQuery(consultaProva(prova));
  const navegar = useNavigate();
  const { publicar } = useNotificacoes();
  const salvar = useMutation({
    mutationFn: (rascunho: ProvaRascunho) => alterarProva(prova, provaDe(rascunho, curso, prova)),
    onSuccess: async () => {
      await invalidarProfessor();
      navegar(`/professor/cursos/${curso}/prova`);
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  const estado = estadoDasConsultas([completa], 'Carregando a prova...');
  if (estado) {
    return estado;
  }
  return (
    <FormularioDaProva
      titulo="Editar prova"
      cursoTitulo={cursoTitulo}
      inicial={rascunhoDe(completa.data!)}
      edicao
      salvando={salvar.isPending}
      aoSalvar={(rascunho) => salvar.mutate(rascunho)}
      voltarPara={`/professor/cursos/${curso}/prova`}
    />
  );
}

/** Tela "Editar prova" (prof-prova-editar.html). Sem prova no curso, volta para a tela da prova. */
export function EdicaoDaProva() {
  const { curso = '' } = useParams();
  const dadosDoCurso = useQuery(consultaCurso(curso));
  const prova = useQuery(consultaProvaDoCurso(curso));

  const estado = estadoDasConsultas([dadosDoCurso, prova], 'Carregando a prova...');
  if (estado) {
    return estado;
  }
  if (!prova.data) {
    return <Navigate to={`/professor/cursos/${curso}/prova`} replace />;
  }
  const titulo = dadosDoCurso.data!.titulo;

  return (
    <>
      <Migalhas
        itens={[
          { rotulo: 'Meus cursos', para: '/professor/cursos' },
          { rotulo: titulo, para: `/professor/cursos/${curso}` },
          { rotulo: 'Prova', para: `/professor/cursos/${curso}/prova` },
          { rotulo: 'Editar' },
        ]}
      />
      <Edicao curso={curso} cursoTitulo={titulo} prova={prova.data.identificador} />
    </>
  );
}
