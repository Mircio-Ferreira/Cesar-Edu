# Plano de funcionalidade de prova — MIRCIO-F1

**Responsável:** Mircio Ferreira dos Santos Neto
**Perfil:** Professor
**Complexidade:** Média
**Subdomínio:** cesaredu
**Padrão de projeto:** Iterator (ver [padrao-projeto.md](../padrao-projeto.md))
**Fonte da especificação:** [funcionalidades.md](../funcionalidades.md)

## 1. Funcionalidade

O professor cadastra, pesquisa, altera e exclui provas de múltipla escolha, com gabarito e critério de aprovação. O histórico dos exames aplicados é preservado.

**Entidades:** Curso, Prova, Questão, Alternativa, Gabarito, TentativaDeProva

### Regras de negócio

| RN | Regra | Complexidade |
|---|---|---|
| RN1 | A prova tem ao menos 1 questão. Cada questão tem no mínimo 2 alternativas e exatamente 1 correta no gabarito. | Média |
| RN2 | A nota de corte deve ser maior que 50%. Igual ou inferior é proibido. | Baixa |
| RN3 | A edição revalida RN1 e RN2 e não salva se alguma for violada. | Média |
| RN4 | Mudar a nota de corte vale só para tentativas futuras. Cada tentativa guarda a nota de corte aplicada na época. | Média |
| RN5 | Cada curso tem no máximo uma prova. | Baixa |
| RN6 | Só o professor responsável pelo curso cria, visualiza, edita ou exclui a prova. | Baixa |

## 2. Situação atual do repositório

- `docs/cesaredu/context-map.cml` já tem um rascunho dos agregados `Prova` e `TentativaProva`, sem alternativas, gabarito, serviço nem repositório. Ele será substituído pelo modelo completo.
- `docs/cesaredu/projeto.dbml` ainda não tem tabelas de prova.
- Não existe `prova.feature` nem código de prova em nenhum módulo.
- O `CucumberTests` e o enum `Autorizacao` já existem e são reaproveitados. O enum tem ADMINISTRADOR, mas no projeto o administrador é o gestor, e ele não mexe em provas. Só o papel PROFESSOR é usado.
- `CursoServico` e `ICursoRepositorio` já resolvem "professor responsável pelo curso" e servem de base para RN6.
- O Gabriel usa um `GestaoConteudoSteps` com passos genéricos (`a regra "x" está preparada`). Para a prova, seguimos a skill `desenvolver-testes` e criamos `ProvaStepDefinitions` específica, no pacote do agregado.

## 2.1 O context map como guia

O modelo de projeto é `docs/cesaredu/context-map.cml` (Context Mapper). Ele importa `docs/compartilhado/context-map.cml` e define o contexto `cesaredu`, que é a fonte de verdade para nomes, agregados e referências. Para a prova valem estes pontos:

- **Já modelado e mantido:** `Prova` (identificador, `CursoIdentificador curso`, `notaCorte`, lista de `Questao`) e `TentativaProva` (referências a `ProvaIdentificador` e `MatriculaCursoIdentificador`, com `numero`, `nota` e `notaCorteAplicada`). Os nomes do código seguem exatamente esses.
- **A completar:** `Alternativa` (com `correta`), `ProvaServico` e `ProvaRepository`. O sufixo `Repository` é exigência do Context Mapper, e no código a interface vira `IProvaRepositorio`.
- **Referências por identificador:** `CursoIdentificador` e `MatriculaCursoIdentificador` já existem no mapa. `Prova` não guarda o objeto `Curso`.
- **Modelo de referência:** `Curso`, `Modulo`, `Aula` e `Material` do Gabriel mostram como declarar `Repository` e `Service` no mapa.
- **Ordem de trabalho:** a etapa 3 altera o mapa antes de qualquer código. As etapas 4 a 9 só implementam o que o mapa declara. Se o código exigir algo novo, o mapa é atualizado primeiro e validado de novo.

## 3. Decisões de projeto

