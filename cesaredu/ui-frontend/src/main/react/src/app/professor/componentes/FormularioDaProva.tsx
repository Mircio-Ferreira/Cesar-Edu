import { useFieldArray, useForm, type Control, type UseFormSetValue } from 'react-hook-form';
import { Link } from 'react-router';
import { CabecalhoDaPagina } from './CabecalhoDaPagina';
import {
  provaValida,
  questaoVazia,
  regrasDaProva,
  type ProvaRascunho,
} from '../modelo/prova';

const LETRAS = 'ABCDEFGHIJ';

/** Alternativas de uma questão: texto, "Marcar como correta" e, acima do mínimo de duas, "Remover". */
function AlternativasDaQuestao({
  questao,
  control,
  correta,
  setValue,
  register,
}: {
  questao: number;
  control: Control<ProvaRascunho>;
  correta: number;
  setValue: UseFormSetValue<ProvaRascunho>;
  register: ReturnType<typeof useForm<ProvaRascunho>>['register'];
}) {
  const { fields, append, remove } = useFieldArray({
    control,
    name: `questoes.${questao}.alternativas`,
  });

  function removerAlternativa(indice: number) {
    remove(indice);
    // A marcação acompanha a alternativa: some se ela for removida e anda uma casa se a removida vinha antes.
    if (indice === correta) {
      setValue(`questoes.${questao}.correta`, -1, { shouldDirty: true });
    } else if (indice < correta) {
      setValue(`questoes.${questao}.correta`, correta - 1, { shouldDirty: true });
    }
  }

  return (
    <>
      {fields.map((campo, indice) => {
        const marcada = indice === correta;
        return (
          <div key={campo.id} className={`alt ${marcada ? 'ok' : ''}`}>
            <span className="r" />
            <input
              className="grow"
              style={{ border: 0, background: 'transparent', font: 'inherit', color: 'inherit' }}
              aria-label={`Alternativa ${LETRAS[indice] ?? indice + 1} da questão ${questao + 1}`}
              placeholder={`Alternativa ${LETRAS[indice] ?? indice + 1}`}
              {...register(`questoes.${questao}.alternativas.${indice}.texto`)}
            />
            {marcada ? (
              <span className="ce-badge green">Gabarito</span>
            ) : (
              <button
                type="button"
                className="small muted"
                style={{ background: 'none', border: 0, padding: 0 }}
                onClick={() => setValue(`questoes.${questao}.correta`, indice, { shouldDirty: true })}
              >
                Marcar como correta
              </button>
            )}
            {fields.length > 2 && (
              <button
                type="button"
                className="small muted"
                style={{ background: 'none', border: 0, padding: 0 }}
                onClick={() => removerAlternativa(indice)}
              >
                Remover
              </button>
            )}
          </div>
        );
      })}
      <button
        type="button"
        className="small strong"
        style={{ color: 'var(--laranja-escuro)', background: 'none', border: 0, padding: 0, textAlign: 'left' }}
        onClick={() => append({ texto: '' })}
      >
        + Adicionar alternativa
      </button>
    </>
  );
}

/**
 * Formulário da prova, igual nas telas "Criar prova" e "Editar prova" (prof-prova-nova.html e
 * prof-prova-editar.html): questões com enunciado, alternativas e gabarito, a nota de corte e o quadro de regras.
 */
export function FormularioDaProva({
  titulo,
  cursoTitulo,
  inicial,
  edicao,
  salvando,
  aoSalvar,
  voltarPara,
}: {
  titulo: string;
  cursoTitulo: string;
  inicial: ProvaRascunho;
  edicao: boolean;
  salvando: boolean;
  aoSalvar: (rascunho: ProvaRascunho) => void;
  voltarPara: string;
}) {
  const { register, control, watch, setValue, handleSubmit } = useForm<ProvaRascunho>({
    defaultValues: inicial,
  });
  const { fields, append, remove } = useFieldArray({ control, name: 'questoes' });
  const rascunho = watch();
  const regras = regrasDaProva(rascunho);

  return (
    <form noValidate onSubmit={handleSubmit(aoSalvar)} style={{ display: 'contents' }}>
      <CabecalhoDaPagina
        titulo={titulo}
        texto={
          edicao
            ? `${cursoTitulo} · altere questões, alternativas, gabarito e nota de corte.`
            : `${cursoTitulo} · prova de múltipla escolha com gabarito e nota de corte.`
        }
        acoes={
          <>
            <Link className="ce-btn sec" to={voltarPara}>
              Cancelar
            </Link>
            <button
              type="submit"
              className="ce-btn accent"
              disabled={!provaValida(rascunho) || salvando}
            >
              {edicao ? 'Salvar alterações' : 'Salvar prova'}
            </button>
          </>
        }
      />
      <div className="grid2" style={{ gridTemplateColumns: '1fr 340px', alignItems: 'start' }}>
        <div className="ce-col">
          {fields.map((campo, indice) => (
            <div className="q" key={campo.id}>
              <div className="ce-row between">
                <b className="strong">Questão {indice + 1}</b>
                {edicao && fields.length > 1 && (
                  <button
                    type="button"
                    className="small strong"
                    style={{ color: 'var(--vermelho)', background: 'none', border: 0, padding: 0 }}
                    onClick={() => remove(indice)}
                  >
                    Remover questão
                  </button>
                )}
              </div>
              <div className="field">
                <input
                  aria-label={`Enunciado da questão ${indice + 1}`}
                  placeholder="Digite o enunciado da questão"
                  {...register(`questoes.${indice}.enunciado`)}
                />
              </div>
              <AlternativasDaQuestao
                questao={indice}
                control={control}
                correta={rascunho.questoes?.[indice]?.correta ?? -1}
                setValue={setValue}
                register={register}
              />
            </div>
          ))}
          <button type="button" className="ce-btn sec" onClick={() => append(questaoVazia())}>
            + Adicionar questão
          </button>
        </div>
        <div className="ce-col">
          <div className="ce-card">
            <h2>Critério de aprovação</h2>
            <div className="field">
              <label htmlFor="nota-corte">Nota de corte (% de acertos)</label>
              <input id="nota-corte" placeholder="Ex.: 70" {...register('notaCorte')} />
              <span className="help">Precisa ser superior a 50%. Informe de 51% a 100%.</span>
            </div>
            {edicao && (
              <p className="small muted">
                Alterar a nota de corte vale só para as próximas tentativas. Resultados anteriores
                não mudam.
              </p>
            )}
          </div>
          <div className="ce-card">
            <h2>Regras da prova</h2>
            <ul className="reqs">
              {regras.map((regra) => (
                <li key={regra.rotulo} className={regra.ok ? '' : 'no'}>
                  {regra.rotulo}
                </li>
              ))}
            </ul>
          </div>
          <div className="notice blue">
            <b>Um curso, uma prova</b>
            <p>
              {edicao
                ? 'Você está editando a prova deste curso. Para trocá-la por outra, edite as questões ou exclua a prova.'
                : 'Depois de salva, a prova poderá ser editada, mas este curso não pode ter uma segunda prova.'}
            </p>
          </div>
        </div>
      </div>
    </form>
  );
}
