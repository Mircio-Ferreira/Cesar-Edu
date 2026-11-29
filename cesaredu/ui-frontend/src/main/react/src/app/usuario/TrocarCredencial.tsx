import { useState } from 'react';
import { Button, Card, Form } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { useNavigate } from 'react-router';
import { chamarApi, mensagemErro, type Usuario } from '../../d5';
import { chaveAutenticacao, clienteConsultas } from '../../d5/cliente-consultas';

interface CredenciaisNovas {
  novaCredencial: string;
  confirmacao: string;
}

export function TrocarCredencial() {
  const navegar = useNavigate();
  const [erro, setErro] = useState<string | null>(null);
  const {
    register,
    handleSubmit,
    watch,
    formState: { isSubmitting },
  } = useForm<CredenciaisNovas>();

  async function salvar({ novaCredencial }: CredenciaisNovas) {
    setErro(null);
    try {
      await chamarApi('/backend/cesaredu/usuario/trocar-credencial', {
        method: 'POST',
        corpo: { novaCredencial },
      });
      const usuario = clienteConsultas.getQueryData<Usuario>(chaveAutenticacao);
      if (usuario) {
        clienteConsultas.setQueryData(chaveAutenticacao, {
          ...usuario,
          alteracaoCredencialPendente: false,
        });
      }
      navegar('/inicio', { replace: true });
    } catch (e) {
      setErro(mensagemErro(e));
    }
  }

  return (
    <main className="container py-5">
      <Card className="mx-auto shadow-sm" style={{ maxWidth: '32rem' }}>
        <Card.Body>
          <h1 className="h4">Troque sua credencial provisória</h1>
          <p>Antes de continuar, escolha e confirme uma nova credencial.</p>
          {erro && (
            <div className="alert alert-danger" role="alert">
              {erro}
            </div>
          )}
          <Form onSubmit={handleSubmit(salvar)}>
            <Form.Group className="mb-3" controlId="nova-credencial">
              <Form.Label>Nova credencial</Form.Label>
              <Form.Control
                type="password"
                autoComplete="new-password"
                required
                {...register('novaCredencial', { required: true })}
              />
            </Form.Group>
            <Form.Group className="mb-3" controlId="confirmacao-credencial">
              <Form.Label>Confirme a nova credencial</Form.Label>
              <Form.Control
                type="password"
                autoComplete="new-password"
                required
                {...register('confirmacao', {
                  required: true,
                  validate: (valor) =>
                    valor === watch('novaCredencial') || 'As credenciais não coincidem.',
                })}
              />
            </Form.Group>
            <Button type="submit" disabled={isSubmitting}>
              {isSubmitting ? 'Salvando…' : 'Salvar nova credencial'}
            </Button>
          </Form>
        </Card.Body>
      </Card>
    </main>
  );
}