| Tema | Decisão |
|---|---|
| Agregado raiz | `Prova`. `Questao` e `Alternativa` ficam dentro dele, porque só existem como parte da prova. |
| Gabarito | Cada `Alternativa` tem o indicador `correta`. O gabarito é a alternativa marcada de cada questão. Não há classe separada. |
| Identificador | Artificial, `ProvaIdentificador` (autoincrementado), como o `CursoIdentificador`. |
| Referência ao curso | Por `CursoIdentificador`, nunca pelo objeto `Curso`. |
| Nota de corte | `int` de 51 a 100, validado no construtor de `Prova` (RN2). |
| TentativaDeProva | Agregado próprio, `TentativaProva`. Guarda a `notaCorteAplicada` vigente na época (RN4). A execução da prova pelo aluno não faz parte de F1: o plano entrega só a entidade e a garantia de RN4. |
| Iterator | `Prova` implementa `Iterable<Questao>` com `IteradorDeQuestoes`. `Questao` implementa `Iterable<Alternativa>`. `ProvaServico` valida RN1 e RN3 com `for` sobre a prova. |
| Autorização | Ações `incluir`, `buscar`, `alterar` e `excluir` permitidas somente ao professor responsável pelo curso (RN6). Nem o gestor nem o administrador acessam provas, e o servidor também não. O menu "Provas" só aparece para o professor. |

## 4. Etapas de implementação

Seguem o processo definido no `AGENTS.md`. Cada etapa só começa quando a anterior está concluída.

### Etapa 1 — Especificar funcionalidade
Skill: `especificar-funcionalidade`.
- [x] `docs/cesaredu/mircio/funcionalidades.md` já tem o F1.
- [ ] Revisar se o resumo em `funcionalidades-gerais.md` está igual ao do arquivo do Mircio.

### Etapa 2 — Especificar testes (BDD)
Skill: `especificar-testes`.
- [x] Criar `dominio-cesaredu/src/test/resources/features/prova.feature`, com `# language: pt`.
- [x] Escrever pelo menos um cenário por regra, e cenários negativos para RN1 a RN3:

| Cenário | Regra |
|---|---|
| Professor cria prova válida | RN1, RN2, RN6 |
| Prova sem questão é recusada | RN1 |
| Questão com 1 alternativa é recusada | RN1 |
| Questão sem alternativa correta é recusada | RN1 |
| Questão com 2 alternativas corretas é recusada | RN1 |
| Nota de corte 50 é recusada | RN2 |
| Nota de corte 51 é aceita | RN2 |
| Edição que deixa a prova sem questões não salva | RN3 |
| Edição com nota de corte 40 não salva | RN3 |
| Alterar a nota de corte não muda tentativa antiga | RN4 |
| Segunda prova para o mesmo curso é recusada | RN5 |
| Alterar a própria prova na edição não conta como duplicada | RN5 |
| Outro professor, o gestor e o servidor não criam, veem, editam nem excluem | RN6 |

- [x] Atualizar `docs/cesaredu/mircio/cenarios-teste-bdd.md` com a tabela regra x cenário.

### Etapa 3 — Projetar software
Skill: `projetar-software` e `validar-modelo`.
- [x] Em `docs/cesaredu/context-map.cml`, completar o rascunho com:
  - `Prova` (raiz): identificador, curso, `notaCorte` (`int`), lista de `Questao`.
  - `Questao`: enunciado, lista de `Alternativa`.
  - `Alternativa`: texto, correta.
  - `ProvaServico`: `incluir`, `buscar`, `alterar`, `excluir`.
  - `ProvaRepository`: `incluir`, `existePorIdentificador`, `buscarPorIdentificador`, `alterar`, `excluir`, `existePorCurso(curso, identificadorIgnorado)`.
  - `TentativaProva`: prova, matrícula, número, nota, `notaCorteAplicada`.
- [x] Rodar a validação do modelo (skill `validar-modelo`): `docs/cesaredu/context-map.cml` foi validado sem erros.

