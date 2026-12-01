# Plano de funcionalidade de avisos — MIRCIO-F3

**Responsável:** Mircio Ferreira dos Santos Neto
**Perfil:** Gestor (publica) e Aluno (lê)
**Complexidade:** Fácil
**Subdomínio:** cesaredu
**Padrão de projeto:** Iterator (ver [padrao-projeto.md](../padrao-projeto.md))
**Fonte da especificação:** [funcionalidades.md](../funcionalidades.md)
**Planos de referência:** [prova](plano-de-funcionalidade-de-prova.md) e [comentários](plano-de-funcionalidade-de-comentario.md) (mesmas etapas e mesmas lições)
**Branch:** `funcionalidade_avisos_mircio`

## 1. Funcionalidade

O gestor da trilha cria, pesquisa, altera e exclui avisos em formato de feed, direcionados aos alunos (servidores) com vínculo ativo na trilha.

**Entidades:** Gestor, Aluno, TrilhaDeAprendizagem, Aviso (a especificação chama o conceito de `Notificacao`, mas o nome já pertence à Amanda: ver a seção 3)

### Regras de negócio

| RN | Regra | Complexidade |
|---|---|---|
| RN1 | Apenas o gestor responsável pela trilha cria, edita ou exclui os avisos dela. | Baixa |
| RN2 | O conteúdo tem de 1 a 2.000 caracteres válidos e não pode ser só espaços. | Baixa |
| RN3 | O aviso é exibido exclusivamente a alunos com vínculo ativo na trilha. | Média |
| RN4 | O gestor pode editar o aviso. O feed é atualizado e exibe "editado" com a data da última atualização. | Média |
| RN5 | Excluir remove permanentemente o aviso da visualização dos alunos. | Baixa |

## 2. Situação atual do repositório

- `docs/cesaredu/context-map.cml` tem um rascunho do agregado `Aviso` (trilha, gestor, conteúdo, `editado`), sem serviço nem repositório.
- Já existem os blocos de que a F3 depende, feitos pelo Eric: `TrilhaDeAprendizagem` (com o gestor responsável), `AcessoGestorTrilha` (diz se o usuário autenticado é o gestor responsável pela trilha), `MatriculaTrilha` (com `existeAtivaPorServidorETrilha`, o vínculo ativo do aluno) e `Usuario`. A conta de demonstração `gestor@cesaredu.local` (senha `gestor`) é criada na inicialização.
- A Amanda já usa o agregado `Notificacao` (mensagem de até 500 caracteres para um destinatário, com `lida`) na AMANDA-F1.
- Não existe código, cenário nem tabela de aviso. A F2 é a referência de estilo para o Iterator e para as sobrescritas do D5.

## 3. Decisões de projeto

| Tema | Decisão |
|---|---|
| Nome do agregado | `Aviso`, e não uma extensão da `Notificacao` da Amanda: as regras são diferentes (2.000 caracteres, trilha em vez de destinatário, edição com data). O context map já tinha esse rascunho. |
| Campos | `identificador`, `trilha`, `gestor` (o autor, o usuário autenticado), `conteudo`, `instante` (publicação) e `atualizadoEm` (opcional). |
| "Editado" (RN4) | Não é um campo: é derivado. O aviso é "editado" quando `atualizadoEm` está presente, e a data da última atualização é o próprio `atualizadoEm`. Assim não há estado incoerente, e o JSON do cliente não precisa de um `boolean` (o Jackson recusa `boolean` ausente, como aconteceu nos comentários). |
| RN1 | `AcessoGestorTrilha.responsavel(trilha)`: o papel `GESTOR` e ser o gestor da trilha. Cria, edita e exclui quem é o gestor responsável pela trilha do aviso. |
| RN3 | Lê o aviso o gestor responsável pela trilha ou o aluno (`SERVIDOR`) com vínculo ativo na trilha (`IMatriculaTrilhaRepositorio.existeAtivaPorServidorETrilha`). Professores e gestores de outras trilhas não leem. |
| Iterator | `FeedDeAvisos` (`Iterable<Aviso>`) e `IteradorDeAvisos`: os avisos da trilha, do mais recente ao mais antigo. Montado pelo serviço (`feed(trilha)`) a partir de `IAvisoRepositorio.listarPorTrilha`, já com a checagem da RN3. |
| Sobrescritas do D5 | Como na F2: `incluir` grava a data com o `Clock`, e `alterar` aplica só o novo conteúdo e define `atualizadoEm`. `excluir` usa a ação herdada. |
| Banco | Tabela `AVI_AVISO` (prefixo livre): `TDA_ID` (trilha) e `USU_ID` (gestor) como chaves estrangeiras, porque o gestor é uma conta persistida. |
| API | As ações padrão do D5, a pesquisa paginada por trilha (obrigatória) e o endpoint `GET feed`, que devolve o feed pelo Iterator. |
| Frontend | Fica para depois, como nas funcionalidades anteriores. |

