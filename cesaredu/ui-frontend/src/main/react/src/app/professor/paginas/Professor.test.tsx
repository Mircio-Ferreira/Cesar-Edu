import { screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { clienteConsultas } from '../../../d5';
import { destinoPadrao } from '../../aluno/exigir-servidor';
import { renderizarAplicacao } from '../../aluno/teste/apoio';
import type {
  AulaProfessor,
  ComentarioDaAula,
  CursoProfessor,
  MaterialProfessor,
  ModuloProfessor,
} from '../api/professor-api';

const PROFESSOR = {
  usuario: 'professor',
  autorizacoes: ['PROFESSOR'],
  nome: 'Roberto Lacerda',
  trilha: 'Gestão Pública',
};

function curso(parcial: Partial<CursoProfessor> = {}): CursoProfessor {
  return {
    identificador: 12,
    titulo: 'Atendimento ao Cidadão',
    descricao: 'Boas práticas',
    situacao: 'PUBLICADO',
    professorResponsavel: 'professor',
    quantidadeModulos: 3,
    quantidadeAulas: 11,
    duracaoMinutos: 180,
    quantidadeAlunos: 212,
    ...parcial,
  };
}

function modulo(parcial: Partial<ModuloProfessor> = {}): ModuloProfessor {
  return {
    identificador: 30,
    curso: 12,
    titulo: 'Fundamentos do atendimento',
    descricao: 'Conceitos',
    posicao: 1,
    quantidadeAulas: 3,
    duracaoMinutos: 45,
    ...parcial,
  };
}

function aula(parcial: Partial<AulaProfessor> = {}): AulaProfessor {
  return {
    identificador: 50,
    modulo: 30,
    titulo: 'Princípios do atendimento público',
    descricao: 'Eficiência',
    duracaoMinutos: 18,
    conteudo: 'https://video.exemplo.com/principios',
    posicao: 2,
    situacao: 'ATIVA',
    ...parcial,
  };
}

function material(parcial: Partial<MaterialProfessor> = {}): MaterialProfessor {
  return {
    identificador: 70,
    aula: 50,
    titulo: 'Guia de atendimento ao cidadão',
    descricao: 'Guia',
    tipo: 'ARQUIVO',
    referencia: 'abc',
    nomeArquivo: 'guia.pdf',
    tamanhoBytes: 2_516_582,
    ...parcial,
  };
}

function comentario(parcial: Partial<ComentarioDaAula> = {}): ComentarioDaAula {
  return {
    identificador: '90',
    aula: '50',
    autor: 'carlos',
    autorNome: 'Carlos Eduardo Menezes',
    comentarioPai: null,
    conteudo: 'A Libras é obrigatória em todos os setores?',
    editado: false,
    instante: new Date(Date.now() - 3 * 3_600_000).toISOString(),
    professor: false,
    quantidadeRespostas: 0,
    ...parcial,
  };
}

const lista = <T,>(projecoes: T[]) => Response.json({ resultado: { projecoes, total: projecoes.length } });
const prova = {
  identificador: '5',
  curso: '12',
  cursoTitulo: 'Atendimento ao Cidadão',
  notaCorte: 70,
  quantidadeQuestoes: 2,
};
const provaCompleta = {
  agregado: {
    identificador: '5',
    curso: '12',
    notaCorte: 70,
    questoes: [
      {
        enunciado: 'Qual princípio exige tratamento igual a todos?',
        alternativas: [
          { texto: 'Publicidade', correta: false },
          { texto: 'Impessoalidade', correta: true },
        ],
      },
    ],
  },
};

type Pedido = { caminho: string; metodo: string; corpo: unknown };
type Resposta = Response | ((pedido: Pedido) => Response);

/** Responde ao `fetch` pelo primeiro padrão que casa com o caminho completo (com a query) e registra os pedidos. */
function simular(respostas: [RegExp, Resposta][]) {
  const pedidos: Pedido[] = [];
  vi.stubGlobal(
    'fetch',
    vi.fn(async (caminho: string, opcoes?: RequestInit) => {
      const pedido: Pedido = {
        caminho,
        metodo: opcoes?.method ?? 'GET',
        corpo: typeof opcoes?.body === 'string' ? JSON.parse(opcoes.body) : opcoes?.body,
      };
      pedidos.push(pedido);
      const encontrada = respostas.find(([padrao]) => padrao.test(caminho));
      if (!encontrada) {
        return new Response(null, { status: 404 });
      }
      const resposta = encontrada[1];
      return typeof resposta === 'function' ? resposta(pedido) : resposta.clone();
    }),
  );
  return pedidos;
}

const AUTENTICACAO: [RegExp, Resposta] = [/\/backend\/autenticacao/, () => Response.json(PROFESSOR)];
const VAZIO = () => new Response(null, { status: 200 });

describe('Área do professor', () => {
  beforeEach(() => {
    clienteConsultas.clear();
  });
  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('manda o professor para os cursos dele depois do login', () => {
    expect(destinoPadrao(['PROFESSOR'])).toBe('/professor/cursos');
    expect(destinoPadrao(['SERVIDOR'])).toBe('/aluno/trilhas');
    expect(destinoPadrao(['GESTOR'])).toBe('/gestor/dashboard');
  });

  it('não deixa quem não é professor entrar na área do professor', async () => {
    simular([[/\/backend\/autenticacao/, () => Response.json({ usuario: 'ana', autorizacoes: ['SERVIDOR'] })]]);

    const roteador = renderizarAplicacao('/professor/cursos');

    await waitFor(() => expect(roteador.state.location.pathname).toBe('/inicio'));
  });

  it('mostra o nome e a trilha do professor na barra lateral', async () => {
    simular([AUTENTICACAO, [/\/backend\/cursos\/pesquisa/, () => lista([curso()])]]);

    renderizarAplicacao('/professor/cursos');

    expect(await screen.findByRole('heading', { name: 'Meus cursos' })).toBeInTheDocument();
    expect(screen.getByText('Roberto Lacerda')).toBeInTheDocument();
    expect(screen.getByText('Professor · Trilha Gestão Pública')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Meus cursos' })).toHaveClass('on');
  });

  describe('Meus cursos', () => {
    const cursos = [
      curso(),
      curso({ identificador: 13, titulo: 'Licitações e Contratos', situacao: 'RASCUNHO', quantidadeAlunos: 0, quantidadeModulos: 1, quantidadeAulas: 1 }),
      curso({ identificador: 14, titulo: 'Redação Oficial (2024)', situacao: 'ARQUIVADO', quantidadeAlunos: 97 }),
    ];

    it('lista os cursos com situação, contagens e alunos', async () => {
      simular([AUTENTICACAO, [/\/backend\/cursos\/pesquisa/, () => lista(cursos)]]);

      renderizarAplicacao('/professor/cursos');

      const linhas = await screen.findAllByRole('row');
      expect(within(linhas[1]!).getByText('3 módulos · 11 aulas')).toBeInTheDocument();
      expect(within(linhas[1]!).getByText('Publicado')).toBeInTheDocument();
      expect(within(linhas[1]!).getByText('212 alunos')).toBeInTheDocument();
      expect(within(linhas[2]!).getByText('1 módulo · 1 aula')).toBeInTheDocument();
      expect(within(linhas[2]!).getByText('Rascunho')).toBeInTheDocument();
      expect(within(linhas[2]!).getByText('—')).toBeInTheDocument();
      expect(within(linhas[3]!).getByText('Arquivado')).toBeInTheDocument();
      expect(within(linhas[3]!).getByText('97 alunos · com histórico')).toBeInTheDocument();
      expect(within(linhas[3]!).queryByRole('button', { name: 'Arquivar' })).toBeNull();
      expect(within(linhas[1]!).getByRole('link', { name: 'Abrir curso' })).toHaveAttribute(
        'href',
        '/professor/cursos/12',
      );
    });

    it('cria um curso tendo o professor como responsável', async () => {
      const pedidos = simular([
        AUTENTICACAO,
        [/\/backend\/cursos\/incluir/, VAZIO],
        [/\/backend\/cursos\/pesquisa/, () => lista(cursos)],
      ]);
      const usuario = userEvent.setup();
      renderizarAplicacao('/professor/cursos');

      await usuario.click(await screen.findByRole('button', { name: '+ Novo curso' }));
      const modal = screen.getByRole('dialog', { name: 'Novo curso' });
      expect(within(modal).getByText('Todo curso tem um professor responsável: você.')).toBeInTheDocument();
      expect(within(modal).getByRole('button', { name: 'Criar curso' })).toBeDisabled();
      await usuario.type(within(modal).getByLabelText('Título do curso'), 'Gestão de Contratos');
      await usuario.type(within(modal).getByLabelText('Descrição'), 'Resumo');
      await usuario.selectOptions(within(modal).getByLabelText('Situação'), 'PUBLICADO');
      await usuario.click(within(modal).getByRole('button', { name: 'Criar curso' }));

      await waitFor(() => expect(screen.queryByRole('dialog')).toBeNull());
      const envio = pedidos.find((p) => p.caminho.endsWith('/cursos/incluir'))!;
      expect(envio.corpo).toEqual({
        identificador: null,
        titulo: 'Gestão de Contratos',
        descricao: 'Resumo',
        situacao: 'PUBLICADO',
        professorResponsavel: 'professor',
      });
    });

    it('edita um curso, inclusive para arquivado, mantendo o responsável', async () => {
      const pedidos = simular([
        AUTENTICACAO,
        [/\/backend\/cursos\/12\/alterar/, VAZIO],
        [/\/backend\/cursos\/pesquisa/, () => lista(cursos)],
      ]);
      const usuario = userEvent.setup();
      renderizarAplicacao('/professor/cursos');

      const linha = (await screen.findAllByRole('row'))[1]!;
      await usuario.click(within(linha).getByRole('button', { name: 'Editar' }));
      const modal = screen.getByRole('dialog', { name: 'Editar curso' });
      expect(within(modal).getByLabelText('Título do curso')).toHaveValue('Atendimento ao Cidadão');
      expect(within(modal).getByRole('option', { name: 'Arquivado' })).toBeInTheDocument();
      await usuario.selectOptions(within(modal).getByLabelText('Situação'), 'ARQUIVADO');
      await usuario.click(within(modal).getByRole('button', { name: 'Salvar' }));

      await waitFor(() => expect(screen.queryByRole('dialog')).toBeNull());
      const envio = pedidos.find((p) => p.caminho.endsWith('/cursos/12/alterar'))!;
      expect(envio.corpo).toMatchObject({
        identificador: '12',
        situacao: 'ARQUIVADO',
        professorResponsavel: 'professor',
      });
    });

    it('arquiva o curso depois da confirmação', async () => {
      const pedidos = simular([
        AUTENTICACAO,
        [/\/backend\/cursos\/12\/remover/, VAZIO],
        [/\/backend\/cursos\/pesquisa/, () => lista(cursos)],
      ]);
      const usuario = userEvent.setup();
      renderizarAplicacao('/professor/cursos');

      const linha = (await screen.findAllByRole('row'))[1]!;
      await usuario.click(within(linha).getByRole('button', { name: 'Arquivar' }));
      const modal = screen.getByRole('dialog', { name: 'Arquivar curso?' });
      expect(within(modal).getByText(/preservam o histórico dos alunos/)).toBeInTheDocument();
      expect(pedidos.some((p) => p.caminho.endsWith('/remover'))).toBe(false);
      await usuario.click(within(modal).getByRole('button', { name: 'Arquivar curso' }));

      await waitFor(() =>
        expect(pedidos.some((p) => p.caminho.endsWith('/cursos/12/remover') && p.metodo === 'POST')).toBe(true),
      );
    });

    it('mostra o erro do backend em uma notificação', async () => {
      simular([
        AUTENTICACAO,
        [/\/backend\/cursos\/12\/remover/, () => Response.json({ mensagem: 'Curso inexistente' }, { status: 404 })],
        [/\/backend\/cursos\/pesquisa/, () => lista(cursos)],
      ]);
      const usuario = userEvent.setup();
      renderizarAplicacao('/professor/cursos');

      const linha = (await screen.findAllByRole('row'))[1]!;
      await usuario.click(within(linha).getByRole('button', { name: 'Arquivar' }));
      await usuario.click(
        within(screen.getByRole('dialog', { name: 'Arquivar curso?' })).getByRole('button', {
          name: 'Arquivar curso',
        }),
      );

      expect(await screen.findByText('Curso inexistente')).toBeInTheDocument();
    });
  });

  describe('Módulos do curso', () => {
    function simularModulos(extras: [RegExp, Resposta][] = [], provaDoCurso: unknown[] = [prova]) {
      return simular([
        AUTENTICACAO,
        ...extras,
        [/\/backend\/cursos\/pesquisa/, () => lista([curso()])],
        [/\/backend\/modulos\/pesquisa/, () => lista([modulo(), modulo({ identificador: 31, posicao: 3, titulo: 'Públicos específicos', quantidadeAulas: 0, duracaoMinutos: 0 })])],
        [/\/backend\/cesaredu\/prova\/pesquisa/, () => lista(provaDoCurso)],
      ]);
    }

    it('mostra os indicadores, os módulos em ordem e o card da prova', async () => {
      simularModulos();

      renderizarAplicacao('/professor/cursos/12');

      expect(await screen.findByRole('heading', { name: 'Atendimento ao Cidadão' })).toBeInTheDocument();
      expect(screen.getByText('Curso publicado · escolha um módulo para ver as aulas ou gerencie a prova do curso.')).toBeInTheDocument();
      expect(screen.getByText('Carga horária (soma das aulas)').nextSibling).toHaveTextContent('3 h');
      expect(screen.getByText('Alunos matriculados').nextSibling).toHaveTextContent('212');
      expect(screen.getByRole('heading', { name: 'Módulo 1 · Fundamentos do atendimento' })).toBeInTheDocument();
      expect(screen.getByText('3 aulas · 45 min')).toBeInTheDocument();
      expect(screen.getByText('Cadastrada')).toBeInTheDocument();
      expect(screen.getByText('2 questões · nota de corte de 70% · cada curso tem uma única prova')).toBeInTheDocument();
      expect(screen.getByRole('link', { name: 'Ver prova' })).toHaveAttribute('href', '/professor/cursos/12/prova');
      expect(screen.getAllByRole('link', { name: 'Abrir módulo' })[0]).toHaveAttribute('href', '/professor/cursos/12/modulos/30');
    });

    it('oferece criar a prova quando o curso não tem uma', async () => {
      simularModulos([], []);

      renderizarAplicacao('/professor/cursos/12');

      expect(await screen.findByText('Não criada')).toBeInTheDocument();
      expect(screen.getByText('Este curso ainda não tem prova · cada curso tem uma única prova')).toBeInTheDocument();
      expect(screen.getByRole('link', { name: 'Criar prova' })).toBeInTheDocument();
    });

    it('cria o módulo na próxima posição do curso', async () => {
      const pedidos = simularModulos([[/\/backend\/modulos\/incluir/, VAZIO]]);
      const usuario = userEvent.setup();
      renderizarAplicacao('/professor/cursos/12');

      await usuario.click(await screen.findByRole('button', { name: '+ Novo módulo' }));
      const modal = screen.getByRole('dialog', { name: 'Novo módulo' });
      expect(within(modal).getByText(/Módulo 4\) e a ordem não pode ser alterada/)).toBeInTheDocument();
      await usuario.type(within(modal).getByLabelText('Título'), 'Atendimento digital');
      await usuario.type(within(modal).getByLabelText('Descrição'), 'Canais online');
      await usuario.click(within(modal).getByRole('button', { name: 'Criar módulo' }));

      await waitFor(() => expect(screen.queryByRole('dialog')).toBeNull());
      expect(pedidos.find((p) => p.caminho.endsWith('/modulos/incluir'))!.corpo).toEqual({
        identificador: null,
        curso: '12',
        titulo: 'Atendimento digital',
        descricao: 'Canais online',
        posicao: 4,
      });
    });

    it('avisa que não exclui módulo com aulas e exclui o módulo vazio', async () => {
      const pedidos = simularModulos([[/\/backend\/modulos\/31\/excluir/, VAZIO]]);
      const usuario = userEvent.setup();
      renderizarAplicacao('/professor/cursos/12');

      const botoes = await screen.findAllByRole('button', { name: 'Excluir' });
      await usuario.click(botoes[0]!);
      const aviso = screen.getByRole('dialog', { name: 'Não é possível excluir' });
      expect(within(aviso).getByText('Este módulo possui aulas. Trate as aulas antes de excluí-lo.')).toBeInTheDocument();
      await usuario.click(within(aviso).getByRole('button', { name: 'Entendi' }));
      expect(pedidos.some((p) => p.caminho.includes('/excluir'))).toBe(false);

      await usuario.click(screen.getAllByRole('button', { name: 'Excluir' })[1]!);
      await usuario.click(
        within(screen.getByRole('dialog', { name: 'Excluir módulo?' })).getByRole('button', { name: 'Excluir módulo' }),
      );
      await waitFor(() => expect(pedidos.some((p) => p.caminho.endsWith('/modulos/31/excluir'))).toBe(true));
    });

    it('edita só o título e a descrição do módulo, mantendo a posição', async () => {
      const pedidos = simularModulos([[/\/backend\/modulos\/30\/alterar/, VAZIO]]);
      const usuario = userEvent.setup();
      renderizarAplicacao('/professor/cursos/12');

      await usuario.click((await screen.findAllByRole('button', { name: 'Editar' }))[0]!);
      const modal = screen.getByRole('dialog', { name: 'Editar módulo' });
      expect(within(modal).queryByText('Ordem automática')).toBeNull();
      await usuario.clear(within(modal).getByLabelText('Título'));
      await usuario.type(within(modal).getByLabelText('Título'), 'Novo título');
      await usuario.click(within(modal).getByRole('button', { name: 'Salvar' }));

      await waitFor(() => expect(screen.queryByRole('dialog')).toBeNull());
      expect(pedidos.find((p) => p.caminho.endsWith('/modulos/30/alterar'))!.corpo).toMatchObject({
        identificador: '30',
        titulo: 'Novo título',
        posicao: 1,
      });
    });
  });

  describe('Aulas do módulo', () => {
    function simularAulas(extras: [RegExp, Resposta][] = []) {
      return simular([
        AUTENTICACAO,
        ...extras,
        [/\/backend\/cursos\/pesquisa/, () => lista([curso()])],
        [/\/backend\/modulos\/pesquisa/, () => lista([modulo()])],
        [/\/backend\/aulas\/pesquisa/, () => lista([aula({ identificador: 49, posicao: 1, titulo: 'O servidor e o cidadão', duracaoMinutos: 12 }), aula()])],
      ]);
    }

    it('lista as aulas do módulo com a numeração do protótipo', async () => {
      simularAulas();

      renderizarAplicacao('/professor/cursos/12/modulos/30');

      expect(await screen.findByRole('heading', { name: 'Módulo 1 · Fundamentos do atendimento' })).toBeInTheDocument();
      expect(screen.getByText('Atendimento ao Cidadão · cada aula reúne materiais e comentários dos alunos.')).toBeInTheDocument();
      expect(screen.getByText('1.1')).toBeInTheDocument();
      expect(screen.getByText('1.2')).toBeInTheDocument();
      expect(screen.getByText('12 min')).toBeInTheDocument();
      expect(screen.getByText('Sobre exclusão')).toBeInTheDocument();
      expect(screen.getAllByRole('link', { name: 'Abrir aula' })[1]).toHaveAttribute('href', '/professor/cursos/12/modulos/30/aulas/50');
    });

    it('cria a aula na próxima posição e só aceita duração inteira e link HTTP', async () => {
      const pedidos = simularAulas([[/\/backend\/aulas\/incluir/, VAZIO]]);
      const usuario = userEvent.setup();
      renderizarAplicacao('/professor/cursos/12/modulos/30');

      await usuario.click(await screen.findByRole('button', { name: '+ Nova aula' }));
      const modal = screen.getByRole('dialog', { name: 'Nova aula' });
      expect(within(modal).getByText(/\(Aula 1\.3\) e a ordem não pode ser alterada/)).toBeInTheDocument();
      await usuario.type(within(modal).getByLabelText('Título'), 'Canais digitais');
      await usuario.type(within(modal).getByLabelText('Descrição'), 'Portal e aplicativo');
      await usuario.type(within(modal).getByLabelText('Conteúdo (link do vídeo)'), 'sem-protocolo');
      expect(within(modal).getByRole('button', { name: 'Criar aula' })).toBeDisabled();
      await usuario.clear(within(modal).getByLabelText('Conteúdo (link do vídeo)'));
      await usuario.type(within(modal).getByLabelText('Conteúdo (link do vídeo)'), 'https://video.exemplo.com/canais');
      await usuario.click(within(modal).getByRole('button', { name: 'Criar aula' }));

      await waitFor(() => expect(screen.queryByRole('dialog')).toBeNull());
      expect(pedidos.find((p) => p.caminho.endsWith('/aulas/incluir'))!.corpo).toEqual({
        identificador: null,
        modulo: '30',
        titulo: 'Canais digitais',
        descricao: 'Portal e aplicativo',
        duracaoMinutos: 15,
        conteudo: 'https://video.exemplo.com/canais',
        posicao: 3,
        situacao: 'ATIVA',
      });
    });

    it('exclui a aula depois da confirmação', async () => {
      const pedidos = simularAulas([[/\/backend\/aulas\/50\/remover/, VAZIO]]);
      const usuario = userEvent.setup();
      renderizarAplicacao('/professor/cursos/12/modulos/30');

      await usuario.click((await screen.findAllByRole('button', { name: 'Excluir' }))[1]!);
      const modal = screen.getByRole('dialog', { name: 'Excluir aula?' });
      expect(within(modal).getByText(/removidos definitivamente/)).toBeInTheDocument();
      await usuario.click(within(modal).getByRole('button', { name: 'Excluir aula' }));

      await waitFor(() => expect(pedidos.some((p) => p.caminho.endsWith('/aulas/50/remover'))).toBe(true));
    });
  });

  describe('Aula', () => {
    const respostaDoProfessor = comentario({
      identificador: '91',
      autor: 'professor',
      autorNome: 'Roberto Lacerda',
      comentarioPai: '90',
      conteudo: 'Apenas nos setores com atendimento direto.',
      professor: true,
      editado: true,
    });

    function simularAula(extras: [RegExp, Resposta][] = []) {
      return simular([
        AUTENTICACAO,
        ...extras,
        [/\/backend\/cursos\/pesquisa/, () => lista([curso()])],
        [/\/backend\/modulos\/pesquisa/, () => lista([modulo()])],
        [/\/backend\/aulas\/pesquisa/, () => lista([aula()])],
        [/\/backend\/materiais\/pesquisa/, () => lista([material(), material({ identificador: 71, titulo: 'Portal da Transparência', tipo: 'LINK_EXTERNO', referencia: 'https://t.exemplo.com', nomeArquivo: null, tamanhoBytes: null })])],
        [/\/backend\/cesaredu\/comentario\/pesquisa\?.*pai=90/, () => lista([respostaDoProfessor])],
        [/\/backend\/cesaredu\/comentario\/pesquisa/, () => lista([comentario({ quantidadeRespostas: 1 }), comentario({ identificador: '92', autor: 'professor', autorNome: 'Roberto Lacerda', conteudo: 'Bem-vindos à aula', professor: true })])],
      ]);
    }

    const URL_AULA = '/professor/cursos/12/modulos/30/aulas/50';

    it('mostra os detalhes da aula e os materiais com extensão e tamanho', async () => {
      simularAula();

      renderizarAplicacao(URL_AULA);

      expect(await screen.findByRole('heading', { name: '1.2 Princípios do atendimento público' })).toBeInTheDocument();
      expect(screen.getByText('Atendimento ao Cidadão · Módulo 1 · 18 min')).toBeInTheDocument();
      expect(screen.getByText('https://video.exemplo.com/principios')).toBeInTheDocument();
      expect(screen.getByRole('link', { name: 'Materiais (2)' })).toBeInTheDocument();
      expect(screen.getByRole('link', { name: 'Comentários (3)' })).toBeInTheDocument();
      expect(screen.getByText('PDF')).toBeInTheDocument();
      expect(screen.getByText('Arquivo · 2,4 MB')).toBeInTheDocument();
      expect(screen.getByText('LINK')).toBeInTheDocument();
      expect(screen.getByText('Link externo', { selector: '.small' })).toBeInTheDocument();
    });

    it('adiciona um link como material', async () => {
      const pedidos = simularAula([[/\/backend\/materiais\/incluir/, VAZIO]]);
      const usuario = userEvent.setup();
      renderizarAplicacao(URL_AULA);

      await screen.findByRole('heading', { name: 'Adicionar material' });
      await usuario.selectOptions(screen.getByLabelText('Tipo'), 'LINK_EXTERNO');
      await usuario.type(screen.getByLabelText('Título'), 'Decreto municipal');
      await usuario.type(screen.getByLabelText('Descrição'), 'Texto do decreto');
      expect(screen.getByRole('button', { name: 'Adicionar material' })).toBeDisabled();
      await usuario.type(screen.getByLabelText('Arquivo ou link'), 'https://recife.pe.gov.br/decreto');
      await usuario.click(screen.getByRole('button', { name: 'Adicionar material' }));

      await waitFor(() =>
        expect(pedidos.find((p) => p.caminho.endsWith('/materiais/incluir'))?.corpo).toEqual({
          identificador: null,
          aula: '50',
          titulo: 'Decreto municipal',
          descricao: 'Texto do decreto',
          tipo: 'LINK_EXTERNO',
          referencia: 'https://recife.pe.gov.br/decreto',
        }),
      );
    });

    it('envia o arquivo antes de gravar o material', async () => {
      const pedidos = simularAula([
        [/\/backend\/materiais\/arquivos/, () => Response.json({ referencia: 'ref-nova' })],
        [/\/backend\/materiais\/incluir/, VAZIO],
      ]);
      const usuario = userEvent.setup();
      renderizarAplicacao(URL_AULA);

      await screen.findByRole('heading', { name: 'Adicionar material' });
      await usuario.type(screen.getByLabelText('Título'), 'Slides');
      await usuario.type(screen.getByLabelText('Descrição'), 'Slides da aula');
      await usuario.upload(screen.getByLabelText('Arquivo ou link'), new File(['x'], 'slides.pdf', { type: 'application/pdf' }));
      await usuario.click(screen.getByRole('button', { name: 'Adicionar material' }));

      await waitFor(() => expect(pedidos.some((p) => p.caminho.endsWith('/materiais/incluir'))).toBe(true));
      expect(pedidos.findIndex((p) => p.caminho.endsWith('/arquivos'))).toBeLessThan(
        pedidos.findIndex((p) => p.caminho.endsWith('/materiais/incluir')),
      );
      expect(pedidos.find((p) => p.caminho.endsWith('/materiais/incluir'))!.corpo).toMatchObject({
        tipo: 'ARQUIVO',
        referencia: 'ref-nova',
      });
    });

    it('edita um material no mesmo formulário, mantendo o arquivo atual', async () => {
      const pedidos = simularAula([[/\/backend\/materiais\/70\/alterar/, VAZIO]]);
      const usuario = userEvent.setup();
      renderizarAplicacao(URL_AULA);

      await usuario.click((await screen.findAllByRole('button', { name: 'Editar' }))[0]!);
      expect(screen.getByRole('heading', { name: 'Editar material' })).toBeInTheDocument();
      expect(screen.getByText(/Arquivo atual: guia.pdf/)).toBeInTheDocument();
      await usuario.clear(screen.getByLabelText('Título'));
      await usuario.type(screen.getByLabelText('Título'), 'Guia revisado');
      await usuario.click(screen.getByRole('button', { name: 'Salvar material' }));

      await waitFor(() => expect(pedidos.some((p) => p.caminho.endsWith('/materiais/70/alterar'))).toBe(true));
      expect(pedidos.find((p) => p.caminho.endsWith('/materiais/70/alterar'))!.corpo).toMatchObject({
        identificador: '70',
        titulo: 'Guia revisado',
        tipo: 'ARQUIVO',
        referencia: 'abc',
      });
    });

    it('exclui um material depois da confirmação', async () => {
      const pedidos = simularAula([[/\/backend\/materiais\/71\/excluir/, VAZIO]]);
      const usuario = userEvent.setup();
      renderizarAplicacao(URL_AULA);

      const botoes = await screen.findAllByRole('button', { name: 'Excluir' });
      await usuario.click(botoes[1]!);
      const modal = screen.getByRole('dialog', { name: 'Excluir material?' });
      expect(within(modal).getByText('Depois de excluído, o conteúdo não será mais disponibilizado aos servidores.')).toBeInTheDocument();
      await usuario.click(within(modal).getByRole('button', { name: 'Excluir' }));

      await waitFor(() => expect(pedidos.some((p) => p.caminho.endsWith('/materiais/71/excluir'))).toBe(true));
    });

    it('mostra os comentários com o selo Professor, o editado e as ações só no que é do professor', async () => {
      simularAula();

      renderizarAplicacao(URL_AULA);

      expect(await screen.findByText('Carlos Eduardo Menezes')).toBeInTheDocument();
      expect(screen.getByText('A Libras é obrigatória em todos os setores?')).toBeInTheDocument();
      expect(screen.getAllByText('há 3 horas').length).toBeGreaterThan(0);
      expect(await screen.findByText('Apenas nos setores com atendimento direto.')).toBeInTheDocument();
      expect(screen.getAllByText('Professor', { selector: '.ce-badge' })).toHaveLength(2);
      expect(screen.getByText('editado')).toBeInTheDocument();
      expect(screen.getByRole('heading', { name: 'Dúvidas e comentários (3)' })).toBeInTheDocument();
      // Responder em todos (3); Editar e Excluir só nos dois do professor.
      expect(screen.getAllByRole('button', { name: 'Responder' })).toHaveLength(3);
      expect(screen.getAllByRole('button', { name: 'Editar' }).filter((b) => b.closest('.cm'))).toHaveLength(2);
      expect(screen.getAllByRole('button', { name: 'Excluir' }).filter((b) => b.closest('.cm'))).toHaveLength(2);
    });

    it('publica um comentário respeitando o limite de 1000 caracteres', async () => {
      const pedidos = simularAula([[/\/backend\/cesaredu\/comentario\/incluir/, VAZIO]]);
      const usuario = userEvent.setup();
      renderizarAplicacao(URL_AULA);

      const campo = await screen.findByLabelText('Novo comentário');
      expect(screen.getByRole('button', { name: 'Publicar comentário' })).toBeDisabled();
      await usuario.type(campo, '   ');
      expect(screen.getByRole('button', { name: 'Publicar comentário' })).toBeDisabled();
      await usuario.clear(campo);
      await usuario.type(campo, 'Material novo na aula.');
      expect(screen.getByText('22 / 1000 caracteres · não pode ficar em branco')).toBeInTheDocument();
      await usuario.click(screen.getByRole('button', { name: 'Publicar comentário' }));

      await waitFor(() => expect(pedidos.some((p) => p.caminho.endsWith('/comentario/incluir'))).toBe(true));
      expect(pedidos.find((p) => p.caminho.endsWith('/comentario/incluir'))!.corpo).toEqual({
        aula: '50',
        autor: 'professor',
        conteudo: 'Material novo na aula.',
        editado: false,
      });
    });

    it('responde a uma resposta como resposta do comentário pai (um único nível)', async () => {
      const pedidos = simularAula([[/\/backend\/cesaredu\/comentario\/incluir/, VAZIO]]);
      const usuario = userEvent.setup();
      renderizarAplicacao(URL_AULA);

      await screen.findByText('Apenas nos setores com atendimento direto.');
      const resposta = screen.getByText('Apenas nos setores com atendimento direto.').closest('.cm')!;
      await usuario.click(within(resposta as HTMLElement).getByRole('button', { name: 'Responder' }));
      const modal = screen.getByRole('dialog', { name: 'Responder comentário' });
      expect(within(modal).getByText('Apenas nos setores com atendimento direto.')).toBeInTheDocument();
      await usuario.type(within(modal).getByLabelText('Sua resposta'), 'Combinado!');
      await usuario.click(within(modal).getByRole('button', { name: 'Publicar resposta' }));

      await waitFor(() => expect(pedidos.some((p) => p.caminho.endsWith('/comentario/incluir'))).toBe(true));
      expect(pedidos.find((p) => p.caminho.endsWith('/comentario/incluir'))!.corpo).toMatchObject({
        comentarioPai: '90',
        conteudo: 'Combinado!',
      });
    });

    it('edita e exclui o comentário do próprio professor', async () => {
      const pedidos = simularAula([
        [/\/backend\/cesaredu\/comentario\/92\/alterar/, VAZIO],
        [/\/backend\/cesaredu\/comentario\/92\/excluir/, VAZIO],
      ]);
      const usuario = userEvent.setup();
      renderizarAplicacao(URL_AULA);

      await screen.findByText('Bem-vindos à aula');
      const proprio = screen.getByText('Bem-vindos à aula').closest('.cm') as HTMLElement;
      await usuario.click(within(proprio).getByRole('button', { name: 'Editar' }));
      const edicao = screen.getByRole('dialog', { name: 'Editar comentário' });
      expect(within(edicao).getByLabelText('Seu comentário')).toHaveValue('Bem-vindos à aula');
      await usuario.clear(within(edicao).getByLabelText('Seu comentário'));
      await usuario.type(within(edicao).getByLabelText('Seu comentário'), 'Bem-vindos!');
      await usuario.click(within(edicao).getByRole('button', { name: 'Salvar alteração' }));
      await waitFor(() => expect(pedidos.some((p) => p.caminho.endsWith('/92/alterar'))).toBe(true));
      expect(pedidos.find((p) => p.caminho.endsWith('/92/alterar'))!.corpo).toMatchObject({
        identificador: '92',
        autor: 'professor',
        conteudo: 'Bem-vindos!',
      });

      await usuario.click(within(proprio).getByRole('button', { name: 'Excluir' }));
      const exclusao = screen.getByRole('dialog', { name: 'Excluir comentário?' });
      expect(within(exclusao).getByText('Esta ação remove o comentário permanentemente.')).toBeInTheDocument();
      await usuario.click(within(exclusao).getByRole('button', { name: 'Confirmar exclusão' }));
      await waitFor(() => expect(pedidos.some((p) => p.caminho.endsWith('/92/excluir'))).toBe(true));
    });

    it('edita a aula e a exclui, voltando para as aulas do módulo', async () => {
      const pedidos = simularAula([
        [/\/backend\/aulas\/50\/alterar/, VAZIO],
        [/\/backend\/aulas\/50\/remover/, VAZIO],
      ]);
      const usuario = userEvent.setup();
      const roteador = renderizarAplicacao(URL_AULA);

      await usuario.click(await screen.findByRole('button', { name: 'Editar aula' }));
      const edicao = screen.getByRole('dialog', { name: 'Editar aula' });
      expect(within(edicao).getByLabelText('Link do vídeo')).toHaveValue('https://video.exemplo.com/principios');
      await usuario.clear(within(edicao).getByLabelText('Duração (min)'));
      await usuario.type(within(edicao).getByLabelText('Duração (min)'), '20');
      await usuario.click(within(edicao).getByRole('button', { name: 'Salvar' }));
      await waitFor(() => expect(pedidos.some((p) => p.caminho.endsWith('/aulas/50/alterar'))).toBe(true));
      expect(pedidos.find((p) => p.caminho.endsWith('/aulas/50/alterar'))!.corpo).toMatchObject({
        identificador: '50',
        duracaoMinutos: 20,
        posicao: 2,
      });

      await usuario.click(screen.getByRole('button', { name: 'Excluir aula' }));
      await usuario.click(
        within(screen.getByRole('dialog', { name: 'Excluir aula?' })).getByRole('button', { name: 'Excluir aula' }),
      );
      await waitFor(() => expect(roteador.state.location.pathname).toBe('/professor/cursos/12/modulos/30'));
    });
  });

  describe('Prova', () => {
    function simularProva(extras: [RegExp, Resposta][] = [], provas: unknown[] = [prova]) {
      return simular([
        AUTENTICACAO,
        ...extras,
        [/\/backend\/cursos\/pesquisa/, () => lista([curso()])],
        [/\/backend\/cesaredu\/prova\/pesquisa/, () => lista(provas)],
        [/\/backend\/cesaredu\/prova\/5\/alteracao/, () => Response.json(provaCompleta)],
        [/\/backend\/cesaredu\/prova\/5\/desempenho/, () => Response.json({ alunosQueFizeram: 148, aprovacaoPrimeiraTentativa: 68, mediaNotas: 84 })],
      ]);
    }

    it('mostra as questões com o gabarito, o critério de aprovação e o desempenho', async () => {
      simularProva();

      renderizarAplicacao('/professor/cursos/12/prova');

      expect(await screen.findByText('Qual princípio exige tratamento igual a todos?')).toBeInTheDocument();
      expect(screen.getByText('Atendimento ao Cidadão · cada curso possui uma única prova de múltipla escolha.')).toBeInTheDocument();
      expect(screen.getByText('Impessoalidade').closest('.alt')).toHaveClass('ok');
      expect(screen.getByText('Publicidade').closest('.alt')).not.toHaveClass('ok');
      expect(screen.getByText('Gabarito')).toBeInTheDocument();
      expect(screen.getByText('70%')).toBeInTheDocument();
      expect(screen.getByText('Prova criada')).toBeInTheDocument();
      expect(screen.getByText('Alunos que fizeram a prova').nextSibling).toHaveTextContent('148');
      expect(screen.getByText('Aprovação na 1ª tentativa').nextSibling).toHaveTextContent('68%');
      expect(screen.getByText('Média das notas').nextSibling).toHaveTextContent('8,4');
      expect(screen.getByRole('link', { name: 'Editar prova' })).toHaveAttribute('href', '/professor/cursos/12/prova/edicao');
    });

    it('mostra o estado sem prova com as regras e o convite para criar', async () => {
      simularProva([], []);

      renderizarAplicacao('/professor/cursos/12/prova');

      expect(await screen.findByRole('heading', { name: 'Este curso ainda não tem prova' })).toBeInTheDocument();
      expect(screen.getByText('Prova não criada')).toBeInTheDocument();
      expect(screen.getByText('Nota de corte acima de 50%')).toBeInTheDocument();
      expect(screen.getByRole('link', { name: 'Criar prova' })).toHaveAttribute('href', '/professor/cursos/12/prova/nova');
    });

    it('não mostra médias quando ninguém fez a prova', async () => {
      simular([
        AUTENTICACAO,
        [/\/backend\/cursos\/pesquisa/, () => lista([curso()])],
        [/\/backend\/cesaredu\/prova\/pesquisa/, () => lista([prova])],
        [/\/backend\/cesaredu\/prova\/5\/alteracao/, () => Response.json(provaCompleta)],
        [/\/backend\/cesaredu\/prova\/5\/desempenho/, () => Response.json({ alunosQueFizeram: 0, aprovacaoPrimeiraTentativa: 0, mediaNotas: 0 })],
      ]);

      renderizarAplicacao('/professor/cursos/12/prova');

      expect(await screen.findByText('Média das notas')).toBeInTheDocument();
      expect(screen.getByText('Aprovação na 1ª tentativa').nextSibling).toHaveTextContent('—');
      expect(screen.getByText('Média das notas').nextSibling).toHaveTextContent('—');
    });

    it('exclui a prova depois da confirmação', async () => {
      const pedidos = simularProva([[/\/backend\/cesaredu\/prova\/5\/excluir/, VAZIO]]);
      const usuario = userEvent.setup();
      renderizarAplicacao('/professor/cursos/12/prova');

      await usuario.click(await screen.findByRole('button', { name: 'Excluir prova' }));
      const modal = screen.getByRole('dialog', { name: 'Excluir prova?' });
      expect(within(modal).getByText(/As tentativas já realizadas pelos alunos continuam no histórico/)).toBeInTheDocument();
      await usuario.click(within(modal).getByRole('button', { name: 'Excluir prova' }));

      await waitFor(() => expect(pedidos.some((p) => p.caminho.endsWith('/prova/5/excluir'))).toBe(true));
    });

    it('cria a prova só quando todas as regras são cumpridas', async () => {
      const pedidos = simularProva([[/\/backend\/cesaredu\/prova\/incluir/, VAZIO]], []);
      const usuario = userEvent.setup();
      const roteador = renderizarAplicacao('/professor/cursos/12/prova/nova');

      await screen.findByRole('heading', { name: 'Criar prova' });
      const salvar = screen.getByRole('button', { name: 'Salvar prova' });
      expect(salvar).toBeDisabled();
      expect(screen.getByText('Pelo menos 1 questão completa')).toHaveClass('no');

      await usuario.type(screen.getByLabelText('Enunciado da questão 1'), 'Capital do Brasil?');
      await usuario.type(screen.getByLabelText('Alternativa A da questão 1'), 'São Paulo');
      await usuario.type(screen.getByLabelText('Alternativa B da questão 1'), 'Brasília');
      await usuario.type(screen.getByLabelText('Nota de corte (% de acertos)'), '50');
      expect(screen.getByText('Nota de corte acima de 50%')).toHaveClass('no');
      await usuario.clear(screen.getByLabelText('Nota de corte (% de acertos)'));
      await usuario.type(screen.getByLabelText('Nota de corte (% de acertos)'), '70');
      expect(screen.getByText('Exatamente 1 alternativa correta')).toHaveClass('no');
      expect(salvar).toBeDisabled();

      await usuario.click(screen.getAllByRole('button', { name: 'Marcar como correta' })[1]!);
      expect(screen.getByText('Gabarito')).toBeInTheDocument();
      expect(screen.getByText('Exatamente 1 alternativa correta')).not.toHaveClass('no');
      expect(salvar).toBeEnabled();
      await usuario.click(salvar);

      await waitFor(() => expect(pedidos.some((p) => p.caminho.endsWith('/prova/incluir'))).toBe(true));
      expect(pedidos.find((p) => p.caminho.endsWith('/prova/incluir'))!.corpo).toEqual({
        identificador: null,
        curso: '12',
        notaCorte: 70,
        questoes: [
          {
            enunciado: 'Capital do Brasil?',
            alternativas: [
              { texto: 'São Paulo', correta: false },
              { texto: 'Brasília', correta: true },
            ],
          },
        ],
      });
      await waitFor(() => expect(roteador.state.location.pathname).toBe('/professor/cursos/12/prova'));
    });

    it('adiciona e remove alternativas e questões', async () => {
      simularProva([], []);
      const usuario = userEvent.setup();
      renderizarAplicacao('/professor/cursos/12/prova/nova');

      await screen.findByRole('heading', { name: 'Criar prova' });
      expect(screen.queryByRole('button', { name: 'Remover' })).toBeNull();
      await usuario.click(screen.getByRole('button', { name: '+ Adicionar alternativa' }));
      expect(screen.getByLabelText('Alternativa C da questão 1')).toBeInTheDocument();
      expect(screen.getAllByRole('button', { name: 'Remover' })).toHaveLength(3);
      await usuario.click(screen.getAllByRole('button', { name: 'Remover' })[2]!);
      expect(screen.queryByLabelText('Alternativa C da questão 1')).toBeNull();

      await usuario.click(screen.getByRole('button', { name: '+ Adicionar questão' }));
      expect(screen.getByText('Questão 2')).toBeInTheDocument();
    });

    it('edita a prova já preenchida e envia o identificador', async () => {
      const pedidos = simularProva([[/\/backend\/cesaredu\/prova\/5\/alterar/, VAZIO]]);
      const usuario = userEvent.setup();
      renderizarAplicacao('/professor/cursos/12/prova/edicao');

      expect(await screen.findByRole('heading', { name: 'Editar prova' })).toBeInTheDocument();
      expect(screen.getByLabelText('Enunciado da questão 1')).toHaveValue('Qual princípio exige tratamento igual a todos?');
      expect(screen.getByLabelText('Nota de corte (% de acertos)')).toHaveValue('70');
      expect(screen.getByText('Gabarito')).toBeInTheDocument();
      expect(screen.getByText(/Alterar a nota de corte vale só para as próximas tentativas/)).toBeInTheDocument();
      await usuario.clear(screen.getByLabelText('Nota de corte (% de acertos)'));
      await usuario.type(screen.getByLabelText('Nota de corte (% de acertos)'), '80');
      await usuario.click(screen.getByRole('button', { name: 'Salvar alterações' }));

      await waitFor(() => expect(pedidos.some((p) => p.caminho.endsWith('/prova/5/alterar'))).toBe(true));
      expect(pedidos.find((p) => p.caminho.endsWith('/prova/5/alterar'))!.corpo).toMatchObject({
        identificador: '5',
        curso: '12',
        notaCorte: 80,
      });
    });

    it('volta para a tela da prova quando se tenta editar um curso sem prova', async () => {
      simularProva([], []);

      const roteador = renderizarAplicacao('/professor/cursos/12/prova/edicao');

      await waitFor(() => expect(roteador.state.location.pathname).toBe('/professor/cursos/12/prova'));
    });
  });
});
