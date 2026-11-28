import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useEffect, useMemo, useState, type FormEvent } from 'react';
import { Button, Form, Modal, Spinner } from 'react-bootstrap';
import { chamarApi, mensagemErro, useAutenticacao } from '../../d5';
import './conteudo.css';

type SituacaoCurso = 'RASCUNHO' | 'PUBLICADO' | 'ARQUIVADO';
type SituacaoAula = 'ATIVA' | 'DESATIVADA';
type TipoMaterial = 'ARQUIVO' | 'LINK_EXTERNO' | 'VIDEO_COMPLEMENTAR';
interface Curso {
  identificador: number;
  titulo: string;
  descricao: string;
  situacao: SituacaoCurso;
  professorResponsavel: string;
}
interface Modulo {
  identificador: number;
  curso: number;
  titulo: string;
  descricao: string;
  posicao: number;
}
interface Aula {
  identificador: number;
  modulo: number;
  titulo: string;
  descricao: string;
  duracaoMinutos: number;
  conteudo: string;
  posicao: number;
  situacao: SituacaoAula;
}
interface Material {
  identificador: number;
  aula: number;
  titulo: string;
  descricao: string;
  tipo: TipoMaterial;
  referencia: string;
}
interface Resultado<T> {
  resultado: { projecoes: T[]; total: number };
}
type Entidade = 'curso' | 'modulo' | 'aula' | 'material';
type Item = Curso | Modulo | Aula | Material;
const endpoints: Record<Entidade, string> = {
  curso: 'cursos',
  modulo: 'modulos',
  aula: 'aulas',
  material: 'materiais',
};

async function pesquisar<T>(recurso: string, filtro = ''): Promise<T[]> {
  const separador = filtro ? '&' : '';
  const resposta = await chamarApi<Resultado<T>>(
    `/backend/${recurso}/pesquisa?${filtro}${separador}tamanhoPagina=1000`,
  );
  return resposta.resultado.projecoes;
}

