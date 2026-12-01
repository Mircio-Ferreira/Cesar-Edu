import { useEffect, useMemo, useState, type FormEvent } from 'react';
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

const POR_PAGINA = 8;

export function CadastroAluno() {
  const [dados, setDados] = useState<DadosCadastro>({ nome: '', cpf: '', email: '' });
  const [erroCpf, setErroCpf] = useState('');
  const [erroNome, setErroNome] = useState('');
  const [busca, setBusca] = useState('');
  const [pagina, setPagina] = useState(1);
  const [conta, setConta] = useState<ContaCadastrada | null>(null);
  const [erroCopia, setErroCopia] = useState('');
  const consultaTrilhas = useQuery({
    queryKey: ['dashboard-gestor', FILTROS_GESTOR_INICIAIS],
    queryFn: () => consultarDashboard(FILTROS_GESTOR_INICIAIS),
  });
  const trilha = consultaTrilhas.data?.trilhas[0];
  const filtrosDaTrilha = useMemo(
    () => ({ ...FILTROS_GESTOR_INICIAIS, trilha: trilha?.identificador ?? '' }),
    [trilha?.identificador],
  );
  const consulta = useQuery({
    queryKey: ['dashboard-gestor', filtrosDaTrilha],
    queryFn: () => consultarDashboard(filtrosDaTrilha),
    enabled: Boolean(trilha),
  });
  const cliente = useQueryClient();
  const servidores = useMemo(() => {
    const termo = busca.trim().toLocaleLowerCase('pt-BR');
    return (consulta.data?.servidores ?? [])
      .filter((servidor) =>
        `${servidor.nome} ${servidor.secretaria} ${servidor.identificador}`
          .toLocaleLowerCase('pt-BR')
          .includes(termo),
      )
      .sort((a, b) => a.nome.localeCompare(b.nome, 'pt-BR'));
  }, [busca, consulta.data?.servidores]);
  const paginas = Math.max(1, Math.ceil(servidores.length / POR_PAGINA));
  const paginaAtual = Math.min(pagina, paginas);
  const servidoresDaPagina = servidores.slice(
    (paginaAtual - 1) * POR_PAGINA,
    paginaAtual * POR_PAGINA,
  );
  const cadastro = useMutation({
    mutationFn: (formulario: DadosCadastro) =>
      chamarApi<ContaCadastrada>('/backend/cesaredu/matricula-trilha/cadastrar-servidor', {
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

  useEffect(() => setPagina(1), [busca]);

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
          <h1>Cadastro de aluno</h1>
          <p>Cadastre o servidor e crie sua matrícula na trilha sob sua responsabilidade.</p>
        </div>
      </header>

      {consultaTrilhas.isLoading && (
        <div className="notice blue" role="status">
          Carregando trilhas sob sua responsabilidade…
        </div>
      )}
      {consultaTrilhas.isError && (
        <div className="notice red" role="alert">
          <b>Não foi possível carregar as trilhas.</b>
          <p>{mensagemErro(consultaTrilhas.error)}</p>
          <button
            className="ce-btn sm"
            type="button"
            onClick={() => void consultaTrilhas.refetch()}
          >
            Tentar novamente
          </button>
        </div>
      )}
      {!consultaTrilhas.isLoading && !consultaTrilhas.isError && !trilha && (
        <div className="notice red" role="alert">
          <b>Cadastro indisponível</b>
          <p>
            Seu perfil não é responsável por nenhuma trilha. Apenas gestores de trilha podem
            cadastrar servidores.
          </p>
        </div>
      )}

      {trilha && (
        <div className="grid2 gestor-aluno-grid">
          <form className="ce-card" noValidate onSubmit={enviar}>
            <h2>Novo aluno (servidor)</h2>
            <div className={`field${erroNome ? ' error' : ''}`}>
              <label htmlFor="aluno-nome">Nome completo</label>
              <input
                id="aluno-nome"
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
            <div className="field">
              <label htmlFor="aluno-cpf">CPF</label>
              <input
                id="aluno-cpf"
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
              <span className={`help${erroCpf ? ' red-text' : ''}`}>
                {erroCpf || 'CPF e e-mail precisam ser únicos na plataforma.'}
              </span>
            </div>
            <div className="field">
              <label htmlFor="aluno-email">E-mail institucional</label>
              <input
                id="aluno-email"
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
              <span className="help">
                Matrícula automática em {consulta.data?.cursos.length ?? 0}{' '}
                {(consulta.data?.cursos.length ?? 0) === 1 ? 'curso' : 'cursos'} desta trilha.
              </span>
            </div>
            <div className="notice blue">
              <b>Senha provisória</b>
              <p>
                Uma senha provisória será gerada após o cadastro e deverá ser trocada no primeiro
                acesso.
              </p>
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
              <button
                className="ce-btn accent"
                type="submit"
                disabled={cadastro.isPending || consulta.isLoading}
              >
                {cadastro.isPending ? 'Cadastrando…' : 'Cadastrar aluno'}
              </button>
            </div>
          </form>

          <section className="ce-card flat gestor-alunos-lista">
            <div className="gestor-lista-head">
              <div>
                <h2>Servidores da trilha ({consulta.data?.servidores.length ?? '—'})</h2>
                <p className="small muted">
                  Servidores vinculados às trilhas sob sua responsabilidade.
                </p>
              </div>
              <div className="field">
                <label className="visually-hidden" htmlFor="busca-alunos">
                  Buscar servidor
                </label>
                <input
                  id="busca-alunos"
                  placeholder="Buscar"
                  value={busca}
                  onChange={(evento) => setBusca(evento.target.value)}
                />
              </div>
            </div>
            {consulta.isLoading && (
              <p className="p-3 muted" role="status">
                Carregando servidores…
              </p>
            )}
            {consulta.isError && (
              <div className="notice red m-3" role="alert">
                <p>{mensagemErro(consulta.error)}</p>
                <button className="ce-btn sm" type="button" onClick={() => void consulta.refetch()}>
                  Tentar novamente
                </button>
              </div>
            )}
            {!consulta.isLoading && !consulta.isError && (
              <>
                <div className="table-responsive">
                  <table className="t">
                    <thead>
                      <tr>
                        <th>Servidor</th>
                        <th>Secretaria</th>
                        <th>Progresso na trilha</th>
                      </tr>
                    </thead>
                    <tbody>
                      {servidoresDaPagina.map((servidor) => (
                        <tr key={servidor.identificador}>
                          <td>
                            <div className="who">
                              <span className="avatar">
                                {servidor.nome
                                  .split(/\s+/)
                                  .slice(0, 2)
                                  .map((parte) => parte[0])
                                  .join('')
                                  .toLocaleUpperCase('pt-BR')}
                              </span>
                              <div>
                                <b className="strong">{servidor.nome}</b>
                                <small>{servidor.identificador}</small>
                              </div>
                            </div>
                          </td>
                          <td>{servidor.secretaria || '—'}</td>
                          <td>
                            <div className="bar">
                              <div
                                className={`ce-progress${servidor.avancoTrilha >= 100 ? ' green' : ''}`}
                              >
                                <i
                                  style={{
                                    width: `${Math.min(100, Math.max(0, servidor.avancoTrilha))}%`,
                                  }}
                                />
                              </div>
                              <b className="small">{Math.round(servidor.avancoTrilha)}%</b>
                            </div>
                          </td>
                        </tr>
                      ))}
                      {servidoresDaPagina.length === 0 && (
                        <tr>
                          <td colSpan={3} className="muted">
                            Nenhum servidor encontrado.
                          </td>
                        </tr>
                      )}
                    </tbody>
                  </table>
                </div>
                <div className="ce-row between gestor-lista-foot">
                  <span className="small muted">
                    {servidores.length
                      ? `Mostrando ${(paginaAtual - 1) * POR_PAGINA + 1}–${Math.min(paginaAtual * POR_PAGINA, servidores.length)} de ${servidores.length}`
                      : 'Nenhum servidor'}
                  </span>
                  <div className="ce-row pager">
                    <button
                      type="button"
                      disabled={paginaAtual <= 1}
                      onClick={() => setPagina(paginaAtual - 1)}
                    >
                      Anterior
                    </button>
                    <button
                      type="button"
                      disabled={paginaAtual >= paginas}
                      onClick={() => setPagina(paginaAtual + 1)}
                    >
                      Próxima
                    </button>
                  </div>
                </div>
              </>
            )}
          </section>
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
            aria-labelledby="aluno-cadastrado"
          >
            <h2 id="aluno-cadastrado">Aluno cadastrado</h2>
            <p className="muted">
              {trilha?.nome} · matrícula de trilha {conta.vinculoId}.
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
              <p>Repasse a senha ao servidor. A troca será obrigatória no primeiro acesso.</p>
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