### Etapa 4 — Desenvolver o domínio
Skill: `desenvolver-dominio-d5`. Módulo `dominio-cesaredu`, pacote `cesar.edu.cesaredu.dominio.cesaredu.prova`.
- [x] `ProvaIdentificador` (herda de `ObjetoValorStringAbstrato`, implementa `IIdentificador`).
- [x] `Alternativa` e `Questao` (objetos de valor, implementam `IObjetoValor`). `Questao` valida o mínimo de 2 alternativas e exatamente 1 correta (RN1) e implementa `Iterable<Alternativa>`.
- [x] `IteradorDeQuestoes` e `Prova implements IAgregado<ProvaIdentificador>, Iterable<Questao>`. A prova exige ao menos 1 questão (RN1) e nota de corte de 51 a 100 (RN2). `Prova.gabarito()` percorre as questões com o iterador.
- [x] `ProvaServico` (estende `AgregadoServicoAbstrato`, usa `AgregadoAutorizacoes<Prova>` direto, pois não há ação adicional):
  - `criarAutorizacoes`: só o papel PROFESSOR, e só quando é o responsável pelo curso (RN6). Não consulta ADMINISTRADOR nem GESTOR.
  - `validarInclusao`: identificador vazio, curso existente e professor responsável pelo curso (RN6, `NaoAutorizadoExcecao`).
  - `validarInclusaoAlteracao`: unicidade por curso com `existePorCurso` (RN5).
  - `validarAlteracao`: o curso da prova não muda (RN3).
- [x] `spi/IProvaRepositorio` e `spi/package-info.java`.
- [x] Agregado `TentativaProva` (RN4), no pacote `cesar.edu.cesaredu.dominio.cesaredu.tentativaprova`: `TentativaProvaIdentificador` e `TentativaProva`, com a fábrica `TentativaProva.registrar(prova, matricula, numero, nota)`, que copia a nota de corte da prova para `notaCorteAplicada`, e `isAprovada()`. Sem serviço nem repositório, porque o context map não os declara e a execução da prova pelo aluno não faz parte de F1.
- [x] `MatriculaCursoIdentificador`, no pacote `...dominio.cesaredu.matriculacurso`, apenas o identificador, necessário para a referência da tentativa à matrícula. O agregado `MatriculaCurso` completo é de outra funcionalidade (a confirmar com a Amanda, para evitar conflito).
- [x] Mensagens de erro como constantes públicas em `Prova`, `Questao` e `ProvaServico`.
- [x] Todos os pacotes com `package-info.java` anotado com `@NullMarked`.
- [x] Programação defensiva: `Objects.requireNonNull` e `Validate` nas entradas.
- [x] Compilação do domínio conferida com `javac` (sem erros nem avisos). O build Maven completo ainda não foi rodado.
- Desvios do plano original: não foram criados `NotaCorte` (a nota de corte é um `int` validado em `Prova`, para o JSON do backend mapear direto, como o `notaCorte` do context map) nem `ProvaAutorizacoes` (o serviço usa a classe base).

### Etapa 5 — Desenvolver os testes
Skill: `desenvolver-testes`.
- [x] Criar `ProvaStepDefinitions` em `cesar.edu.cesaredu.dominio.cesaredu.prova` (em `src/test/java`), com `@Dado`, `@Quando` e `@Entao` de `io.cucumber.java.pt`.
- [x] Simular `IProvaRepositorio`, `ICursoRepositorio` e `ISegurancaServico` com Mockito, com repositórios em memória (mesmo estilo do exemplo do D5).
- [x] Não alterar `CucumberTests`.
- [ ] Rodar `mvn test -pl dominio-cesaredu -am` no terminal do grupo e confirmar que todos os cenários de `prova.feature` passam. Executado de forma equivalente com o Cucumber CLI (35 cenários, 248 passos, todos passando); o Maven com o surefire ainda precisa ser rodado.

### Etapa 6 — Projetar o banco
Skill: `projetar-banco`. Arquivo `docs/cesaredu/projeto.dbml`.
- [x] Tabelas com nomes e colunas em maiúsculas (acrescentadas ao final de `docs/cesaredu/projeto.dbml`). Prefixos únicos (`PRA` e `CUR` já estão em uso):

| Tabela | Prefixo | Colunas principais |
|---|---|---|
| `PRO_PROVA` | PRO | `PRO_ID` (pk, autoincremento), `CUR_ID` (fk, **único**, garante RN5), `PRO_NOTA_CORTE` |
| `QUE_QUESTAO` | QUE | `QUE_ID`, `PRO_ID` (fk), `QUE_INDICE` (ordem da lista), `QUE_ENUNCIADO` |
| `ALT_ALTERNATIVA` | ALT | `ALT_ID`, `QUE_ID` (fk), `ALT_INDICE`, `ALT_TEXTO`, `ALT_CORRETA` |
| `TEN_TENTATIVA_PROVA` | TEN | `TEN_ID`, `PRO_ID` (fk), `MTC_ID` (fk), `TEN_NUMERO`, `TEN_NOTA`, `TEN_NOTA_CORTE_APLICADA` |

