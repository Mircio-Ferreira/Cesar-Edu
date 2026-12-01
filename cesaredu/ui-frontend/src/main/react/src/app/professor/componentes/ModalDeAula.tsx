import { useMutation } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { mensagemErro, useNotificacoes } from '../../../d5';
import { salvarAula, type AulaProfessor } from '../api/professor-api';
import { invalidarProfessor } from '../hooks/invalidar';
import { inteiroPositivo, urlHttp } from '../modelo/formatos';
import { AcoesDoModal, Modal } from './Modal';

interface CamposDaAula {
  titulo: string;
  descricao: string;
  duracao: string;
  conteudo: string;
}

/**
 * Modais "Nova aula" e "Editar aula" (prof-aulas.html e prof-aula.html). A aula nova entra na próxima posição do
 * módulo, e a ordem não muda depois de criada.
 */
export function ModalDeAula({
  modulo,
  aula,
  proximaPosicao,
  rotuloDaPosicao,
  aoFechar,
}: {
  modulo: string;
  aula: AulaProfessor | null;
  proximaPosicao: number;
  /** Rótulo da posição que a aula nova vai ocupar, como "Aula 1.4". */
  rotuloDaPosicao: string;
  aoFechar: () => void;
}) {
  const { publicar } = useNotificacoes();
  const { register, handleSubmit, watch } = useForm<CamposDaAula>({
    defaultValues: {
      titulo: aula?.titulo ?? '',
      descricao: aula?.descricao ?? '',
      duracao: String(aula?.duracaoMinutos ?? 15),
      conteudo: aula?.conteudo ?? '',
    },
  });
  const salvar = useMutation({
    mutationFn: (campos: CamposDaAula) =>
      salvarAula(
        aula,
        modulo,
        {
          titulo: campos.titulo.trim(),
          descricao: campos.descricao.trim(),
          duracaoMinutos: Number(campos.duracao),
          conteudo: campos.conteudo.trim(),
        },
        proximaPosicao,
      ),
    onSuccess: async () => {
      await invalidarProfessor();
      aoFechar();
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });
  const [titulo, descricao, duracao, conteudo] = watch(['titulo', 'descricao', 'duracao', 'conteudo']);
  const valido =
    titulo.trim() !== '' && descricao.trim() !== '' && inteiroPositivo(duracao) && urlHttp(conteudo);
  const campoDoLink = (
    <div className="field">
      <label htmlFor="aula-conteudo">{aula ? 'Link do vídeo' : 'Conteúdo (link do vídeo)'}</label>
      <input
        id="aula-conteudo"
        type="text"
        placeholder={aula ? '' : 'https://'}
        {...register('conteudo')}
      />
    </div>
  );

  return (
    <Modal
      titulo={aula ? 'Editar aula' : 'Nova aula'}
      aoFechar={aoFechar}
      aoEnviar={handleSubmit((campos) => salvar.mutate(campos))}
    >
      <div className="field">
        <label htmlFor="aula-titulo">Título</label>
        <input
          id="aula-titulo"
          type="text"
          placeholder={aula ? '' : 'Título da aula'}
          {...register('titulo')}
        />
      </div>
      <div className="field">
        <label htmlFor="aula-descricao">Descrição</label>
        <textarea id="aula-descricao" style={{ minHeight: 96 }} {...register('descricao')} />
      </div>
      <div className="field">
        <label htmlFor="aula-duracao">Duração (min)</label>
        <input id="aula-duracao" type="text" {...register('duracao')} />
      </div>
      {aula ? (
        campoDoLink
      ) : (
        <>
          <div className="notice blue">
            <b>Ordem automática</b>
            <p>
              A aula entra na próxima posição do módulo ({rotuloDaPosicao}) e a ordem não pode ser
              alterada depois de criada.
            </p>
          </div>
          {campoDoLink}
        </>
      )}
      <AcoesDoModal
        aoCancelar={aoFechar}
        rotulo={aula ? 'Salvar' : 'Criar aula'}
        desabilitado={!valido || salvar.isPending}
      />
    </Modal>
  );
}
