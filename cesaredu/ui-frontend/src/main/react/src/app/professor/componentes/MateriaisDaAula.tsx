import { useMutation } from '@tanstack/react-query';
import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { mensagemErro, useNotificacoes } from '../../../d5';
import {
  enviarArquivo,
  excluirMaterial,
  salvarMaterial,
  type MaterialProfessor,
  type TipoMaterial,
} from '../api/professor-api';
import { invalidarProfessor } from '../hooks/invalidar';
import { detalheDoMaterial, extensaoDoMaterial, urlHttp } from '../modelo/formatos';
import { ModalDeConfirmacao } from './Modal';

interface CamposDoMaterial {
  tipo: TipoMaterial;
  titulo: string;
  descricao: string;
  referencia: string;
  arquivo: FileList | null;
}

/** Formulário "Adicionar material" do protótipo; com `material`, vira a edição dele. */
function FormularioDeMaterial({
  aula,
  material,
  aoConcluir,
}: {
  aula: string;
  material: MaterialProfessor | null;
  aoConcluir: () => void;
}) {
  const { publicar } = useNotificacoes();
  const { register, handleSubmit, watch, reset } = useForm<CamposDoMaterial>({
    defaultValues: {
      tipo: material?.tipo ?? 'ARQUIVO',
      titulo: material?.titulo ?? '',
      descricao: material?.descricao ?? '',
      referencia: material && material.tipo !== 'ARQUIVO' ? material.referencia : '',
      arquivo: null,
    },
  });
  const salvar = useMutation({
    mutationFn: async (campos: CamposDoMaterial) => {
      let referencia = campos.referencia.trim();
      if (campos.tipo === 'ARQUIVO') {
        const arquivo = campos.arquivo?.[0];
        // Na edição de um arquivo, sem escolher outro, o material mantém o arquivo que já tem.
        referencia = arquivo
          ? await enviarArquivo(aula, arquivo)
          : (material?.referencia ?? referencia);
      }
      await salvarMaterial(material, aula, {
        tipo: campos.tipo,
        titulo: campos.titulo.trim(),
        descricao: campos.descricao.trim(),
        referencia,
      });
    },
    onSuccess: async () => {
      await invalidarProfessor();
      reset({ tipo: 'ARQUIVO', titulo: '', descricao: '', referencia: '', arquivo: null });
      aoConcluir();
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });
  const [tipo, titulo, descricao, referencia, arquivo] = watch([
    'tipo',
    'titulo',
    'descricao',
    'referencia',
    'arquivo',
  ]);
  const temArquivo = (arquivo?.length ?? 0) > 0 || material?.tipo === 'ARQUIVO';
  const valido =
    titulo.trim() !== '' && descricao.trim() !== '' && (tipo === 'ARQUIVO' ? temArquivo : urlHttp(referencia));

  return (
    <form
      className="ce-card"
      noValidate
      onSubmit={handleSubmit((campos) => salvar.mutate(campos))}
    >
      <h2>{material ? 'Editar material' : 'Adicionar material'}</h2>
      <div className="field">
        <label htmlFor="material-tipo">Tipo</label>
        <select id="material-tipo" {...register('tipo')}>
          <option value="ARQUIVO">Arquivo (PDF, DOC, PPT)</option>
          <option value="LINK_EXTERNO">Link externo</option>
          <option value="VIDEO_COMPLEMENTAR">Vídeo complementar</option>
        </select>
      </div>
      <div className="field">
        <label htmlFor="material-titulo">Título</label>
        <input
          id="material-titulo"
          type="text"
          placeholder="Ex.: Guia de atendimento"
          {...register('titulo')}
        />
      </div>
      <div className="field">
        <label htmlFor="material-descricao">Descrição</label>
        <textarea id="material-descricao" style={{ minHeight: 96 }} {...register('descricao')} />
      </div>
      <div className="field">
        <label htmlFor="material-referencia">Arquivo ou link</label>
        {tipo === 'ARQUIVO' ? (
          <input
            id="material-referencia"
            type="file"
            accept=".pdf,.doc,.docx,.ppt,.pptx,.xls,.xlsx,.txt"
            {...register('arquivo')}
          />
        ) : (
          <input
            id="material-referencia"
            type="text"
            placeholder="Selecionar arquivo ou colar link"
            {...register('referencia')}
          />
        )}
        {tipo === 'ARQUIVO' && material?.tipo === 'ARQUIVO' && (
          <span className="help">
            Arquivo atual: {material.nomeArquivo ?? 'arquivo'}. Escolha outro só para substituí-lo.
          </span>
        )}
      </div>
      <div className="ce-row end" style={{ gap: 8 }}>
        {material && (
          <button type="button" className="ce-btn sec" onClick={aoConcluir}>
            Cancelar
          </button>
        )}
        <button type="submit" className="ce-btn accent" disabled={!valido || salvar.isPending}>
          {material ? 'Salvar material' : 'Adicionar material'}
        </button>
      </div>
    </form>
  );
}

/** Aba "Materiais" da aula (prof-aula.html): a lista com edição e exclusão e o formulário de inclusão. */
export function MateriaisDaAula({
  aula,
  materiais,
}: {
  aula: string;
  materiais: MaterialProfessor[];
}) {
  const { publicar } = useNotificacoes();
  const [editando, setEditando] = useState<MaterialProfessor | null>(null);
  const [excluindo, setExcluindo] = useState<MaterialProfessor | null>(null);
  const excluir = useMutation({
    mutationFn: (material: MaterialProfessor) => excluirMaterial(material.identificador),
    onSuccess: async () => {
      await invalidarProfessor();
      setExcluindo(null);
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  return (
    <section id="materiais" className="ce-col">
      <div className="grid2" style={{ alignItems: 'start' }}>
        <div className="ce-card">
          <h2>Materiais da aula</h2>
          <div className="ce-col" style={{ gap: 10 }}>
            {materiais.length === 0 && <p className="muted">Esta aula ainda não tem materiais.</p>}
            {materiais.map((material) => (
              <div key={material.identificador} className="mat">
                <div className="ext">{extensaoDoMaterial(material)}</div>
                <div className="grow">
                  <b className="strong">{material.titulo}</b>
                  <div className="small muted">{detalheDoMaterial(material)}</div>
                </div>
                <button type="button" className="ce-btn sec sm" onClick={() => setEditando(material)}>
                  Editar
                </button>
                <button
                  type="button"
                  className="ce-btn sm"
                  style={{ background: 'var(--vermelho-claro)', color: 'var(--vermelho)' }}
                  onClick={() => setExcluindo(material)}
                >
                  Excluir
                </button>
              </div>
            ))}
          </div>
        </div>
        <FormularioDeMaterial
          key={editando?.identificador ?? 'novo'}
          aula={aula}
          material={editando}
          aoConcluir={() => setEditando(null)}
        />
      </div>
      {excluindo && (
        <ModalDeConfirmacao
          titulo="Excluir material?"
          texto="Depois de excluído, o conteúdo não será mais disponibilizado aos servidores."
          rotulo="Excluir"
          ocupado={excluir.isPending}
          aoConfirmar={() => excluir.mutate(excluindo)}
          aoFechar={() => setExcluindo(null)}
        />
      )}
    </section>
  );
}
