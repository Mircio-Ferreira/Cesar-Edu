import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { createMemoryRouter } from 'react-router';
import { RouterProvider } from 'react-router/dom';
import { clienteConsultas } from '../d5';
import { FormatoRespostaApiInvalido } from './gestor/gestor-api';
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

function dashboardVazio() {
  return {
    trilhas: [{ identificador: '7', nome: 'Atendimento' }],
    cursos: [
      {
        identificador: '12',
        titulo: 'Serviço público',
        trilhaIdentificador: '7',
        trilha: 'Atendimento',
      },
    ],
    indicadores: {
      servidoresAtivos: 0,
      taxaConclusao: 0,
      aprovacaoPrimeiraTentativa: 0,
      evasao: 0,
    },
    horasConcluidasMes: 0,
    metaHorasMensais: 20,
    evolucao: [],
    resumoCursos: [],
    notasFinais: [],
    servidores: [],
    solicitacoesPendentes: [],
    comparativoTrilhas: [],
    visualizacoes: [],
  };
}

function dashboardComSolicitacao() {
  return {
    ...dashboardVazio(),
    servidores: [
      {
        identificador: '42',
        nome: 'João Servidor',
        secretaria: 'Secretaria de Atendimento',
        status: 'Não Iniciado',
        avancoTrilha: 0,
        notaFinal: 0,
        ultimoAcesso: null,
        estagnado: false,
      },
    ],
    solicitacoesPendentes: [
      {
        identificador: '9',
        servidor: 'João Servidor',
        trilha: 'Atendimento',
        justificativa: 'Formação necessária',
      },
    ],
  };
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

  it('leva o gestor autenticado ao dashboard ao abrir o início', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async (caminho: string) => {
        if (caminho === '/backend/autenticacao') {
          return Response.json({ usuario: '1', autorizacoes: ['GESTOR'] });
        }
        return Response.json(dashboardVazio());
      }),
    );

    const roteador = renderizar('/');

    expect(await screen.findByRole('heading', { name: 'Dashboard' })).toBeInTheDocument();
    expect(roteador.state.location.pathname).toBe('/gestor/dashboard');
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

    // Salvou a credencial: a sessão termina e a pessoa volta à tela de entrada para usar a credencial nova.
    expect(await screen.findByRole('heading', { name: 'Entrar' })).toBeInTheDocument();
    expect(roteador.state.location.pathname).toBe('/login');
    expect(roteador.state.location.search).toBe('');
    expect(
      await screen.findByText('Credencial alterada. Entre com a nova credencial.'),
    ).toBeInTheDocument();
    expect(fetchSimulado.mock.calls[1]![0]).toBe('/backend/cesaredu/usuario/trocar-credencial');
    expect(JSON.parse(String(fetchSimulado.mock.calls[1]![1]?.body))).toEqual({
      novaCredencial: 'nova-credencial',
    });
    expect(fetchSimulado.mock.calls[2]![0]).toBe('/backend/sair');
  });

  it('mostra o primeiro acesso no visual da tela de entrada e não deixa salvar credenciais diferentes', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async () =>
        Response.json({ usuario: '42', autorizacoes: ['SERVIDOR'], alteracaoCredencialPendente: true }),
      ),
    );
    const usuario = userEvent.setup();

    renderizar('/inicio');

    expect(
      await screen.findByRole('heading', { name: 'Troque sua credencial provisória' }),
    ).toBeInTheDocument();
    // Layout próprio, como o do login: sem a barra de navegação do restante da aplicação.
    expect(document.querySelector('.navbar-brand')).toBeNull();
    expect(document.querySelector('.auth')).not.toBeNull();
    const salvar = screen.getByRole('button', { name: 'Salvar nova credencial' });
    expect(salvar).toBeDisabled();
    await usuario.type(screen.getByLabelText('Nova credencial'), 'uma-credencial');
    await usuario.type(screen.getByLabelText('Confirme a nova credencial'), 'outra-credencial');

    expect(await screen.findByText('As credenciais não coincidem.')).toBeInTheDocument();
    expect(salvar).toBeDisabled();
  });

  it('manda para a página inicial quem abre o primeiro acesso sem credencial provisória', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async () => Response.json({ usuario: 'maria', autorizacoes: ['SERVIDOR'] })),
    );

    const roteador = renderizar('/trocar-credencial');

    await vi.waitFor(() => expect(roteador.state.location.pathname).toBe('/aluno/trilhas'));
  });

  it('abre a área do gestor com dashboard, avisos e cadastros, sem cursos/conteúdos', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async (caminho: string) => {
        if (caminho === '/backend/autenticacao') {
          return Response.json({ usuario: '1', autorizacoes: ['GESTOR'] });
        }
        if (caminho.startsWith('/backend/cesaredu/solicitacao-acesso-trilha/pendentes')) {
          return Response.json([]);
        }
        return Response.json(dashboardVazio());
      }),
    );

    renderizar('/gestor');

    expect(await screen.findByRole('heading', { name: 'Dashboard' })).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Cadastro de professor' })).toHaveAttribute(
      'href',
      '/gestor/professores',
    );
    expect(screen.getByRole('link', { name: 'Cadastro de aluno' })).toHaveAttribute(
      'href',
      '/gestor/alunos',
    );
    expect(screen.getByRole('link', { name: 'Avisos' })).toHaveAttribute('href', '/gestor/avisos');
    expect(screen.queryByText('Cursos e conteúdos')).not.toBeInTheDocument();
  });

  it('cadastra aluno na primeira trilha e apresenta a credencial provisória', async () => {
    const fetchSimulado = vi.fn(async (caminho: string, _requisicao?: RequestInit) => {
      if (caminho === '/backend/autenticacao') {
        return Response.json({ usuario: '1', autorizacoes: ['GESTOR'] });
      }
      if (caminho.startsWith('/backend/cesaredu/solicitacao-acesso-trilha/pendentes')) {
        return Response.json([]);
      }
      if (caminho === '/backend/cesaredu/matricula-trilha/cadastrar-servidor') {
        return Response.json({
          usuarioId: '42',
          vinculoId: '44',
          senhaProvisoria: 'senha-temporaria',
        });
      }
      return Response.json(dashboardVazio());
    });
    vi.stubGlobal('fetch', fetchSimulado);
    const usuario = userEvent.setup();

    renderizar('/gestor/alunos');

    await usuario.type(await screen.findByLabelText('Nome completo'), 'Servidor de teste');
    await usuario.type(screen.getByLabelText('CPF'), '52998224725');
    await usuario.type(screen.getByLabelText('E-mail institucional'), 'servidor@exemplo.org');
    await usuario.click(screen.getByRole('button', { name: 'Cadastrar aluno' }));

    expect(await screen.findByText('senha-temporaria')).toBeInTheDocument();
    expect(screen.getByText(/matrícula de trilha 44/)).toBeInTheDocument();
    const envio = fetchSimulado.mock.calls.find(
      ([caminho]) => caminho === '/backend/cesaredu/matricula-trilha/cadastrar-servidor',
    );
    expect(envio).toBeDefined();
    expect(JSON.parse(String(envio?.[1]?.body))).toEqual({
      nome: 'Servidor de teste',
      cpf: '52998224725',
      email: 'servidor@exemplo.org',
      trilha: '7',
    });
  });

  it('cadastra professor com vínculo automático à primeira trilha', async () => {
    const fetchSimulado = vi.fn(async (caminho: string, _requisicao?: RequestInit) => {
      if (caminho === '/backend/autenticacao') {
        return Response.json({ usuario: '1', autorizacoes: ['GESTOR'] });
      }
      if (caminho === '/backend/cesaredu/professor/cadastrar') {
        return Response.json({
          usuarioId: '50',
          vinculoId: '17',
          senhaProvisoria: 'senha-professor',
        });
      }
      return Response.json(dashboardVazio());
    });
    vi.stubGlobal('fetch', fetchSimulado);
    const usuario = userEvent.setup();

    renderizar('/gestor/professores');

    await usuario.type(await screen.findByLabelText('Nome completo'), 'Maria Professora');
    await usuario.type(screen.getByLabelText('CPF'), '52998224725');
    await usuario.type(screen.getByLabelText('E-mail institucional'), 'professora@exemplo.org');
    await usuario.click(screen.getByRole('button', { name: 'Cadastrar professor' }));

    expect(await screen.findByText('senha-professor')).toBeInTheDocument();
    const envio = fetchSimulado.mock.calls.find(
      ([caminho]) => caminho === '/backend/cesaredu/professor/cadastrar',
    );
    expect(JSON.parse(String(envio?.[1]?.body))).toEqual({
      nome: 'Maria Professora',
      cpf: '52998224725',
      email: 'professora@exemplo.org',
      trilha: '7',
    });
  });

  it('aprova uma solicitação de acesso pela API existente', async () => {
    const fetchSimulado = vi.fn(async (caminho: string, requisicao?: RequestInit) => {
      if (caminho === '/backend/autenticacao') {
        return Response.json({ usuario: '1', autorizacoes: ['GESTOR'] });
      }
      if (caminho.endsWith('/9/aprovar')) {
        return new Response(null, { status: 204 });
      }
      if (caminho.startsWith('/backend/cesaredu/solicitacao-acesso-trilha/pendentes')) {
        return Response.json([
          {
            identificador: '9',
            servidorId: '42',
            servidorNome: 'João Servidor',
            areasOrigem: ['Secretaria de Atendimento'],
            trilhaId: '7',
            trilhaNome: 'Tecnologia',
            justificativa: 'Formação necessária',
          },
        ]);
      }
      if (requisicao?.method === 'POST') {
        return new Response(null, { status: 204 });
      }
      return Response.json(dashboardComSolicitacao());
    });
    vi.stubGlobal('fetch', fetchSimulado);
    const usuario = userEvent.setup();

    renderizar('/gestor/homologacao');

    expect(await screen.findByText('João Servidor')).toBeInTheDocument();
    expect(screen.getByText('Área atual: Secretaria de Atendimento')).toBeInTheDocument();
    expect(screen.getByText(/Área solicitada: Tecnologia/)).toBeInTheDocument();
    await usuario.click(screen.getByRole('button', { name: 'Aprovar' }));
    await usuario.click(screen.getByRole('button', { name: 'Confirmar aprovação' }));

    await vi.waitFor(() => {
      expect(
        fetchSimulado.mock.calls.some(
          ([caminho, requisicao]) =>
            caminho.endsWith('/9/aprovar') && requisicao?.method === 'POST',
        ),
      ).toBe(true);
    });
  });

  it('exige parecer de dez caracteres para indeferir uma solicitação', async () => {
    const fetchSimulado = vi.fn(async (caminho: string, requisicao?: RequestInit) => {
      if (caminho === '/backend/autenticacao') {
        return Response.json({ usuario: '1', autorizacoes: ['GESTOR'] });
      }
      if (caminho.endsWith('/9/rejeitar')) {
        return new Response(null, { status: 204 });
      }
      if (caminho.startsWith('/backend/cesaredu/solicitacao-acesso-trilha/pendentes')) {
        return Response.json([
          {
            identificador: '9',
            servidorId: '42',
            servidorNome: 'João Servidor',
            areasOrigem: ['Secretaria de Atendimento'],
            trilhaId: '7',
            trilhaNome: 'Tecnologia',
            justificativa: 'Formação necessária',
          },
        ]);
      }
      if (requisicao?.method === 'POST') {
        return new Response(null, { status: 204 });
      }
      return Response.json(dashboardComSolicitacao());
    });
    vi.stubGlobal('fetch', fetchSimulado);
    const usuario = userEvent.setup();

    renderizar('/gestor/homologacao');

    expect(await screen.findByText('João Servidor')).toBeInTheDocument();
    await usuario.click(screen.getByRole('button', { name: 'Indeferir' }));
    const parecer = screen.getByLabelText('Justificativa do indeferimento');
    expect(screen.getByRole('button', { name: 'Confirmar indeferimento' })).toBeDisabled();
    await usuario.type(parecer, 'Motivo suficiente para indeferir');
    await usuario.click(screen.getByRole('button', { name: 'Confirmar indeferimento' }));

    await vi.waitFor(() => {
      const envio = fetchSimulado.mock.calls.find(([caminho]) => caminho.endsWith('/9/rejeitar'));
      expect(envio?.[1]?.method).toBe('POST');
      expect(JSON.parse(String(envio?.[1]?.body))).toEqual({
        parecer: 'Motivo suficiente para indeferir',
      });
    });
  });

  it('exibe erro explícito se o backend não devolver a lista de pendências', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async (caminho: string) => {
        if (caminho === '/backend/autenticacao') {
          return Response.json({ usuario: '1', autorizacoes: ['GESTOR'] });
        }
        return Response.json(dashboardVazio());
      }),
    );

    renderizar('/gestor/homologacao');

    expect(await screen.findByRole('alert')).toHaveTextContent(
      new FormatoRespostaApiInvalido(
        'O backend devolveu dados incompatíveis ao carregar as solicitações pendentes. Atualize o serviço e tente novamente.',
      ).message,
    );
    expect(
      screen.queryByRole('heading', { name: 'Não foi possível concluir a operação.' }),
    ).not.toBeInTheDocument();
  });

  it('mantém o legado de contas redirecionado ao novo cadastro de professor', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async (caminho: string) => {
        if (caminho === '/backend/autenticacao') {
          return Response.json({ usuario: '1', autorizacoes: ['GESTOR'] });
        }
        if (caminho.startsWith('/backend/cesaredu/solicitacao-acesso-trilha/pendentes')) {
          return Response.json([]);
        }
        return Response.json(dashboardVazio());
      }),
    );
    const roteador = renderizar('/gestor/contas');

    expect(
      await screen.findByRole('heading', { name: 'Cadastro de professor' }),
    ).toBeInTheDocument();
    expect(roteador.state.location.pathname).toBe('/gestor/professores');
  });

  it('redireciona usuários sem perfil gestor ao tentar acessar o cadastro', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async () => Response.json({ usuario: 'maria', autorizacoes: ['SERVIDOR'] })),
    );

    const roteador = renderizar('/gestor/alunos');

    expect(
      await screen.findByRole('heading', { name: 'Bem-vindo ao Cesaredu' }),
    ).toBeInTheDocument();
    expect(roteador.state.location.pathname).toBe('/inicio');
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

    await vi.waitFor(() => expect(roteador.state.location.pathname).toBe('/'), { timeout: 4000 });
    expect(roteador.state.location.search).toBe('');
  });
});
