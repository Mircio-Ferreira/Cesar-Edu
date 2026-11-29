import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen } from '@testing-library/react';
import { createMemoryRouter } from 'react-router';
import { RouterProvider } from 'react-router/dom';
import { clienteConsultas } from '../../../d5';
import { rotas } from '../../rotas';

function renderizar(caminho: string) {
  const roteador = createMemoryRouter(rotas, { initialEntries: [caminho] });
  render(
    <QueryClientProvider client={clienteConsultas}>
      <RouterProvider router={roteador} />
    </QueryClientProvider>,
  );
  return roteador;
}

describe('Tela inicial e login', () => {
  beforeEach(() => {
    // O roteador de rotas.tsx é criado na importação e pode ter guardado uma sessão anônima.
    clienteConsultas.clear();
  });

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('mostra a tela inicial, sem a barra de navegação, para quem não tem sessão', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async () => new Response(null, { status: 401 })),
    );

    renderizar('/');

    expect(
      await screen.findByRole('heading', { name: 'Formação contínua para quem serve a cidade.' }),
    ).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: 'Sou servidor' })).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: 'Sou professor' })).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: 'Sou gestor' })).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Entrar como servidor' })).toHaveAttribute(
      'href',
      '/login',
    );
    expect(document.querySelector('.navbar-brand')).toBeNull();
  });

  it('leva quem já tem sessão para a plataforma', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async () => Response.json({ usuario: 'maria' })),
    );

    const roteador = renderizar('/');

    expect(await screen.findByText('maria')).toBeInTheDocument();
    expect(roteador.state.location.pathname).toBe('/inicio');
  });

  it('mostra o login no visual do protótipo, com o caminho de volta para o início', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async () => new Response(null, { status: 401 })),
    );

    renderizar('/login');

    expect(await screen.findByRole('heading', { name: 'Entrar' })).toBeInTheDocument();
    expect(screen.getByLabelText('Usuário')).toBeInTheDocument();
    expect(screen.getByLabelText('Senha')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: '← Voltar para o início' })).toHaveAttribute(
      'href',
      '/',
    );
  });
});
