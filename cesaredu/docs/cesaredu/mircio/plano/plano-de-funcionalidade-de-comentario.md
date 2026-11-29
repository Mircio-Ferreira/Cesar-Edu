# Plano de funcionalidade de comentários — MIRCIO-F2

**Responsável:** Mircio Ferreira dos Santos Neto
**Perfis:** Aluno e Professor
**Complexidade:** Fácil
**Subdomínio:** cesaredu
**Padrão de projeto:** Iterator (ver [padrao-projeto.md](../padrao-projeto.md))
**Fonte da especificação:** [funcionalidades.md](../funcionalidades.md)
**Plano de referência:** [plano-de-funcionalidade-de-prova.md](plano-de-funcionalidade-de-prova.md) (mesmas etapas e mesmas lições)

## 1. Funcionalidade

Alunos matriculados e o professor responsável pelo curso publicam comentários, dúvidas e respostas em cada aula. O professor tem destaque visual. Só o autor edita ou exclui a própria mensagem.

**Entidades:** Aluno, Professor, Curso, Aula, Matrícula, Comentário

**Decisão do usuário: só um nível de resposta.** Um comentário pode ter várias respostas, mas uma resposta não pode ser respondida: existe apenas o comentário pai (o primeiro) e seus filhos.

### Regras de negócio

| RN | Regra | Complexidade |
|---|---|---|
| RN1 | Só o professor responsável pelo curso da aula ou o aluno com matrícula no curso publica (comentário ou resposta). Sem vínculo, é bloqueado. | Média |
| RN2 | O conteúdo tem de 1 a 1.000 caracteres válidos e não pode ser só espaços. | Baixa |
| RN3 | As mensagens do professor responsável recebem o selo "Professor" e um fundo destacado. | Baixa |
| RN4 | Só o autor edita a própria mensagem, e ela passa a exibir "editado". | Baixa |
| RN5 | O usuário exclui apenas as próprias mensagens. Excluir um comentário pai remove todas as respostas em cascata. | Média |
| **RN6 (nova)** | Uma resposta não pode ser respondida: toda resposta aponta para um comentário pai, nunca para outra resposta. | Baixa |

A RN6 não existe na especificação original. Ela entra no `funcionalidades.md` na etapa 1.

## 2. Situação atual do repositório

- `docs/cesaredu/context-map.cml` tem um rascunho do agregado `Comentario` (aula, autor, `comentarioPai` opcional, conteúdo, `editado`), sem serviço nem repositório. Ele já usa a autorreferência que a decisão do usuário pede.
- Não existe código, cenário nem tabela de comentário.
- Já existem os blocos de que a F2 depende: `Aula` (aponta para `Modulo`), `Modulo` (aponta para `Curso`), `Curso` (tem o professor responsável), `MatriculaCurso` (com `permiteAcesso()`), `UsuarioIdentificador` e o `Clock` usado pela Amanda no `ProgressoAulaServico`.
- O padrão do `AutenticacaoRecurso` e do `AutenticacaoControlador` é um atributo por agregado. O da F2 será `comentario`.

## 3. Decisões de projeto

| Tema | Decisão |
|---|---|
| Agregado raiz | `Comentario`, cada mensagem (pai ou resposta) é um `Comentario`. A resposta tem `comentarioPai` preenchido. Mantém o que o context map já tem. |
| Por que não o pai como raiz com as respostas dentro | Com o D5, editar e excluir uma resposta seriam ações extras sobre um filho. Com a autorreferência, editar e excluir resposta é o `alterar` e o `excluir` padrão. (Mudei aqui a recomendação que dei na conversa, porque ao detalhar o D5 a autorreferência encaixa melhor.) |
| RN6 | `ComentarioServico.validarInclusao` recusa uma resposta cujo pai já seja uma resposta. |
| Iterator | `Discussao` (comentário pai e suas respostas) implementa `Iterable<Comentario>` com `IteradorDeComentarios`: o pai primeiro, depois as respostas por ordem de data. É usada para exibir a discussão (RN3) e para a exclusão em cascata (RN5), onde o serviço percorre a discussão com um `for`. |
| Selo de professor (RN3) | `Discussao` conhece o professor responsável e responde `doProfessor(comentario)`. Na API, a projeção devolve um indicador `professor` por mensagem. |
| Vínculo (RN1) | Professor: o usuário é o responsável pelo curso da aula. Aluno: `MatriculaCurso.permiteAcesso()` (matrícula ativa ou concluída, como a Amanda já faz). O curso da aula vem de `Aula` → `Modulo` → `Curso`. |
| Quem pode ver | O mesmo conjunto de quem pode publicar (professor responsável e alunos com acesso ao curso). |
| Autor | O usuário autenticado, e não o informado no corpo (o serviço recusa se for diferente, como o `CursoServico`). |
| Data | `Instant` obtido de um `Clock` injetado, para os cenários controlarem o tempo. |
| Papéis | `PROFESSOR` e `SERVIDOR`. `GESTOR` e `ADMINISTRADOR` não publicam (não têm vínculo). |
| Moderação | O professor não exclui comentário de aluno (a RN5 diz "apenas os próprios"). Moderação fica fora do escopo. |

