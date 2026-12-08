import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { createMemoryRouter } from 'react-router';
import { RouterProvider } from 'react-router/dom';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { clienteConsultas } from '../../d5';
import { rotas } from '../rotas';

function renderizar(caminho: string) {
  const roteador = createMemoryRouter(rotas, { initialEntries: [caminho] });
  render(
    <QueryClientProvider client={clienteConsultas}>
      <RouterProvider router={roteador} />
    </QueryClientProvider>,
  );
  return roteador;
}

/** Sem cabeçalho Authorization o backend responde 401; com ele, devolve a conta do perfil informado. */
function backendComConta(autorizacoes: string[]) {
  vi.stubGlobal(
    'fetch',
    vi.fn(async (_caminho: string, opcoes?: RequestInit) => {
      const cabecalhos = new Headers(opcoes?.headers);
      return cabecalhos.has('Authorization')
        ? Response.json({ usuario: '1', autorizacoes })
        : new Response(null, { status: 401 });
    }),
  );
}

async function entrar() {
  const usuario = userEvent.setup();
  await usuario.type(await screen.findByLabelText('Usuário'), 'conta');
  await usuario.type(screen.getByLabelText('Senha'), 'senha');
  await usuario.click(screen.getByRole('button', { name: /Entrar/ }));
}

describe('Login com retorno', () => {
  beforeEach(() => clienteConsultas.clear());
  afterEach(() => vi.unstubAllGlobals());

  it('leva o gestor ao dashboard quando o retorno é de uma área de servidor', async () => {
    backendComConta(['GESTOR']);

    const roteador = renderizar('/login?retorno=%2Faluno%2Ftrilhas');
    await entrar();

    await vi.waitFor(() => expect(roteador.state.location.pathname).toBe('/gestor/dashboard'));
  });

  it('mantém o retorno quando a área é do perfil de quem entrou', async () => {
    backendComConta(['GESTOR']);

    const roteador = renderizar('/login?retorno=%2Fgestor%2Fhomologacao');
    await entrar();

    await vi.waitFor(() => expect(roteador.state.location.pathname).toBe('/gestor/homologacao'));
  });
});