export function Conteudo() {
  const cliente = useQueryClient();
  const { usuario, autorizacoes } = useAutenticacao();
  const podeGerenciar =
    autorizacoes.includes('PROFESSOR') || autorizacoes.includes('ADMINISTRADOR');
  const [cursoId, setCursoId] = useState<number | null>(null);
  const [moduloId, setModuloId] = useState<number | null>(null);
  const [aulaId, setAulaId] = useState<number | null>(null);
  const [edicao, setEdicao] = useState<{ tipo: Entidade; item?: Item } | null>(null);
  const [erro, setErro] = useState<string | null>(null);

  const cursos = useQuery({ queryKey: ['cursos'], queryFn: () => pesquisar<Curso>('cursos') });
  const modulos = useQuery({
    queryKey: ['modulos', cursoId],
    enabled: cursoId !== null,
    queryFn: () => pesquisar<Modulo>('modulos', `curso=${cursoId}&ordenacao=POSICAO`),
  });
  const aulas = useQuery({
    queryKey: ['aulas', moduloId],
    enabled: moduloId !== null,
    queryFn: () => pesquisar<Aula>('aulas', `modulo=${moduloId}&ordenacao=POSICAO`),
  });
  const materiais = useQuery({
    queryKey: ['materiais', aulaId],
    enabled: aulaId !== null,
    queryFn: () => pesquisar<Material>('materiais', `aula=${aulaId}&ordenacao=TITULO`),
  });

  useEffect(() => {
    if (cursoId === null && cursos.data?.length) setCursoId(cursos.data[0]!.identificador);
  }, [cursoId, cursos.data]);
  useEffect(() => {
    setModuloId(modulos.data?.[0]?.identificador ?? null);
  }, [cursoId, modulos.data]);
  useEffect(() => {
    setAulaId(aulas.data?.[0]?.identificador ?? null);
  }, [moduloId, aulas.data]);

  const curso = cursos.data?.find((item) => item.identificador === cursoId);
  const modulo = modulos.data?.find((item) => item.identificador === moduloId);
  const aula = aulas.data?.find((item) => item.identificador === aulaId);
  const excluir = useMutation({
    mutationFn: async ({ tipo, item }: { tipo: Entidade; item: Item }) => {
      const acao = tipo === 'curso' || tipo === 'aula' ? 'remover' : 'excluir';
      await chamarApi(`/backend/${endpoints[tipo]}/${item.identificador}/${acao}`, {
        method: 'POST',
      });
    },
    onSuccess: async () => {
      setErro(null);
      await cliente.invalidateQueries();
    },
    onError: (e) => setErro(mensagemErro(e)),
  });
  function confirmarExclusao(tipo: Entidade, item: Item) {
    if (window.confirm(`Deseja remover “${item.titulo}”?`)) excluir.mutate({ tipo, item });
  }
  const carregando =
    cursos.isLoading || modulos.isLoading || aulas.isLoading || materiais.isLoading;

  return (
    <main className="conteudo-page">
      <section className="conteudo-hero">
        <div className="container py-4 py-lg-5">
          <div className="d-flex flex-column flex-md-row justify-content-between gap-3 align-items-md-end">
            <div>
              <span className="eyebrow">Área do professor</span>
              <h1>Gestão de cursos e conteúdos</h1>
              <p>Estruture a jornada de aprendizagem do curso ao material complementar.</p>
            </div>
            {podeGerenciar && (
              <Button className="btn-accent" onClick={() => setEdicao({ tipo: 'curso' })}>
                + Novo curso
              </Button>
            )}
          </div>
        </div>
      </section>
      <div className="container py-4">
        {erro && (
          <div className="alert alert-danger" role="alert">
            {erro}
          </div>
        )}
        {carregando && (
          <div className="text-center py-5">
            <Spinner />
            <span className="visually-hidden">Carregando</span>
          </div>
        )}
        {!carregando && (
          <div className="content-grid">
            <Painel
              titulo="Cursos"
              itens={cursos.data ?? []}
              selecionado={cursoId}
              selecionar={setCursoId}
              novo={podeGerenciar ? () => setEdicao({ tipo: 'curso' }) : undefined}
              editar={podeGerenciar ? (item) => setEdicao({ tipo: 'curso', item }) : undefined}
              excluir={podeGerenciar ? (item) => confirmarExclusao('curso', item) : undefined}
              vazio="Nenhum curso cadastrado."
              detalhe={(item) =>
                `${(item as Curso).situacao} · ${(item as Curso).professorResponsavel}`
              }
            />
            <Painel
              titulo="Módulos"
              subtitulo={curso?.titulo}
              itens={modulos.data ?? []}
              selecionado={moduloId}
              selecionar={setModuloId}
              novo={podeGerenciar && curso ? () => setEdicao({ tipo: 'modulo' }) : undefined}
              editar={podeGerenciar ? (item) => setEdicao({ tipo: 'modulo', item }) : undefined}
              excluir={podeGerenciar ? (item) => confirmarExclusao('modulo', item) : undefined}
              vazio="Selecione um curso ou crie o primeiro módulo."
              detalhe={(item) => `Módulo ${(item as Modulo).posicao}`}
            />
            <Painel
              titulo="Aulas"
              subtitulo={modulo?.titulo}
              itens={aulas.data ?? []}
              selecionado={aulaId}
              selecionar={setAulaId}
              novo={podeGerenciar && modulo ? () => setEdicao({ tipo: 'aula' }) : undefined}
              editar={podeGerenciar ? (item) => setEdicao({ tipo: 'aula', item }) : undefined}
              excluir={podeGerenciar ? (item) => confirmarExclusao('aula', item) : undefined}
              vazio="Selecione um módulo ou crie a primeira aula."
              detalhe={(item) =>
                `${(item as Aula).duracaoMinutos} min · ${(item as Aula).situacao}`
              }
            />
            <Painel
              titulo="Materiais"
              subtitulo={aula?.titulo}
              itens={materiais.data ?? []}
              selecionado={null}
              selecionar={() => undefined}
              novo={podeGerenciar && aula ? () => setEdicao({ tipo: 'material' }) : undefined}
              editar={podeGerenciar ? (item) => setEdicao({ tipo: 'material', item }) : undefined}
              excluir={podeGerenciar ? (item) => confirmarExclusao('material', item) : undefined}
              abrir={(item) => {
                const material = item as Material;
                if (material.tipo === 'ARQUIVO') {
                  window.location.assign(`/backend/materiais/${material.identificador}/arquivo`);
                } else {
                  window.open(material.referencia, '_blank', 'noopener,noreferrer');
                }
              }}
              vazio="Selecione uma aula ou adicione um material."
              detalhe={(item) => (item as Material).tipo.replaceAll('_', ' ')}
            />
          </div>
        )}
      </div>
      {edicao && (
        <Formulario
          tipo={edicao.tipo}
          item={edicao.item}
          curso={curso}
          modulo={modulo}
          aula={aula}
          professor={usuario ?? ''}
          fechar={() => setEdicao(null)}
          salvo={async () => {
            setEdicao(null);
            setErro(null);
            await cliente.invalidateQueries();
          }}
          falhou={setErro}
        />
      )}
    </main>
  );
}