- [x] Índice único em (`PRO_ID`, `MTC_ID`, `TEN_NUMERO`). Não há índice único em (`PRO_ID`, `QUE_INDICE`) nem em (`QUE_ID`, `ALT_INDICE`): ao alterar a prova, o JPA insere as questões novas antes de apagar as antigas, e esse índice causaria violação (confirmado em teste). A ordem é mantida pela coluna de índice (`@OrderColumn`).
- [x] Arquivo conferido com `dbml2sql` 10.1.1: gera as 12 tabelas, com as chaves estrangeiras e os índices únicos esperados.

### Etapa 7 — Infraestrutura
Skill: `desenvolver-infraestrutura-dominio-d5`. Módulo `infraestrutura`, pacote `...infraestrutura.cesaredu.prova`.
- [x] `ProvaJpa`, `QuestaoJpa` e `AlternativaJpa`, com `@OneToMany`, `@OrderColumn` (`QUE_INDICE` e `ALT_INDICE`), cascata e remoção de órfãos, e `@NotNull`/`@Size` nas colunas. `ProvaJpa.curso` é `@ManyToOne(fetch = LAZY)` para `CursoJpa`, com `unique = true` na coluna `CUR_ID` (RN5 no banco).
- [x] `ProvaJpaRepositorio` (Spring Data) com `@Query` para `existePorCurso`.
- [x] `ProvaRepositorio` (herda `AgregadoRepositorioAbstrato`), com `paraJpa`, `paraAgregado` e `paraIdentificadorJpa`. Identificador que não é número é tratado como inexistente.
- [x] `ProvaRepositorioTest` com `@DataJpaTest`: inclusão preservando a ordem, busca inexistente, `existePorCurso` com identificador ignorado, alteração que troca a quantidade de questões, exclusão em cascata, unicidade por curso no banco e RN4 (a nota de corte aplicada da tentativa não muda quando a prova é alterada). 8 testes, todos passando.
- [x] Agregado `TentativaProva` (RN4): `ITentativaProvaRepositorio` no domínio (`...dominio.cesaredu.tentativaprova.spi`), declarado também no context map (`TentativaProvaRepository`), e, na infraestrutura (`...infraestrutura.cesaredu.tentativaprova`), `TentativaProvaJpa`, `TentativaProvaJpaRepositorio`, `MatriculaReferenciaJpaRepositorio` (só para referenciar a matrícula) e `TentativaProvaRepositorio`. Sem serviço de domínio: registrar tentativas não faz parte de F1.
- [x] `TentativaProvaRepositorioTest` com `@DataJpaTest`: inclusão e busca, inexistente, identificador que não é número, exclusão, unicidade de (prova, matrícula, número) no banco e RN4 com a prova alterada. 6 testes, todos passando.

