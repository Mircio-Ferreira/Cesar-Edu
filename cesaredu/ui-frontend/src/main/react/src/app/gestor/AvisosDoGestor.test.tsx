import { screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { clienteConsultas } from '../../d5';
import { json, renderizarAplicacao, simularBackend } from '../aluno/teste/apoio';

const GESTOR = { usuario: '7', nome: 'Marina Souza', autorizacoes: ['GESTOR'] };
const TRILHA = { trilha: '4', nome: 'atendimento', gestorNome: 'Marina Souza' };

function aviso(parcial: Record<string, unknown> = {}) {
  return {
    identificador: '2',
    trilha: '4',
    gestor: '7',
    conteudo: 'Prazo do Módulo 2 estendido.',
    instante: '2026-10-14T13:30:00Z',
    atualizadoEm: null,
    editado: false,
    gestorNome: 'Marina Souza',
    ...parcial,
  };
}

describe('Avisos do gestor', () => {
  beforeEach(() => {
    clienteConsultas.clear();
  });

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  function backend(extra: Record<string, () => Response> = {}, avisos = [aviso()]) {
    return simularBackend({
      '/backend/autenticacao': () => json(GESTOR),
      '/backend/cesaredu/minha-trilha': () => json([TRILHA]),
      '/backend/cesaredu/aviso/feed': () => json({ avisos }),
      ...extra,
    });
  }

  it('mostra o feed da trilha com o selo de editado, a data e para quem é visível', async () => {
    backend({}, [
      aviso(),
      aviso({
        identificador: '1',
        conteudo: 'A aula síncrona começa às 14h.',
        instante: '2026-10-12T12:00:00Z',
        atualizadoEm: '2026-10-13T12:12:00Z',
        editado: true,
      }),
    ]);

    renderizarAplicacao('/gestor/avisos');

    expect(await screen.findByRole('heading', { name: 'Feed da Trilha (2 avisos ativos)' })).toBeInTheDocument();
    expect(screen.getAllByText('Gestor da Trilha')).toHaveLength(2);
    expect(screen.getAllByText('editado')).toHaveLength(1);
    expect(screen.getByText(/^Publicado em \d{2}\/\d{2}\/\d{4} às \d{2}:\d{2} · editado em /)).toBeInTheDocument();
    expect(screen.getAllByText('Visível para: Alunos da Trilha atendimento')).toHaveLength(2);
    expect(screen.getAllByRole('button', { name: 'Editar' })).toHaveLength(2);
    expect(screen.getByRole('link', { name: 'Avisos' })).toHaveClass('on');
  });

  it('só libera o botão com o texto de 1 a 2000 caracteres e publica o aviso na trilha do gestor', async () => {
    const fetchSimulado = backend({
      '/backend/cesaredu/aviso/incluir': () => new Response(null, { status: 200 }),
    });
    const usuario = userEvent.setup();

    renderizarAplicacao('/gestor/avisos');
    const publicar = await screen.findByRole('button', { name: 'Publicar no Feed' });

    expect(screen.getByText('0 / 2000 caracteres')).toBeInTheDocument();
    expect(publicar).toBeDisabled();
    await usuario.type(screen.getByLabelText('Novo aviso'), '   ');
    expect(publicar).toBeDisabled();
    await usuario.clear(screen.getByLabelText('Novo aviso'));
    await usuario.type(screen.getByLabelText('Novo aviso'), 'Inscrições abertas');
    expect(screen.getByText('18 / 2000 caracteres')).toBeInTheDocument();
    expect(publicar).toBeEnabled();

    await usuario.click(publicar);

    const chamada = fetchSimulado.mock.calls.find(([caminho]) => caminho.endsWith('/aviso/incluir'));
    expect(JSON.parse(String(chamada?.[1]?.body))).toEqual({
      trilha: '4',
      gestor: '7',
      conteudo: 'Inscrições abertas',
    });
    expect(await screen.findByLabelText('Novo aviso')).toHaveValue('');
  });

  it('não deixa publicar mais de 2000 caracteres', async () => {
    backend();
    const usuario = userEvent.setup();

    renderizarAplicacao('/gestor/avisos');
    await usuario.click(await screen.findByLabelText('Novo aviso'));
    await usuario.paste('a'.repeat(2001));

    expect(screen.getByText('2001 / 2000 caracteres')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Publicar no Feed' })).toBeDisabled();
  });

  it('edita o aviso e envia só o texto novo, mantendo a trilha e o gestor', async () => {
    const fetchSimulado = backend({
      '/backend/cesaredu/aviso/2/alterar': () => new Response(null, { status: 200 }),
    });
    const usuario = userEvent.setup();

    renderizarAplicacao('/gestor/avisos');
    await usuario.click(await screen.findByRole('button', { name: 'Editar' }));
    const modal = screen.getByRole('dialog', { name: 'Editar aviso' });
    expect(within(modal).getByLabelText('Texto do aviso')).toHaveValue('Prazo do Módulo 2 estendido.');
    expect(within(modal).getByText(/passa a exibir o selo “editado”/)).toBeInTheDocument();
    await usuario.clear(within(modal).getByLabelText('Texto do aviso'));
    await usuario.type(within(modal).getByLabelText('Texto do aviso'), 'Prazo até sexta.');
    await usuario.click(within(modal).getByRole('button', { name: 'Salvar alteração' }));

    const chamada = fetchSimulado.mock.calls.find(([caminho]) => caminho.endsWith('/aviso/2/alterar'));
    expect(JSON.parse(String(chamada?.[1]?.body))).toEqual({
      identificador: '2',
      trilha: '4',
      gestor: '7',
      conteudo: 'Prazo até sexta.',
    });
    await vi.waitFor(() => expect(screen.queryByRole('dialog')).not.toBeInTheDocument());
  });

  it('pede confirmação antes de excluir e cancela sem excluir', async () => {
    const fetchSimulado = backend({
      '/backend/cesaredu/aviso/2/excluir': () => new Response(null, { status: 200 }),
    });
    const usuario = userEvent.setup();

    renderizarAplicacao('/gestor/avisos');
    await usuario.click(await screen.findByRole('button', { name: 'Excluir' }));
    let modal = screen.getByRole('dialog', { name: 'Excluir aviso?' });
    expect(within(modal).getByText(/removerá permanentemente este comunicado do feed de todos os alunos/)).toBeInTheDocument();
    await usuario.click(within(modal).getByRole('button', { name: 'Cancelar' }));
    expect(fetchSimulado.mock.calls.some(([caminho]) => caminho.endsWith('/excluir'))).toBe(false);

    await usuario.click(screen.getByRole('button', { name: 'Excluir' }));
    modal = screen.getByRole('dialog', { name: 'Excluir aviso?' });
    await usuario.click(within(modal).getByRole('button', { name: 'Confirmar exclusão' }));

    await vi.waitFor(() =>
      expect(fetchSimulado.mock.calls.some(([caminho]) => caminho.endsWith('/aviso/2/excluir'))).toBe(true),
    );
    await vi.waitFor(() => expect(screen.queryByRole('dialog')).not.toBeInTheDocument());
  });

  it('mostra o erro do backend quando a publicação é recusada', async () => {
    backend({
      '/backend/cesaredu/aviso/incluir': () =>
        json({ mensagem: 'Somente o gestor responsável pela trilha gerencia os avisos dela' }, 403),
    });
    const usuario = userEvent.setup();

    renderizarAplicacao('/gestor/avisos');
    await usuario.type(await screen.findByLabelText('Novo aviso'), 'Aviso');
    await usuario.click(screen.getByRole('button', { name: 'Publicar no Feed' }));

    expect(await screen.findByText(/Somente o gestor responsável pela trilha/)).toBeInTheDocument();
  });

  it('avisa quando a trilha ainda não tem avisos', async () => {
    backend({}, []);

    renderizarAplicacao('/gestor/avisos');

    expect(await screen.findByText('Você ainda não publicou avisos nesta trilha.')).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: 'Feed da Trilha (0 avisos ativos)' })).toBeInTheDocument();
  });

  it('avisa o gestor que não é responsável por nenhuma trilha', async () => {
    backend({ '/backend/cesaredu/minha-trilha': () => json([]) });

    renderizarAplicacao('/gestor/avisos');

    expect(await screen.findByRole('alert')).toHaveTextContent('Seu perfil não é responsável por nenhuma trilha.');
    expect(screen.queryByRole('button', { name: 'Publicar no Feed' })).not.toBeInTheDocument();
  });
});
