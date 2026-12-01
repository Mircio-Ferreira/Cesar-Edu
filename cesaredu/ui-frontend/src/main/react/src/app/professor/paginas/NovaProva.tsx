import { useMutation, useQuery } from '@tanstack/react-query';
import { useNavigate, useParams } from 'react-router';
import { mensagemErro, useNotificacoes } from '../../../d5';
import { Migalhas } from '../../aluno/componentes/Migalhas';
import { consultaCurso, incluirProva } from '../api/professor-api';
import { estadoDasConsultas } from '../componentes/Estados';
import { FormularioDaProva } from '../componentes/FormularioDaProva';
import { invalidarProfessor } from '../hooks/invalidar';
import { provaDe, rascunhoVazio } from '../modelo/prova';

/** Tela "Criar prova" (prof-prova-nova.html). */
export function NovaProva() {
  const { curso = '' } = useParams();
  const dadosDoCurso = useQuery(consultaCurso(curso));
  const navegar = useNavigate();
  const { publicar } = useNotificacoes();
  const salvar = useMutation({
    mutationFn: (rascunho: Parameters<typeof provaDe>[0]) =>
      incluirProva(provaDe(rascunho, curso, null)),
    onSuccess: async () => {
      await invalidarProfessor();
      navegar(`/professor/cursos/${curso}/prova`);
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  const estado = estadoDasConsultas([dadosDoCurso], 'Carregando o curso...');
  if (estado) {
    return estado;
  }
  const titulo = dadosDoCurso.data!.titulo;
  const voltarPara = `/professor/cursos/${curso}/prova`;

  return (
    <>
      <Migalhas
        itens={[
          { rotulo: 'Meus cursos', para: '/professor/cursos' },
          { rotulo: titulo, para: `/professor/cursos/${curso}` },
          { rotulo: 'Prova', para: voltarPara },
          { rotulo: 'Nova prova' },
        ]}
      />
      <FormularioDaProva
        titulo="Criar prova"
        cursoTitulo={titulo}
        inicial={rascunhoVazio()}
        edicao={false}
        salvando={salvar.isPending}
        aoSalvar={(rascunho) => salvar.mutate(rascunho)}
        voltarPara={voltarPara}
      />
    </>
  );
}