## 4. Etapas de implementação

Cada etapa só começa quando a anterior está concluída. Um commit por etapa.

### Etapa 1 — Especificar funcionalidade
Skill: `especificar-funcionalidade`.
- [x] Acrescentar a RN6 a `docs/cesaredu/mircio/funcionalidades.md` (F2), e ajustar a descrição e as entidades para um único nível. O `docs/cesaredu/funcionalidades-gerais.md` só tem a tabela-resumo, sem as regras, então não precisou de mudança.
- [x] Atualizar `docs/cesaredu/mircio/padrao-projeto.md`: o `IteradorDeComentarios` percorre o pai e suas respostas por data (um nível), e a RN6 entra na lista das regras que ficam no serviço.

### Etapa 2 — Cenários de teste (BDD)
Skill: `especificar-testes`.
- [x] Criar `dominio-cesaredu/src/test/resources/features/comentario.feature`, com `# language: pt`.
- [x] Cenários:

| Regra | Cenários |
|---|---|
| RN1 | Professor responsável publica; aluno com matrícula ativa publica; aluno com matrícula concluída publica; aluno com matrícula inativa é bloqueado; aluno sem matrícula é bloqueado; professor de outro curso é bloqueado; gestor é bloqueado; responder também exige vínculo |
| RN2 | Conteúdo vazio; só espaços; 1 caractere aceito; 1000 aceito; 1001 recusado (esquema) |
| RN3 | A mensagem do professor responsável é marcada como do professor; a de aluno não é; a resposta do professor também é marcada |
| RN4 | Autor edita e a mensagem fica "editada"; outro aluno não edita; o professor não edita mensagem de aluno; mensagem nunca editada não aparece como editada; a edição também respeita a RN2 |
| RN5 | Autor exclui o próprio comentário; outro usuário não exclui; excluir o pai remove todas as respostas; excluir uma resposta não afeta o pai nem as outras; excluir comentário sem respostas |
| RN6 | Responder a um comentário pai; várias respostas ao mesmo pai; responder a uma resposta é recusado; a resposta precisa ser da mesma aula do pai |
| Iterator | A discussão lista o pai primeiro e as respostas em ordem de data |

- [x] Criar a pasta `docs/cesaredu/mircio/cenarios-teste/` com `cenarios-de-teste-de-comentario.md` (rastreabilidade) e atualizar o índice `cenarios-teste-bdd.md`.

### Etapa 3 — Projetar software
Skill: `projetar-software` e `validar-modelo`.
- [x] No `docs/cesaredu/context-map.cml`, completar o agregado `Comentario`: campo `instante`, `ComentarioRepository` (`incluir`, `existePorIdentificador`, `buscarPorIdentificador`, `alterar`, `excluir`, `listarRespostas(pai)`), `ComentarioServico` e `ComentarioIdentificador` (já existe).
- [x] Validar com o validador do Context Mapper e conferir `validated without errors`.
- Observação: `Discussao` e `IteradorDeComentarios` são classes de apoio do domínio (percurso da discussão) e não entram no mapa, assim como o `IteradorDeQuestoes` da prova. O mapa foi validado com `validated without errors`.