function Painel({
  titulo,
  subtitulo,
  itens,
  selecionado,
  selecionar,
  novo,
  editar,
  excluir,
  abrir,
  vazio,
  detalhe,
}: {
  titulo: string;
  subtitulo?: string;
  itens: Item[];
  selecionado: number | null;
  selecionar: (id: number) => void;
  novo?: () => void;
  editar?: (item: Item) => void;
  excluir?: (item: Item) => void;
  abrir?: (item: Item) => void;
  vazio: string;
  detalhe: (item: Item) => string;
}) {
  return (
    <section className="content-panel">
      <header>
        <div>
          <h2>{titulo}</h2>
          {subtitulo && <small>{subtitulo}</small>}
        </div>
        {novo && (
          <button
            className="icon-add"
            onClick={novo}
            aria-label={`Adicionar ${titulo.toLowerCase()}`}
          >
            +
          </button>
        )}
      </header>
      <div className="panel-list">
        {itens.length === 0 && <p className="empty-state">{vazio}</p>}
        {itens.map((item) => (
          <article
            key={item.identificador}
            className={selecionado === item.identificador ? 'selected' : ''}
            onClick={() => selecionar(item.identificador)}
          >
            <div className="item-copy">
              <strong>{item.titulo}</strong>
              <span>{detalhe(item)}</span>
            </div>
            <div className="item-actions">
              {abrir && (
                <button
                  aria-label={`Abrir ${item.titulo}`}
                  onClick={(e) => {
                    e.stopPropagation();
                    abrir(item);
                  }}
                >
                  Abrir
                </button>
              )}
              {editar && (
                <button
                  aria-label={`Editar ${item.titulo}`}
                  onClick={(e) => {
                    e.stopPropagation();
                    editar(item);
                  }}
                >
                  Editar
                </button>
              )}
              {excluir && (
                <button
                  className="danger"
                  aria-label={`Excluir ${item.titulo}`}
                  onClick={(e) => {
                    e.stopPropagation();
                    excluir(item);
                  }}
                >
                  Excluir
                </button>
              )}
            </div>
          </article>
        ))}
      </div>
    </section>
  );
}