## 4. Etapas de implementação

Um commit por etapa, na branch `funcionalidade_avisos_mircio`. O `push` só depois que todas estiverem prontas: entre a etapa 4 e a 7, o `ui-backend` não monta (o D5 registra o `AvisoServico` sozinho e o repositório só existe na etapa 7).

- [x] **Etapa 1 — Especificar funcionalidade:** ajustar `funcionalidades.md` (entidade `Aviso`, RN1 a RN5 com a leitura do vínculo e a data de atualização) e `padrao-projeto.md` (`FeedDeAvisos`).
- [x] **Etapa 2 — Cenários BDD:** `aviso.feature`, com cenários positivos e negativos para cada regra, e a pasta `cenarios-teste/` com a rastreabilidade.
- [x] **Etapa 3 — Context map:** `Aviso` completado com `instante`, `atualizadoEm` (opcional, no lugar do `editado`), `AvisoRepository` (com `listarPorTrilha`) e `AvisoServico`. Validado com `validated without errors`. `FeedDeAvisos` e `IteradorDeAvisos` ficam só no código, como `Discussao` e o `IteradorDeComentarios`.
- [x] **Etapa 4 — Domínio:** `AvisoIdentificador`, `Aviso` (RN2 no construtor; "editado" derivado de `atualizadoEm`), `FeedDeAvisos` e `IteradorDeAvisos` (do mais recente ao mais antigo), `AvisoServico` (RN1 com `AcessoGestorTrilha`, RN3 com o vínculo ativo do `MatriculaTrilha`, RN4; `incluir` e `alterar` sobrescritos como na F2) e `IAvisoRepositorio`. Compila com `mvn compile` (inclui o NullAway).
- [x] **Etapa 5 — Testes:** `AvisoStepDefinitions` com Cucumber e Mockito (repositórios em memória e relógio controlado). Todos os `.feature` do módulo rodados: 199 cenários, todos passando (167 dos outros e 32 dos avisos). Teste de sanidade: liberar a leitura do feed para todos e inverter a ordem do feed fez 5 cenários falharem.
- [x] **Etapa 6 — Banco:** `AVI_AVISO` no `projeto.dbml` (`TDA_ID`, `USU_ID` do gestor, `AVI_CONTEUDO` com 2000, `AVI_INSTANTE` e `AVI_ATUALIZADO_EM` opcional, com índice em `TDA_ID` e `AVI_INSTANTE`). Conferido com `dbml2sql` 10.1.1: 23 tabelas, com as chaves estrangeiras e o índice esperados, e prefixos sem repetição.
- [x] **Etapa 7 — Infraestrutura:** `AvisoJpa` (trilha e gestor com `@ManyToOne(fetch = LAZY)`), `AvisoJpaRepositorio` (com `listarPorTrilha`, do mais recente ao mais antigo) e `AvisoRepositorio` (identificador que não é número é tratado como inexistente). `AvisoRepositorioTest` com `@DataJpaTest`, 7 testes. Com o repositório presente, o `ui-backend` voltou a montar: 115 testes de infraestrutura e 60 do `ui-backend` passam.
- [x] **Etapa 8 — Backend:**
  - `aplicacao`: `AvisoProjecao` (com `editado` e a data da última atualização), `AvisoOrdenacao`, `AvisoConsulta` (trilha obrigatória), `AvisoAplicacaoServico` e a interface do repositório.
  - `infraestrutura`: `AvisoAplicacaoRepositorio` e a consulta JPQL, restrita pela RN3 (gestor responsável pela trilha ou aluno com vínculo ativo, conforme o papel do usuário); sem ordenação informada, do mais recente ao mais antigo. `AvisoAplicacaoRepositorioTest`, 8 testes.
  - `ui-backend`: `AvisoControlador` em `/backend/cesaredu/aviso` com Swagger, mais o endpoint `GET feed?trilha=`, que devolve o feed pelo `FeedDeAvisos`; atributo `aviso` em `AutenticacaoRecurso` e `AutenticacaoControlador`, sem remover o dos outros membros. `AvisoControladorTest` (MockMvc, segurança real e banco em memória), 7 testes: o gestor publica, edita e exclui, e os alunos leem o feed; aluno com vínculo inativo, aluno sem vínculo, professor e gestor de outra trilha recebem 403; só o gestor responsável publica; conteúdo fora do limite e pesquisa sem trilha (422); aviso novo nunca é publicado como editado; autorizações em `/backend/autenticacao`; documentação OpenAPI.
  - Detalhe da API: um campo `editado` enviado no corpo é ignorado (o "editado" é derivado de `atualizadoEm`), e o corpo do `incluir` não precisa de nenhum `boolean`.
