import { useState, type FormEvent } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Link } from 'react-router';
import { chamarApi, mensagemErro } from '../../d5';
import '../aluno/aluno.css';
import { cpfValido, mascararCpf } from './cadastro-utils';
import { consultarDashboard } from './dashboard-api';
import { FILTROS_GESTOR_INICIAIS, type ContaCadastrada } from './gestor-api';

interface DadosCadastro {
  nome: string;
  cpf: string;
  email: string;
}

export function CadastroProfessor() {
  const [dados, setDados] = useState<DadosCadastro>({ nome: '', cpf: '', email: '' });
  const [erroCpf, setErroCpf] = useState('');
  const [erroNome, setErroNome] = useState('');
  const [conta, setConta] = useState<ContaCadastrada | null>(null);
  const [erroCopia, setErroCopia] = useState('');
  const consulta = useQuery({
    queryKey: ['dashboard-gestor', FILTROS_GESTOR_INICIAIS],
    queryFn: () => consultarDashboard(FILTROS_GESTOR_INICIAIS),
  });
  const cliente = useQueryClient();
  const trilha = consulta.data?.trilhas[0];
  const cadastro = useMutation({
    mutationFn: (formulario: DadosCadastro) =>
      chamarApi<ContaCadastrada>('/backend/cesaredu/professor/cadastrar', {
        method: 'POST',
        corpo: {
          ...formulario,
          cpf: formulario.cpf.replace(/\D/g, ''),
          trilha: trilha?.identificador,
        },
      }),
    onSuccess: async (resultado) => {
      setConta(resultado);
      setDados({ nome: '', cpf: '', email: '' });
      setErroCpf('');
      setErroNome('');
      setErroCopia('');
      await cliente.invalidateQueries({ queryKey: ['dashboard-gestor'] });
    },
  });

  function enviar(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault();
    const nome = dados.nome.trim();
    setErroNome(nome.split(/\s+/).length < 2 ? 'Informe nome e sobrenome.' : '');
    setErroCpf(cpfValido(dados.cpf) ? '' : 'Informe um CPF válido.');
    if (nome.split(/\s+/).length < 2 || !cpfValido(dados.cpf) || !trilha) return;
    cadastro.mutate({ ...dados, nome });
  }

  async function copiarSenha() {
    if (!conta) return;
    try {
      if (!navigator.clipboard) throw new Error('Área de transferência indisponível.');
      await navigator.clipboard.writeText(conta.senhaProvisoria);
      setErroCopia('');
    } catch {
      setErroCopia('Não foi possível copiar a senha. Selecione e copie o texto manualmente.');
    }
  }

  return (
    <div className="gestor-page">
      <header className="page-head">
        <div>
          <h1>Cadastro de professor</h1>
          <p>Crie a conta do professor, vinculada permanentemente à sua trilha.</p>
        </div>
      </header>

      {consulta.isLoading && (
        <div className="notice blue" role="status">
          Carregando trilhas sob sua responsabilidade…
        </div>
      )}
      {consulta.isError && (
        <div className="notice red" role="alert">
          <b>Não foi possível carregar as trilhas.</b>
          <p>{mensagemErro(consulta.error)}</p>
          <button className="ce-btn sm" type="button" onClick={() => void consulta.refetch()}>
            Tentar novamente
          </button>
        </div>
      )}
      {!consulta.isLoading && !consulta.isError && !trilha && (
        <div className="notice red" role="alert">
          <b>Cadastro indisponível</b>
          <p>
            Seu perfil não é responsável por nenhuma trilha. Apenas gestores de trilha podem
            cadastrar professores.
          </p>
        </div>
      )}

      {trilha && (
        <div className="gestor-form-narrow">
          <form className="ce-card" noValidate onSubmit={enviar}>
            <h2>Novo professor</h2>
            <div className={`field${erroNome ? ' error' : ''}`}>
              <label htmlFor="professor-nome">Nome completo</label>
              <input
                id="professor-nome"
                autoComplete="name"
                maxLength={150}
                required
                value={dados.nome}
                onChange={(evento) => {
                  setDados({ ...dados, nome: evento.target.value });
                  setErroNome('');
                }}
              />
              {erroNome && (
                <span className="help" role="alert">
                  {erroNome}
                </span>
              )}
            </div>
            <div className={`field${erroCpf ? ' error' : ''}`}>
              <label htmlFor="professor-cpf">CPF</label>
              <input
                id="professor-cpf"
                autoComplete="off"
                inputMode="numeric"
                maxLength={14}
                placeholder="000.000.000-00"
                required
                value={dados.cpf}
                onChange={(evento) => {
                  setDados({ ...dados, cpf: mascararCpf(evento.target.value) });
                  setErroCpf('');
                }}
              />
              <span className="help">
                {erroCpf || 'CPF e e-mail precisam ser únicos na plataforma.'}
              </span>
            </div>
            <div className="field">
              <label htmlFor="professor-email">E-mail institucional</label>
              <input
                id="professor-email"
                type="email"
                autoComplete="email"
                maxLength={254}
                required
                value={dados.email}
                onChange={(evento) => setDados({ ...dados, email: evento.target.value })}
              />
            </div>
            <div className="field">
              <label>Trilha</label>
              <b className="strong">{trilha.nome}</b>
              <span className="help">O professor será vinculado automaticamente à sua trilha.</span>
            </div>
            <div className="notice blue">
              <b>Senha provisória</b>
              <p>
                Uma senha provisória será gerada após o cadastro e deverá ser trocada no primeiro
                acesso.
              </p>
            </div>
            <div className="notice">
              <b>O vínculo com a trilha é permanente</b>
              <p>Após confirmar, não será possível alterar, transferir ou remover o vínculo.</p>
            </div>
            {cadastro.isError && (
              <div className="notice red" role="alert">
                {mensagemErro(cadastro.error)}
              </div>
            )}
            <div className="ce-row end">
              <Link className="ce-btn ghost" to="/gestor/dashboard">
                Cancelar
              </Link>
              <button className="ce-btn accent" type="submit" disabled={cadastro.isPending}>
                {cadastro.isPending ? 'Cadastrando…' : 'Cadastrar professor'}
              </button>
            </div>
          </form>
        </div>
      )}

      {conta && (
        <div
          className="ce-modal aberto"
          onMouseDown={(evento) => {
            if (evento.target === evento.currentTarget) setConta(null);
          }}
        >
          <section
            className="box"
            role="dialog"
            aria-modal="true"
            aria-labelledby="professor-cadastrado"
          >
            <h2 id="professor-cadastrado">Professor cadastrado</h2>
            <p className="muted">
              A conta foi criada e vinculada permanentemente à trilha {trilha?.nome}.
            </p>
            <div className="notice">
              <b>Senha provisória</b>
              <div className="ce-row between">
                <b className="strong" style={{ fontSize: 18, letterSpacing: '.5px' }}>
                  {conta.senhaProvisoria}
                </b>
                <button className="ce-btn sec sm" type="button" onClick={() => void copiarSenha()}>
                  Copiar
                </button>
              </div>
              {erroCopia && <p role="alert">{erroCopia}</p>}
              <p>Repasse a senha ao professor. A troca será obrigatória no primeiro acesso.</p>
            </div>
            <div className="actions">
              <button className="ce-btn accent" type="button" onClick={() => setConta(null)}>
                Fechar
              </button>
            </div>
          </section>
        </div>
      )}
    </div>
  );
}
