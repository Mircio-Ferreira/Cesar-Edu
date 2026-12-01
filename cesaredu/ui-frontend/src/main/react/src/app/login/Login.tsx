import { useMutation } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { Link, useNavigate, useSearchParams } from 'react-router';
import { entrar, mensagemErroAutenticacao, useNotificacoes } from '../../d5';
import { Marca } from '../aluno/componentes/Logo';
import { destinoPadrao } from '../aluno/exigir-servidor';
import '../aluno/aluno.css';

interface Credenciais {
  usuario: string;
  senha: string;
}

/** Só aceita retorno para um caminho da própria aplicação, nunca para outro site. */
function destinoDeRetorno(retorno: string | null, padrao: string): string {
  return retorno?.startsWith('/') && !retorno.startsWith('//') ? retorno : padrao;
}

/** Tela de entrada, no visual do protótipo (docs/prototipo-telas/login-aluno.html). */
export function Login() {
  const navegar = useNavigate();
  const [parametros] = useSearchParams();
  const { publicar } = useNotificacoes();
  const {
    register,
    handleSubmit,
    formState: { isValid },
  } = useForm<Credenciais>({ mode: 'onChange' });

  const { mutate, isPending } = useMutation({
    mutationFn: ({ usuario, senha }: Credenciais) => entrar(usuario, senha),
    // replace evita que /login fique no histórico do navegador — senão um "voltar" retornaria
    // para a tela de login.
    onSuccess: (usuario) =>
      navegar(
        destinoDeRetorno(parametros.get('retorno'), destinoPadrao(usuario.autorizacoes ?? [])),
        {
          replace: true,
        },
      ),
    onError: (erro) => publicar('erro', mensagemErroAutenticacao(erro), 0),
  });

  return (
    <div className="ce">
      <div className="auth">
        <div className="left">
          <div className="big">
            <Marca largura={160} />
          </div>
          <h1>CESAR EDU</h1>
          <h2 className="muted">
            Plataforma de formação contínua para servidores públicos da Prefeitura do Recife.
          </h2>
          <ul className="bul">
            <li>Trilhas de aprendizagem por secretaria</li>
            <li>Acompanhe seu progresso e sua sequência de estudos</li>
            <li>Tire dúvidas direto com o professor da aula</li>
          </ul>
        </div>
        <div className="right">
          <form onSubmit={handleSubmit((credenciais) => mutate(credenciais))} noValidate>
            <div>
              <h1>Entrar</h1>
              <p className="muted" style={{ marginTop: 6 }}>
                Use a conta criada pelo gestor da sua trilha.
              </p>
            </div>
            <div className="field">
              <label htmlFor="usuario">Usuário</label>
              <input
                id="usuario"
                autoFocus
                autoComplete="username"
                placeholder="Digite seu usuário ou e-mail"
                {...register('usuario', { required: true })}
              />
            </div>
            <div className="field">
              <label htmlFor="senha">Senha</label>
              <input
                id="senha"
                type="password"
                autoComplete="current-password"
                placeholder="Digite sua senha"
                {...register('senha', { required: true })}
              />
            </div>
            <button className="ce-btn block" type="submit" disabled={!isValid || isPending}>
              Entrar
            </button>
            <p className="small muted">
              Não há cadastro público. A conta é criada pelo gestor da sua trilha.
            </p>
            <Link className="small strong" to="/">
              ← Voltar para o início
            </Link>
          </form>
        </div>
      </div>
    </div>
  );
}
