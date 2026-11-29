import { useState, type FormEvent } from 'react';
import { Button, Card, Form } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { Navigate } from 'react-router';
import { chamarApi, mensagemErro, useAutenticacao } from '../../d5';

interface ContaCadastrada {
  usuarioId: string;
  vinculoId: string;
  senhaProvisoria: string;
}

interface DadosCadastro {
  nome: string;
  cpf: string;
  email: string;
  trilha: string;
}

type PerfilConta = 'professor' | 'servidor';

export function Contas() {
  const { autorizacoes } = useAutenticacao();
  const [cadastro, setCadastro] = useState<{ perfil: PerfilConta; conta: ContaCadastrada } | null>(
    null,
  );
  const [matriculaId, setMatriculaId] = useState('');
  const [resultadoDesativacao, setResultadoDesativacao] = useState<string | null>(null);
  const [erro, setErro] = useState<string | null>(null);
  const [desativando, setDesativando] = useState(false);

  if (!autorizacoes.includes('GESTOR')) {
    return <Navigate to="/inicio" replace />;
  }

  async function desativar(evento: FormEvent) {
    evento.preventDefault();
    if (!window.confirm('A matrícula será desativada permanentemente. Deseja continuar?')) return;
    setDesativando(true);
    setErro(null);
    setResultadoDesativacao(null);
    try {
      await chamarApi(
        `/backend/cesaredu/matricula-trilha/${encodeURIComponent(matriculaId)}/desativar`,
        {
          method: 'POST',
        },
      );
      setResultadoDesativacao(`Matrícula ${matriculaId} desativada.`);
    } catch (e) {
      setErro(mensagemErro(e));
    } finally {
      setDesativando(false);
    }
  }

  return (
    <main className="container py-5">
      <div className="mb-4">
        <p className="text-uppercase small fw-semibold text-primary mb-2">Área do gestor</p>
        <h1>Contas da trilha</h1>
        <p className="text-muted">
          Cadastre professores e servidores na sua trilha ou desative uma matrícula existente.
        </p>
      </div>
      {erro && (
        <div className="alert alert-danger" role="alert">
          {erro}
        </div>
      )}
      {cadastro && (
        <div className="alert alert-success" role="status">
          <h2 className="h5">Conta de {cadastro.perfil} cadastrada</h2>
          <p className="mb-1">Identificador do vínculo/matrícula: {cadastro.conta.vinculoId}</p>
          <p className="mb-0">
            Credencial provisória (exibida somente agora):{' '}
            <code>{cadastro.conta.senhaProvisoria}</code>
          </p>
        </div>
      )}
      {resultadoDesativacao && (
        <div className="alert alert-success" role="status">
          {resultadoDesativacao}
        </div>
      )}
      <div className="row g-4">
        <div className="col-lg-6">
          <CadastroForm
            perfil="professor"
            aoCadastrar={(conta) => setCadastro({ perfil: 'professor', conta })}
            aoFalhar={setErro}
          />
        </div>
        <div className="col-lg-6">
          <CadastroForm
            perfil="servidor"
            aoCadastrar={(conta) => {
              setCadastro({ perfil: 'servidor', conta });
              setMatriculaId(conta.vinculoId);
            }}
            aoFalhar={setErro}
          />
        </div>
      </div>
      <Card className="mt-4">
        <Card.Body>
          <h2 className="h5">Desativar matrícula</h2>
          <p className="text-muted">
            A desativação é irreversível. A matrícula permanece no histórico.
          </p>
          <Form onSubmit={desativar}>
            <Form.Group className="mb-3" controlId="matricula-id">
              <Form.Label>Identificador da matrícula</Form.Label>
              <Form.Control
                type="number"
                min="1"
                required
                value={matriculaId}
                onChange={(evento) => setMatriculaId(evento.target.value)}
              />
            </Form.Group>
            <Button variant="danger" type="submit" disabled={desativando}>
              {desativando ? 'Desativando…' : 'Desativar matrícula'}
            </Button>
          </Form>
        </Card.Body>
      </Card>
    </main>
  );
}

function CadastroForm({
  perfil,
  aoCadastrar,
  aoFalhar,
}: {
  perfil: PerfilConta;
  aoCadastrar: (conta: ContaCadastrada) => void;
  aoFalhar: (erro: string | null) => void;
}) {
  const {
    register,
    handleSubmit,
    reset,
    formState: { isSubmitting },
  } = useForm<DadosCadastro>();
  const titulo = perfil === 'professor' ? 'Cadastrar professor' : 'Cadastrar servidor';

  async function enviar(dados: DadosCadastro) {
    aoFalhar(null);
    try {
      const caminho =
        perfil === 'professor'
          ? '/backend/cesaredu/professor/cadastrar'
          : '/backend/cesaredu/matricula-trilha/cadastrar-servidor';
      const conta = await chamarApi<ContaCadastrada>(caminho, { method: 'POST', corpo: dados });
      aoCadastrar(conta);
      reset();
    } catch (e) {
      aoFalhar(mensagemErro(e));
    }
  }

  return (
    <Card className="h-100">
      <Card.Body>
        <h2 className="h5">{titulo}</h2>
        <Form onSubmit={handleSubmit(enviar)}>
          <Form.Group className="mb-3" controlId={`${perfil}-nome`}>
            <Form.Label>Nome</Form.Label>
            <Form.Control required maxLength={150} {...register('nome', { required: true })} />
          </Form.Group>
          <Form.Group className="mb-3" controlId={`${perfil}-cpf`}>
            <Form.Label>CPF</Form.Label>
            <Form.Control
              required
              maxLength={14}
              autoComplete="off"
              {...register('cpf', { required: true })}
            />
          </Form.Group>
          <Form.Group className="mb-3" controlId={`${perfil}-email`}>
            <Form.Label>E-mail</Form.Label>
            <Form.Control
              type="email"
              required
              maxLength={254}
              autoComplete="email"
              {...register('email', { required: true })}
            />
          </Form.Group>
          <Form.Group className="mb-3" controlId={`${perfil}-trilha`}>
            <Form.Label>Identificador da trilha</Form.Label>
            <Form.Control
              type="number"
              min="1"
              required
              {...register('trilha', { required: true })}
            />
          </Form.Group>
          <Button type="submit" disabled={isSubmitting}>
            {isSubmitting ? 'Cadastrando…' : titulo}
          </Button>
        </Form>
      </Card.Body>
    </Card>
  );
}