### Etapa 8 — Backend
Skill: `desenvolver-backend-d5`.
- [x] Módulo `aplicacao` (`...aplicacao.cesaredu.prova`): `ProvaProjecao` (identificador, curso, título do curso, nota de corte e quantidade de questões), `ProvaOrdenacao` (`CURSO_TITULO`, `NOTA_CORTE`), `ProvaConsulta` (filtro por trecho do título do curso), `ProvaAplicacaoServico` e `spi/IProvaAplicacaoRepositorio`.
- [x] Módulo `infraestrutura`: `ProvaAplicacaoRepositorio`, que só devolve as provas dos cursos do professor autenticado (RN6), com a consulta JPQL paginada em `ProvaJpaRepositorio`. `ProvaAplicacaoRepositorioTest` com 7 testes (filtro por professor, por título, ordenação, paginação e caracteres coringa do `like`).
- [x] Módulo `ui-backend`: `ProvaControlador` em `/backend/cesaredu/prova` (incluir, alterar, excluir, pesquisa e as telas de inclusão, alteração e exclusão herdadas do D5).
- [x] `AutenticacaoRecurso` e `AutenticacaoControlador` ganharam o atributo `prova` (autorizações do usuário sobre a prova, para o menu do frontend). O atributo `autorizacoes` que já existia foi mantido.
- [x] `ProvaControladorTest` (MockMvc, banco em memória, segurança real): professor responsável inclui, pesquisa, altera e exclui; segunda prova para o curso e nota de corte 50 são recusadas; servidor e administrador recebem 403; `GET /backend/autenticacao` informa as autorizações da prova. 5 testes, todos passando.
- [x] Swagger (OpenAPI): `ProvaControlador` ganhou `@Tag` e, em cada endpoint, `@Operation` e `@ApiResponse` com as regras de negócio e os códigos de resposta (200, 401, 403, 409 e 422). Para isso, `d5-framework-springdoc` passou de escopo `runtime` para o escopo padrão no `ui-backend/pom.xml`, de modo que as anotações do OpenAPI sejam enxergadas na compilação. Teste `documentacaoOpenApiDescreveOsEndpointsDaProva` confere `/v3/api-docs`.
- Correção descoberta pelo teste de API: as coleções de questões e alternativas passaram a ser carregadas com `FetchType.EAGER`, porque as consultas GET não rodam em transação e o carregamento tardio lançava `LazyInitializationException`.
- Observação: consultar uma prova que não existe responde 403, e não 404, porque o framework confere a autorização antes da existência e a autorização depende do curso da prova.

### Etapa 9 — Frontend
Skill: `desenvolver-frontend`. Pasta `ui-frontend/src/main/react/src/app`.
- [ ] Rotas em `rotas.tsx`, cada uma com `lazy` e loader:
  - `/cesaredu/prova/pesquisa`
  - `/cesaredu/prova/inclusao`
  - `/cesaredu/prova/:id/alteracao`
  - `/cesaredu/prova/:id/exclusao`
- [ ] Componentes `.tsx` com React Hook Form: formulário com questões e alternativas dinâmicas (`useFieldArray`) e seleção da alternativa correta.
- [ ] Item "Provas" no menu, visível só com a autorização `buscar` de `autorizacoesDe('prova')`.
- [ ] Seguir o protótipo do Figma indicado em `funcionalidades.md`.

### Etapa 10 — Fechamento
- [ ] `mvn test` completo, com todos os cenários Cucumber verdes.
- [ ] Validar o build do frontend e a comunicação com o backend.
- [ ] Atualizar a matriz de rastreabilidade (RN, cenário BDD, classe e teste).
- [ ] Atualizar `docs/uso-ia/mircio-ferreira/` com o que foi gerado com apoio de IA.
- [ ] Commits pequenos, por etapa, em português.

## 5. Rastreabilidade prevista

| Regra | Cenário em `prova.feature` | Onde é aplicada |
|---|---|---|
| RN1 | criação com questões e alternativas inválidas | `Questao`, `Prova`, `IteradorDeQuestoes` |
| RN2 | nota de corte 50 recusada e 51 aceita | `Prova` (construtor) |
| RN3 | edição que viola RN1 ou RN2 | `ProvaServico.validarAlteracao` |
| RN4 | alteração da nota não muda tentativa antiga | `TentativaProva.notaCorteAplicada` |
| RN5 | segunda prova no mesmo curso | `ProvaServico.validarInclusaoAlteracao`, `existePorCurso`, índice único em `PRO_PROVA.CUR_ID` |
| RN6 | outro professor, gestor e servidor são negados | `ProvaServico.criarAutorizacoes` e validações |

## 6. Riscos e pontos a confirmar

1. **TentativaDeProva fora do escopo de execução.** Se o grupo quiser que o aluno faça a prova, isso exige uma funcionalidade nova (não existe em F1 a F3). Confirmar com o grupo antes de ampliar.
2. **Dependência de Curso.** `ProvaServico` consulta o professor responsável pelo curso. Esse dado vem do código do Gabriel (`Curso`), então o `Curso` precisa estar estável antes da etapa 4.
3. **Excluir prova com tentativas.** A especificação fala em "integridade histórica" mas não define o comportamento. Proposta: seguir o `CursoServico.remover`, que arquiva quando há histórico. Como a prova não tem situação hoje, isso exigiria o atributo `situacao`. Decidir com o grupo.
4. **Limite superior da nota de corte.** A especificação só fixa o mínimo (maior que 50%). Adotamos 100 como máximo.
