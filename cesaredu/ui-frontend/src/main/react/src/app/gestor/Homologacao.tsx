import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Alert, Button, Card, Form, Table } from 'react-bootstrap';
import { Navigate } from 'react-router';
import { chamarApi, mensagemErro, useAutenticacao } from '../../d5';

interface SolicitacaoPendente {
  identificador: string;
  servidorId: string;
  trilhaId: string;
  justificativa: string;
}

async function buscarPendentes(): Promise<SolicitacaoPendente[]> {
  return chamarApi<SolicitacaoPendente[]>('/backend/cesaredu/solicitacao-acesso-trilha/pendentes');
}

export function Homologacao() {
  const { autorizacoes, alteracaoCredencialPendente } = useAutenticacao();
  const cliente = useQueryClient();
  const [pareceres, setPareceres] = useState<Record<string, string>>({});
  const pedidos = useQuery({
    queryKey: ['solicitacoes-pendentes-gestor'],
    queryFn: buscarPendentes,
  });
  const decidir = useMutation({
    mutationFn: ({ identificador, parecer }: { identificador: string; parecer?: string }) =>
      chamarApi(`/backend/cesaredu/solicitacao-acesso-trilha/${encodeURIComponent(identificador)}/${parecer === undefined ? 'aprovar' : 'rejeitar'}`, {
        method: 'POST',
        ...(parecer === undefined ? {} : { corpo: { parecer } }),
      }),
    onSuccess: async () => {
      await Promise.all([
        cliente.invalidateQueries({ queryKey: ['solicitacoes-pendentes-gestor'] }),
        cliente.invalidateQueries({ queryKey: ['dashboard-gestor'] }),
      ]);
    },
  });

  if (!autorizacoes.includes('GESTOR') || alteracaoCredencialPendente) {
    return <Navigate to="/inicio" replace />;
  }

  return (
    <main className="container py-4">
      <header className="mb-4">
        <p className="text-uppercase small fw-semibold text-primary mb-2">Área do gestor</p>
        <h1>Homologação de solicitações</h1>
        <p className="text-muted">Decida os pedidos direcionados às trilhas sob sua responsabilidade.</p>
      </header>
      {pedidos.isError && <Alert variant="danger">{mensagemErro(pedidos.error)}</Alert>}
      {decidir.isError && <Alert variant="danger">{mensagemErro(decidir.error)}</Alert>}
      {pedidos.isLoading ? <p role="status">Carregando solicitações…</p> : (
        <Card>
          <Card.Body>
            <Table responsive>
              <thead><tr><th>Solicitação</th><th>Servidor</th><th>Trilha</th><th>Justificativa</th><th>Decisão</th></tr></thead>
              <tbody>
                {(pedidos.data ?? []).map((pedido) => {
                  const parecer = pareceres[pedido.identificador] ?? '';
                  return (
                    <tr key={pedido.identificador}>
                      <td>{pedido.identificador}</td>
                      <td>{pedido.servidorId}</td>
                      <td>{pedido.trilhaId}</td>
                      <td>{pedido.justificativa}</td>
                      <td>
                        <div className="d-flex flex-column gap-2">
                          <Button
                            size="sm"
                            onClick={() => decidir.mutate({ identificador: pedido.identificador })}
                            disabled={decidir.isPending}
                          >
                            Aprovar
                          </Button>
                          <Form.Control
                            aria-label={`Parecer da solicitação ${pedido.identificador}`}
                            value={parecer}
                            minLength={10}
                            maxLength={1000}
                            placeholder="Parecer (mínimo 10 caracteres)"
                            onChange={(evento) =>
                              setPareceres({ ...pareceres, [pedido.identificador]: evento.target.value })
                            }
                          />
                          <Button
                            size="sm"
                            variant="outline-danger"
                            onClick={() =>
                              decidir.mutate({ identificador: pedido.identificador, parecer: parecer.trim() })
                            }
                            disabled={decidir.isPending || parecer.trim().length < 10}
                          >
                            Indeferir
                          </Button>
                        </div>
                      </td>
                    </tr>
                  );
                })}
                {!pedidos.isLoading && pedidos.data?.length === 0 && (
                  <tr><td colSpan={5}>Não há solicitações pendentes.</td></tr>
                )}
              </tbody>
            </Table>
          </Card.Body>
        </Card>
      )}
    </main>
  );
}
