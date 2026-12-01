import { useMutation } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { mensagemErro, useNotificacoes } from '../../../d5';
import { salvarModulo, type ModuloProfessor } from '../api/professor-api';
import { invalidarProfessor } from '../hooks/invalidar';
import { AcoesDoModal, Modal } from './Modal';

interface CamposDoModulo {
  titulo: string;
  descricao: string;
}

/**
 * Modais "Novo módulo" e "Editar módulo" (prof-modulos.html). O módulo novo entra na próxima posição do curso, e a
 * ordem não muda depois de criado.
 */
export function ModalDeModulo({
  curso,
  modulo,
  proximaPosicao,
  aoFechar,
}: {
  curso: string;
  modulo: ModuloProfessor | null;
  proximaPosicao: number;
  aoFechar: () => void;
}) {
  const { publicar } = useNotificacoes();
  const { register, handleSubmit, watch } = useForm<CamposDoModulo>({
    defaultValues: { titulo: modulo?.titulo ?? '', descricao: modulo?.descricao ?? '' },
  });
  const salvar = useMutation({
    mutationFn: (campos: CamposDoModulo) =>
      salvarModulo(
        modulo,
        curso,
        { titulo: campos.titulo.trim(), descricao: campos.descricao.trim() },
        proximaPosicao,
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
      titulo={modulo ? 'Editar módulo' : 'Novo módulo'}
      aoFechar={aoFechar}
      aoEnviar={handleSubmit((campos) => salvar.mutate(campos))}
    >
      <div className="field">
        <label htmlFor="modulo-titulo">Título</label>
        <input
          id="modulo-titulo"
          type="text"
          placeholder={modulo ? '' : `Módulo ${proximaPosicao} · …`}
          {...register('titulo')}
        />
      </div>
      <div className="field">
        <label htmlFor="modulo-descricao">Descrição</label>
        <textarea id="modulo-descricao" style={{ minHeight: 96 }} {...register('descricao')} />
      </div>
      {!modulo && (
        <div className="notice blue">
          <b>Ordem automática</b>
          <p>
            O módulo entra na próxima posição do curso (Módulo {proximaPosicao}) e a ordem não pode
            ser alterada depois de criado.
          </p>
        </div>
      )}
      <AcoesDoModal
        aoCancelar={aoFechar}
        rotulo={modulo ? 'Salvar' : 'Criar módulo'}
        desabilitado={!preenchido || salvar.isPending}
      />
    </Modal>
  );
}