### Etapa 4 — Domínio
Skill: `desenvolver-dominio-d5`. Pacote `cesar.edu.cesaredu.dominio.cesaredu.comentario`.
- [x] `ComentarioIdentificador`.
- [x] `Comentario` (IAgregado): aula, autor, `comentarioPai` (`Optional`), conteúdo de 1 a 1000 caracteres sem contar os espaços das extremidades (RN2, validado no construtor), `editado` e `instante` (`Optional<Instant>`). Métodos `editar` (RN4), `publicadoEm` e `ehResposta()`.
- [x] `Discussao` (`Iterable<Comentario>`) e `IteradorDeComentarios`: o pai primeiro e depois as respostas por data; `doProfessor` identifica as mensagens do professor responsável (RN3).
- [x] `ComentarioServico`: `criarAutorizacoes` (só professor e aluno participam; só o autor altera e exclui; consultar exige vínculo), `validarInclusao` (autor, aula existente, vínculo, RN1, e RN6 com pai existente, que não seja resposta, e da mesma aula), `alterar` (só o conteúdo muda e a mensagem fica editada), `excluir` (cascata das respostas percorrendo a `Discussao`) e `discussao(pai)`.
- [x] `spi/IComentarioRepositorio` (com `listarRespostas`) e `package-info.java` com `@NullMarked`.
- [x] Compilação conferida com `mvn compile` (inclui o NullAway).
- Desvios do padrão do D5, para o servidor controlar o que o cliente não deve definir: `incluir` é sobrescrito para gravar a data de publicação com o `Clock`, e `alterar` é sobrescrito para aplicar só o novo conteúdo (e marcar "editado") sobre a mensagem gravada. `excluir` é sobrescrito para a cascata. Em todos, a autorização e a existência continuam sendo conferidas pelo mesmo caminho da classe base.

### Etapa 5 — Testes
Skill: `desenvolver-testes`.
- [x] `ComentarioStepDefinitions` em `dominio-cesaredu/src/test/java/.../comentario/`, com repositórios em memória e Mockito, relógio controlado (cada chamada avança um segundo) e frases exclusivas da F2, para não repetir passos de outras funcionalidades.
- [x] Cucumber executado com todos os `.feature` do módulo: 167 cenários, todos passando (133 dos outros membros e 34 da F2). Teste de sanidade: desfazer a RN6 e a cascata da RN5 de propósito fez os dois cenários correspondentes falharem.
- [ ] Rodar `mvn test -pl dominio-cesaredu -am` no terminal do grupo (a execução acima foi feita com o Cucumber direto, fora do Maven).

### Etapa 6 — Banco
Skill: `projetar-banco`. Arquivo `docs/cesaredu/projeto.dbml`.
- [x] Tabela `COM_COMENTARIO` (prefixo `COM`, livre): `COM_ID`, `AUL_ID` (fk), `COM_AUTOR` (varchar 100), `COM_ID_PAI` (fk para a própria tabela, opcional; o nome difere do da chave primária porque a tabela referencia a si mesma), `COM_CONTEUDO` (1000), `COM_EDITADO` e `COM_INSTANTE`, com índice em (`AUL_ID`, `COM_INSTANTE`).
- [x] O autor é guardado como texto (como `MTC_SERVIDOR` e `CUR_PROFESSOR`), e não como chave estrangeira para `USU_USUARIO`, porque os usuários de demonstração (`professor`, `servidor`) não existem na tabela de usuários.
- [x] Conferido com `dbml2sql` 10.1.1: 22 tabelas, com as chaves estrangeiras e o índice esperados, e prefixos sem repetição.

### Etapa 7 — Infraestrutura
Skill: `desenvolver-infraestrutura-dominio-d5`. Pacote `...infraestrutura.cesaredu.comentario`.
- [x] `ComentarioJpa` (aula e pai com `@ManyToOne(fetch = LAZY)`), `ComentarioJpaRepositorio` (com `listarRespostas` ordenado por data) e `ComentarioRepositorio` (identificador que não é número é tratado como inexistente).
- [x] `ComentarioRepositorioTest` com `@DataJpaTest`: inclusão, resposta apontando para o pai, inexistente, identificador que não é número, respostas por data e só do pai certo, lista vazia, alteração com "editado", excluir uma resposta, e pai com respostas não pode ser excluído direto. 10 testes, todos passando.
- Esta etapa é o que faz o `ui-backend` voltar a montar: o D5 registra o `ComentarioServico` sozinho, e sem o repositório o contexto do Spring falhava e quebrava os 52 testes do `ui-backend`. Foi o efeito de a etapa 4 ter sido commitada antes da 7. Não dar `push` entre elas.