function Formulario({
  tipo,
  item,
  curso,
  modulo,
  aula,
  professor,
  fechar,
  salvo,
  falhou,
}: {
  tipo: Entidade;
  item?: Item;
  curso?: Curso;
  modulo?: Modulo;
  aula?: Aula;
  professor: string;
  fechar: () => void;
  salvo: () => void;
  falhou: (erro: string) => void;
}) {
  const inicial = useMemo(
    () => ({
      titulo: item?.titulo ?? '',
      descricao: item?.descricao ?? '',
      situacao: ('situacao' in (item ?? {})
        ? (item as Curso | Aula).situacao
        : tipo === 'curso'
          ? 'RASCUNHO'
          : 'ATIVA') as string,
      posicao: 'posicao' in (item ?? {}) ? String((item as Modulo | Aula).posicao) : '',
      duracaoMinutos:
        'duracaoMinutos' in (item ?? {}) ? String((item as Aula).duracaoMinutos) : '30',
      conteudo: 'conteudo' in (item ?? {}) ? (item as Aula).conteudo : 'https://',
      tipoMaterial: 'tipo' in (item ?? {}) ? (item as Material).tipo : 'LINK_EXTERNO',
      referencia: 'referencia' in (item ?? {}) ? (item as Material).referencia : 'https://',
    }),
    [item, tipo],
  );
  const [dados, setDados] = useState(inicial);
  const [enviando, setEnviando] = useState(false);
  const [arquivo, setArquivo] = useState<File | null>(null);
  const rotulo = { curso: 'curso', modulo: 'módulo', aula: 'aula', material: 'material' }[tipo];
  function campo(nome: keyof typeof dados, valor: string) {
    setDados((atual) => ({ ...atual, [nome]: valor }));
  }
  async function enviar(evento: FormEvent) {
    evento.preventDefault();
    setEnviando(true);
    const identificador = item ? String(item.identificador) : null;
    let corpo: unknown;
    if (tipo === 'curso')
      corpo = {
        identificador,
        titulo: dados.titulo,
        descricao: dados.descricao,
        situacao: dados.situacao,
        professorResponsavel: (item as Curso | undefined)?.professorResponsavel ?? professor,
      };
    else if (tipo === 'modulo')
      corpo = {
        identificador,
        curso: String((item as Modulo | undefined)?.curso ?? curso?.identificador),
        titulo: dados.titulo,
        descricao: dados.descricao,
        posicao: Number(dados.posicao),
      };
    else if (tipo === 'aula')
      corpo = {
        identificador,
        modulo: String((item as Aula | undefined)?.modulo ?? modulo?.identificador),
        titulo: dados.titulo,
        descricao: dados.descricao,
        duracaoMinutos: Number(dados.duracaoMinutos),
        conteudo: dados.conteudo,
        posicao: Number(dados.posicao),
        situacao: dados.situacao,
      };
    else
      corpo = {
        identificador,
        aula: String((item as Material | undefined)?.aula ?? aula?.identificador),
        titulo: dados.titulo,
        descricao: dados.descricao,
        tipo: dados.tipoMaterial,
        referencia: dados.referencia,
      };
    try {
      if (tipo === 'material' && dados.tipoMaterial === 'ARQUIVO') {
        if (!arquivo && !item) throw new Error('Selecione um arquivo.');
        if (arquivo) {
          const formulario = new FormData();
          formulario.append(
            'aula',
            String((item as Material | undefined)?.aula ?? aula?.identificador),
          );
          formulario.append('arquivo', arquivo);
          const resposta = await chamarApi<{ referencia: string }>('/backend/materiais/arquivos', {
            method: 'POST',
            corpo: formulario,
          });
          corpo = { ...(corpo as object), referencia: resposta.referencia };
        }
      }
      await chamarApi(
        `/backend/${endpoints[tipo]}/${item ? `${item.identificador}/alterar` : 'incluir'}`,
        { method: 'POST', corpo },
      );
      await salvo();
    } catch (e) {
      falhou(
        e instanceof Error && e.message === 'Selecione um arquivo.' ? e.message : mensagemErro(e),
      );
      setEnviando(false);
    }
  }
  return (
    <Modal show onHide={fechar} centered>
      <Form onSubmit={enviar}>
        <Modal.Header closeButton>
          <Modal.Title>
            {item ? 'Editar' : 'Novo'} {rotulo}
          </Modal.Title>
        </Modal.Header>
        <Modal.Body>
          <Form.Group className="mb-3">
            <Form.Label>Título</Form.Label>
            <Form.Control
              required
              maxLength={150}
              value={dados.titulo}
              onChange={(e) => campo('titulo', e.target.value)}
            />
          </Form.Group>
          <Form.Group className="mb-3">
            <Form.Label>Descrição</Form.Label>
            <Form.Control
              as="textarea"
              rows={3}
              required
              maxLength={1000}
              value={dados.descricao}
              onChange={(e) => campo('descricao', e.target.value)}
            />
          </Form.Group>
          {(tipo === 'modulo' || tipo === 'aula') && (
            <Form.Group className="mb-3">
              <Form.Label>Posição</Form.Label>
              <Form.Control
                type="number"
                min={1}
                required
                value={dados.posicao}
                onChange={(e) => campo('posicao', e.target.value)}
              />
            </Form.Group>
          )}
          {tipo === 'curso' && (
            <Form.Group>
              <Form.Label>Situação</Form.Label>
              <Form.Select
                value={dados.situacao}
                onChange={(e) => campo('situacao', e.target.value)}
              >
                <option>RASCUNHO</option>
                <option>PUBLICADO</option>
                {item && <option>ARQUIVADO</option>}
              </Form.Select>
            </Form.Group>
          )}
          {tipo === 'aula' && (
            <>
              <Form.Group className="mb-3">
                <Form.Label>Duração (minutos)</Form.Label>
                <Form.Control
                  type="number"
                  min={1}
                  required
                  value={dados.duracaoMinutos}
                  onChange={(e) => campo('duracaoMinutos', e.target.value)}
                />
              </Form.Group>
              <Form.Group>
                <Form.Label>URL do conteúdo</Form.Label>
                <Form.Control
                  type="url"
                  required
                  value={dados.conteudo}
                  onChange={(e) => campo('conteudo', e.target.value)}
                />
              </Form.Group>
            </>
          )}
          {tipo === 'material' && (
            <>
              <Form.Group className="mb-3">
                <Form.Label>Tipo</Form.Label>
                <Form.Select
                  value={dados.tipoMaterial}
                  onChange={(e) => campo('tipoMaterial', e.target.value)}
                >
                  <option value="LINK_EXTERNO">Link externo</option>
                  <option value="VIDEO_COMPLEMENTAR">Vídeo complementar</option>
                  <option value="ARQUIVO">Arquivo</option>
                </Form.Select>
              </Form.Group>
              {dados.tipoMaterial === 'ARQUIVO' ? (
                <Form.Group>
                  <Form.Label>{item ? 'Substituir arquivo (opcional)' : 'Arquivo'}</Form.Label>
                  <Form.Control
                    type="file"
                    required={!item}
                      onChange={(e) =>
                        setArquivo((e.target as HTMLInputElement).files?.[0] ?? null)
                      }
                  />
                  <Form.Text>Máximo de 10 MB.</Form.Text>
                </Form.Group>
              ) : (
                <Form.Group>
                  <Form.Label>Link</Form.Label>
                  <Form.Control
                    type="url"
                    required
                    value={dados.referencia}
                    onChange={(e) => campo('referencia', e.target.value)}
                  />
                </Form.Group>
              )}
            </>
          )}
        </Modal.Body>
        <Modal.Footer>
          <Button variant="outline-secondary" onClick={fechar}>
            Cancelar
          </Button>
          <Button className="btn-accent" type="submit" disabled={enviando}>
            {enviando ? 'Salvando…' : 'Salvar'}
          </Button>
        </Modal.Footer>
      </Form>
    </Modal>
  );
}
