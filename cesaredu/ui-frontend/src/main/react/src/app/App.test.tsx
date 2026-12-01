import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { createMemoryRouter } from 'react-router';
import { RouterProvider } from 'react-router/dom';
import { clienteConsultas } from '../d5';
import { rotas } from './rotas';

function renderizar(caminho: string) {
  const roteador = createMemoryRouter(rotas, { initialEntries: [caminho] });
  render(
    <QueryClientProvider client={clienteConsultas}>
      <RouterProvider router={roteador} />
    </QueryClientProvider>,
  );
  return roteador;
}

describe('App', () => {
  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('envia o usuário anônimo para o login', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async () => new Response(null, { status: 401 })),
    );

    const roteador = renderizar('/inicio');

    expect(await screen.findByRole('heading', { name: 'Entrar' })).toBeInTheDocument();
    expect(roteador.state.location.pathname).toBe('/login');
    expect(roteador.state.location.search).toBe('?retorno=%2Finicio');
    // O login tem layout próprio, sem a barra de navegação do restante da aplicação.
    expect(document.querySelector('.navbar-brand')).toBeNull();
  });

  it('mostra o início para o usuário autenticado', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async () => Response.json({ usuario: 'maria' })),
    );

    renderizar('/');

    expect(await screen.findByText('maria')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Sair' })).toBeInTheDocument();
  });

  it('leva para a página inicial ao sair', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async (caminho: string) =>
        caminho.startsWith('/backend/sair')
          ? new Response(null, { status: 204 })
          : Response.json({ usuario: 'maria' }),
      ),
    );
    const usuario = userEvent.setup();

    const roteador = renderizar('/inicio');
    await usuario.click(await screen.findByRole('button', { name: 'Sair' }));

    await vi.waitFor(() => expect(roteador.state.location.pathname).toBe('/'));
    expect(roteador.state.location.search).toBe('');
  });

  it('exige a troca da credencial provisória antes de liberar a navegação', async () => {
    const fetchSimulado = vi.fn(async (_caminho: string, _opcoes?: RequestInit) =>
      Response.json({
        usuario: '42',
        autorizacoes: ['SERVIDOR'],
        alteracaoCredencialPendente: true,
      }),
    );
    vi.stubGlobal('fetch', fetchSimulado);
    const usuario = userEvent.setup();

    const roteador = renderizar('/inicio');

    expect(
      await screen.findByRole('heading', { name: 'Troque sua credencial provisória' }),
    ).toBeInTheDocument();
    expect(roteador.state.location.pathname).toBe('/trocar-credencial');
    await usuario.type(screen.getByLabelText('Nova credencial'), 'nova-credencial');
    await usuario.type(screen.getByLabelText('Confirme a nova credencial'), 'nova-credencial');
    await usuario.click(screen.getByRole('button', { name: 'Salvar nova credencial' }));

    expect(
      await screen.findByRole('heading', { name: 'Bem-vindo ao Cesaredu' }),
    ).toBeInTheDocument();
    expect(roteador.state.location.pathname).toBe('/inicio');
    expect(fetchSimulado).toHaveBeenCalledTimes(2);
    expect(fetchSimulado.mock.calls[1]![0]).toBe('/backend/cesaredu/usuario/trocar-credencial');
    expect(JSON.parse(String(fetchSimulado.mock.calls[1]![1]?.body))).toEqual({
      novaCredencial: 'nova-credencial',
    });
  });

  it('exibe o cadastro de contas da trilha somente ao gestor', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async () => Response.json({ usuario: '1', autorizacoes: ['GESTOR'] })),
    );

    renderizar('/gestor/contas');

    expect(await screen.findByRole('heading', { name: 'Contas da trilha' })).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: 'Cadastrar professor' })).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: 'Cadastrar servidor' })).toBeInTheDocument();
  });

  it('cadastra servidor e apresenta a credencial provisória recebida uma única vez', async () => {
    const fetchSimulado = vi.fn(async (caminho: string) =>
      caminho === '/backend/autenticacao'
        ? Response.json({ usuario: '1', autorizacoes: ['GESTOR'] })
        : Response.json({
            usuarioId: '42',
            vinculoId: '13',
            senhaProvisoria: 'senha-temporaria',
          }),
    );
    vi.stubGlobal('fetch', fetchSimulado);
    const usuario = userEvent.setup();

    renderizar('/gestor/contas');

    expect(await screen.findByRole('heading', { name: 'Contas da trilha' })).toBeInTheDocument();
    const nomes = screen.getAllByLabelText('Nome');
    const cpfs = screen.getAllByLabelText('CPF');
    const emails = screen.getAllByLabelText('E-mail');
    const trilhas = screen.getAllByLabelText('Identificador da trilha');
    await usuario.type(nomes[1]!, 'Servidor de teste');
    await usuario.type(cpfs[1]!, '12345678901');
    await usuario.type(emails[1]!, 'servidor@exemplo.org');
    await usuario.type(trilhas[1]!, '13');
    await usuario.click(screen.getByRole('button', { name: 'Cadastrar servidor' }));

    expect(await screen.findByText('senha-temporaria')).toBeInTheDocument();
    expect(screen.getByText('Identificador do vínculo/matrícula: 13')).toBeInTheDocument();
    expect(fetchSimulado.mock.calls[1]![0]).toBe(
      '/backend/cesaredu/matricula-trilha/cadastrar-servidor',
    );
  });

  it('redireciona usuários sem perfil gestor para o início ao acessar contas', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async () => Response.json({ usuario: 'maria', autorizacoes: ['SERVIDOR'] })),
    );

    const roteador = renderizar('/gestor/contas');

    expect(
      await screen.findByRole('heading', { name: 'Bem-vindo ao Cesaredu' }),
    ).toBeInTheDocument();
    expect(roteador.state.location.pathname).toBe('/inicio');
  });
});