### Etapa 8 — Backend
Skill: `desenvolver-backend-d5`.
- [x] `aplicacao` (`...aplicacao.cesaredu.comentario`): `ComentarioProjecao` (aula, autor, pai opcional, conteúdo, `editado`, data, indicador `professor` e quantidade de respostas), `ComentarioOrdenacao` (`INSTANTE`), `ComentarioConsulta` (aula obrigatória e, opcionalmente, o comentário pai), `ComentarioAplicacaoServico` e `spi/IComentarioAplicacaoRepositorio`.
- [x] `infraestrutura`: `ComentarioAplicacaoRepositorio`, com a consulta JPQL em `ComentarioJpaRepositorio` (junta comentário, aula, módulo e curso; calcula o selo do professor e conta as respostas) e restrita a quem tem vínculo com o curso: o professor responsável ou o aluno com matrícula que não seja inativa (RN1). Sem ordenação informada, lista por data crescente. `ComentarioAplicacaoRepositorioTest`, 9 testes.
- [x] `ui-backend`: `ComentarioControlador` em `/backend/cesaredu/comentario` (incluir, alterar, excluir e pesquisa herdados do D5, com Swagger) e o endpoint extra `GET {identificador}/discussao`, que devolve o pai e as respostas por data, cada mensagem com o indicador `professor`.
- [x] O atributo `comentario` foi acrescentado a `AutenticacaoRecurso` e a `AutenticacaoControlador`, sem remover o dos outros membros.
- [x] `ComentarioControladorTest` (MockMvc, segurança real e banco em memória): professor e servidor conversam, selo do professor, edição só do autor, exclusão em cascata, servidor sem matrícula, resposta a uma resposta (422), conteúdo fora do limite, pesquisa sem aula (422), gestor e usuário sem papel (403), autorizações em `/backend/autenticacao` e documentação OpenAPI. 8 testes.
- Detalhe da API: o corpo do `incluir` e do `alterar` precisa levar `"editado": false`, porque o Jackson recusa um campo `boolean` ausente. O servidor ignora esse valor: uma mensagem nova nunca é publicada como editada, e a edição marca "editado" sozinha.

### Etapa 9 — Frontend
Skill: `desenvolver-frontend`. Pasta `ui-frontend/src/main/react/src/app`.
- [ ] Rotas com `lazy` e loader para pesquisa (por aula), inclusão, alteração e exclusão, e a ação de responder.
- [ ] Componentes com React Hook Form, selo "Professor" com fundo destacado (RN3), indicador "editado" (RN4) e o botão "Responder" só nos comentários pai (RN6).
- [ ] O PDF de protótipos do Gabriel inclui a tela de comentários; usar como referência.

### Etapa 10 — Fechamento
- [ ] `mvn test -pl '!ui-frontend'` completo, tudo verde.
- [ ] Atualizar a rastreabilidade (regra, cenário, classe e teste).
- [ ] Registrar o uso de IA em `docs/uso-ia/mircio-ferreira/`.

## 5. Rastreabilidade prevista

| Regra | Onde é aplicada |
|---|---|
| RN1 | `ComentarioServico.criarAutorizacoes` e `validarInclusao` |
| RN2 | Construtor de `Comentario` |
| RN3 | `Discussao.doProfessor` e o indicador `professor` da projeção |
| RN4 | `Comentario.editar` e `ComentarioServico.validarAlteracao` |
| RN5 | `ComentarioServico.validarExclusao` e a exclusão em cascata com o `IteradorDeComentarios` |
| RN6 | `ComentarioServico.validarInclusao` |

## 6. Lições da prova que valem aqui

- Cenários e passos no mesmo commit do `.feature`: passo indefinido quebra o build do grupo todo.
- Não criar índice único sobre colunas que o JPA reordena e substitui na alteração.
- Teste de API com MockMvc pega erros que o teste de repositório não pega (o `LazyInitializationException` da prova só apareceu assim). Aqui, como a lista não é carregada por agregado, o risco é menor, mas o teste de API continua obrigatório.
- Consultar um id inexistente responde 403, não 404, porque o framework confere a autorização antes da existência.
- Rodar os comandos Maven em terminal comum, na pasta `cesaredu`, e nunca adicionar os `.class` de `target/` ao commit.

## 7. Pontos a confirmar

1. **Matrícula concluída publica?** A RN1 diz "matrícula ativa", mas o projeto trata a concluída como acesso permitido (`permiteAcesso()`). O plano segue o projeto. Se a regra literal for exigida, a concluída passa a ser bloqueada.
2. **Quem vê a discussão.** O plano restringe a visualização a quem pode publicar. A especificação só fala em publicar.
3. **Resposta a uma resposta: recusar ou anexar ao pai?** O plano recusa com uma mensagem. Anexar ao pai seria mais permissivo, mas esconde o que o usuário fez.
4. **Moderação.** O professor não exclui comentário de aluno. Se o grupo quiser moderação, é uma regra nova.
5. **Arquivos compartilhados.** `AutenticacaoRecurso`, `AutenticacaoControlador`, `context-map.cml` e `projeto.dbml` são editados por todos. Fazer `git pull` antes de cada etapa para reduzir conflito.