- [x] **Etapa 9 — Frontend:** a leitura do feed pelo servidor (tela Avisos e mural de Trilhas) e a tela do gestor (`/gestor/avisos`: publicar, editar e excluir), conforme o [plano da tela de avisos do gestor](plano-da-tela-de-avisos-do-gestor.md).
- [ ] **Fechamento:** `mvn clean test -pl '!ui-frontend'` no terminal, registro do uso de IA e `push`.

## 5. Rastreabilidade prevista

| Regra | Onde é aplicada |
|---|---|
| RN1 | `AvisoServico.criarAutorizacoes` e `validarInclusao`, com `AcessoGestorTrilha` |
| RN2 | Construtor de `Aviso` |
| RN3 | `AvisoServico.feed` e `criarAutorizacoes` (buscar), e a consulta do repositório de aplicação |
| RN4 | `Aviso.editar` e `AvisoServico.alterar` |
| RN5 | Ação `excluir` herdada, com a autorização do gestor responsável |

## 6. Lições dos planos anteriores que valem aqui

- Frases dos passos do Cucumber com redação própria, para não repetir as de outros membros.
- Não usar `boolean` primitivo no construtor que o Jackson preenche: ele recusa o campo ausente.
- O teste de API com MockMvc pega o que o teste de repositório não pega.
- Consultar um identificador inexistente responde 403, porque o framework confere a autorização antes da existência.
- Comandos Maven em terminal comum, na pasta `cesaredu`, e nunca adicionar os `.class` de `target/` ao commit.

## 7. Pontos a confirmar

1. **Quem lê o feed.** O plano restringe ao gestor responsável e aos alunos com vínculo ativo. O professor da trilha, que tem vínculo próprio, não lê. A especificação diz "exclusivamente a alunos".
2. **Editar: gestor responsável ou só o autor.** O título da RN4 fala em "edição pelo autor", mas o texto diz "o gestor pode editar". O plano usa o gestor responsável pela trilha (o autor é sempre ele, salvo troca de gestor da trilha).
3. **O nome `Aviso`.** A especificação cita `Notificacao`. O plano mantém `Aviso` para não colidir com a Amanda e ajusta a especificação.
4. **Arquivos compartilhados.** `AutenticacaoRecurso`, `AutenticacaoControlador`, `context-map.cml` e `projeto.dbml` são editados por todos. Fazer `git pull` antes do `push`.
