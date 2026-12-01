import { useMutation } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { mensagemErro, useNotificacoes, useAutenticacao } from '../../../d5';
import { salvarCurso, type CursoProfessor, type SituacaoCurso } from '../api/professor-api';
import { invalidarProfessor } from '../hooks/invalidar';
import { AcoesDoModal, Modal } from './Modal';

interface CamposDoCurso {
  titulo: string;
  descricao: string;
  situacao: SituacaoCurso;
}

/** Modais "Novo curso" e "Editar curso" (prof-cursos.html). Sem `curso`, cria; com `curso`, altera. */
export function ModalDeCurso({
  curso,
  aoFechar,
}: {
  curso: CursoProfessor | null;
  aoFechar: () => void;
}) {
  const { usuario } = useAutenticacao();
  const { publicar } = useNotificacoes();
  const { register, handleSubmit, watch } = useForm<CamposDoCurso>({
    defaultValues: {
      titulo: curso?.titulo ?? '',
      descricao: curso?.descricao ?? '',
      situacao: curso?.situacao ?? 'RASCUNHO',
    },
  });
  const salvar = useMutation({
    mutationFn: (campos: CamposDoCurso) =>
      salvarCurso(
        curso,
        {
          titulo: campos.titulo.trim(),
          descricao: campos.descricao.trim(),
          situacao: campos.situacao,
        },
        usuario ?? '',
      ),
    onSuccess: async () => {
      await invalidarProfessor();
      aoFechar();
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });
  const preenchido = watch('titulo').trim() !== '' && watch('descricao').trim() !== '';

  return (
    <Modal
      titulo={curso ? 'Editar curso' : 'Novo curso'}
      aoFechar={aoFechar}
      aoEnviar={handleSubmit((campos) => salvar.mutate(campos))}
    >
      <div className="field">
        <label htmlFor="curso-titulo">Título do curso</label>
        <input
          id="curso-titulo"
          type="text"
          placeholder={curso ? '' : 'Ex.: Gestão de Contratos'}
          {...register('titulo')}
        />
      </div>
      <div className="field">
        <label htmlFor="curso-descricao">Descrição</label>
        <textarea
          id="curso-descricao"
          placeholder={curso ? '' : 'Resumo do que o servidor vai aprender'}
          style={{ minHeight: 96 }}
          {...register('descricao')}
        />
      </div>
      <div className="field">
        <label htmlFor="curso-situacao">Situação</label>
        <select id="curso-situacao" {...register('situacao')}>
          <option value="RASCUNHO">Rascunho</option>
          <option value="PUBLICADO">Publicado</option>
          {curso && <option value="ARQUIVADO">Arquivado</option>}
        </select>
      </div>
      {!curso && <p className="small muted">Todo curso tem um professor responsável: você.</p>}
      <AcoesDoModal
        aoCancelar={aoFechar}
        rotulo={curso ? 'Salvar' : 'Criar curso'}
        desabilitado={!preenchido || salvar.isPending}
      />
    </Modal>
  );
}
