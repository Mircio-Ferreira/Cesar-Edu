import { useMutation } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { Link, useNavigate } from 'react-router';
import { chamarApi, mensagemErro, sair, useNotificacoes } from '../../d5';
import { Marca } from '../aluno/componentes/Logo';
import '../aluno/aluno.css';

interface CredenciaisNovas {
  novaCredencial: string;
  confirmacao: string;
}

/**
 * Tela do primeiro acesso, no visual da tela de entrada (docs/prototipo-telas/login-aluno.html): quem entra com a
 * credencial provisória escolhe a própria credencial antes de usar o sistema. Depois de salvar, a sessão termina e a
 * pessoa volta à tela de entrada para entrar com a credencial nova.
 */
export function TrocarCredencial() {
  const navegar = useNavigate();
  const { publicar } = useNotificacoes();
  const {
    register,
    handleSubmit,
    getValues,
    formState: { errors, isValid },
  } = useForm<CredenciaisNovas>({ mode: 'onChange' });

  const { mutate, isPending, error } = useMutation({
    mutationFn: ({ novaCredencial }: CredenciaisNovas) =>
      chamarApi('/backend/cesaredu/usuario/trocar-credencial', {
        method: 'POST',
        corpo: { novaCredencial },
      }),
    onSuccess: async () => {
      await sair();
      publicar('sucesso', 'Credencial alterada. Entre com a nova credencial.');
      navegar('/login', { replace: true });
    },
  });

  return (
    <div className="ce">
      <div className="auth">
        <div className="left">
          <div className="big">
            <Marca largura={160} />
          </div>
          <h1>CESAR EDU</h1>
          <h2 className="muted">Este é o seu primeiro acesso à plataforma.</h2>
          <ul className="bul">
            <li>A credencial provisória foi gerada pelo gestor da sua trilha</li>
            <li>Escolha uma credencial só sua e guarde-a com cuidado</li>
            <li>Depois de salvar, você entra com a nova credencial</li>
          </ul>
        </div>
        <div className="right">
          <form onSubmit={handleSubmit((credenciais) => mutate(credenciais))} noValidate>
            <div>
              <h1>Troque sua credencial provisória</h1>
              <p className="muted" style={{ marginTop: 6 }}>
                Antes de continuar, escolha e confirme uma nova credencial.
              </p>
            </div>
            {error && (
              <div className="notice red" role="alert">
                {mensagemErro(error)}
              </div>
            )}
            <div className="field">
              <label htmlFor="nova-credencial">Nova credencial</label>
              <input
                id="nova-credencial"
                type="password"
                autoFocus
                autoComplete="new-password"
                placeholder="Digite a nova credencial"
                {...register('novaCredencial', { required: true })}
              />
            </div>
            <div className="field">
              <label htmlFor="confirmacao-credencial">Confirme a nova credencial</label>
              <input
                id="confirmacao-credencial"
                type="password"
                autoComplete="new-password"
                placeholder="Digite novamente"
                {...register('confirmacao', {
                  required: true,
                  validate: (valor) =>
                    valor === getValues('novaCredencial') || 'As credenciais não coincidem.',
                })}
              />
              {errors.confirmacao?.message && (
                <span className="help" role="alert">
                  {errors.confirmacao.message}
                </span>
              )}
            </div>
            <button className="ce-btn block" type="submit" disabled={!isValid || isPending}>
              {isPending ? 'Salvando…' : 'Salvar nova credencial'}
            </button>
            <Link className="small strong" to="/">
              ← Voltar para o início
            </Link>
          </form>
        </div>
      </div>
    </div>
  );
}
