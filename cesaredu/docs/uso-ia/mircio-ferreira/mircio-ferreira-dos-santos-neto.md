# Uso de IA — Mircio Ferreira dos Santos Neto

**Ferramenta:** Claude Code (modelo Sonnet 5.5), em 29/11/2026.
**Funcionalidade trabalhada:** MIRCIO-F1 — gestão de provas de avaliação do curso.
**Registro completo da conversa:** [log-conversa-ia-prova.md](log-conversa-ia-prova.md)
**Plano seguido:** [plano-de-funcionalidade-de-prova.md](../../cesaredu/mircio/plano/plano-de-funcionalidade-de-prova.md)

## Interação 1 — Levantamento das funcionalidades e do processo

- Objetivo: listar as funcionalidades de Mircio e entender como o projeto deve ser feito (DDD com Java, skills em `.agents`, `AGENTS.md`).
- Decisões: seguir o processo de 9 etapas do `AGENTS.md`; usar o padrão Iterator definido em `padrao-projeto.md`.
- Artefatos: nenhum (apenas leitura e explicação).
- Aprovação humana: o usuário pediu para seguir as skills e o padrão do documento da sua parte.

## Interação 2 — Etapa 2: cenários de teste BDD

- Objetivo: especificar em Gherkin os cenários das regras RN1 a RN6 da prova.
- Decisões: cenários declarativos, no estilo do exemplo do D5; limite máximo de 100 para a nota de corte.
- Artefatos: `dominio-cesaredu/src/test/resources/features/prova.feature`, `docs/cesaredu/mircio/cenarios-teste/cenarios-de-teste-de-prova.md` e `cenarios-teste-bdd.md`.
- Aprovação humana: o usuário pediu a pasta própria para os cenários da prova.

## Interação 3 — Etapa 3: projeto de software no context map

- Objetivo: completar o modelo da prova em `docs/cesaredu/context-map.cml`.
- Decisões: acrescentar `Alternativa`, `ProvaServico` e `ProvaRepository` (com `existePorCurso` para a RN5).
- Validações: Context Mapper CLI 6.12.0, `validated without errors`.
- Aprovação humana: o usuário pediu a atualização e lembrou que o context map existe para orientar a implementação.

## Interação 4 — Etapa 4: camada de domínio

- Objetivo: desenvolver o domínio da prova com o framework D5 e programação defensiva.
- Decisões: só o professor responsável pelo curso gerencia a prova (gestor e administrador não mexem, por correção do usuário); `notaCorte` como `int`; agregado `TentativaProva` para a RN4, em pacote próprio; `MatriculaCursoIdentificador` criado só como identificador.
- Artefatos: `Prova`, `Questao`, `Alternativa`, `IteradorDeQuestoes`, `ProvaServico`, `IProvaRepositorio`, `TentativaProva` e identificadores.
- Validações: `mvn compile` executado pelo usuário, sem erros.
- Aprovação humana: o usuário confirmou a regra de autorização e pediu a criação do `TentativaProva`.

## Interação 5 — Etapa 5: automação dos cenários com Cucumber

- Objetivo: automatizar o `prova.feature` com Cucumber e Mockito.
- Decisões: `ProvaStepDefinitions` específico, com repositórios em memória; aprovação com `nota >= notaCorteAplicada`.
- Validações: 35 cenários aprovados; teste de sanidade (alteração proposital da regra da nota de corte fez dois cenários falharem).
- Aprovação humana: o usuário pediu para seguir e para trazer os pontos de decisão.

## Interação 6 — Etapa 6: banco de dados em DBML

- Objetivo: projetar as tabelas da prova em `docs/cesaredu/projeto.dbml`.
- Decisões: tabelas `PRO_PROVA`, `QUE_QUESTAO`, `ALT_ALTERNATIVA` e `TEN_TENTATIVA_PROVA`; manter o arquivo compartilhado do subdomínio.
- Validações: `dbml2sql` 10.1.1 gerou as 12 tabelas.

## Interação 7 — Etapa 7: infraestrutura

- Objetivo: persistir a prova e a tentativa com JPA e Spring Data.
- Decisões: índices únicos de ordem (`QUE_INDICE`, `ALT_INDICE`) removidos do DBML, porque o JPA insere antes de apagar e violava a restrição (confirmado em teste); `ITentativaProvaRepositorio` criado a pedido do usuário.
- Artefatos: entidades JPA, repositórios, `ProvaRepositorioTest` e `TentativaProvaRepositorioTest`.
- Validações: 20 testes de infraestrutura aprovados, confirmados pelo usuário com `mvn test`.

## Interação 8 — Etapa 8: backend e Swagger

- Objetivo: expor a prova como API REST, com consulta paginada e documentação OpenAPI.
- Decisões: pesquisa restrita às provas dos cursos do professor autenticado (RN6); atributo `prova` em `AutenticacaoRecurso`; `d5-framework-springdoc` deixou de ser `runtime` no `ui-backend/pom.xml` para as anotações do Swagger compilarem.
- Correção: o teste de API revelou `LazyInitializationException` ao buscar uma prova (GET sem transação); questões e alternativas passaram a ser carregadas com `FetchType.EAGER`.
- Validações: 7 testes do `ui-backend` aprovados, incluindo segurança real, alteração, exclusão e o conteúdo do `/v3/api-docs`; build completo com `BUILD SUCCESS` no terminal do usuário.
- Aprovação humana: o usuário pediu o Swagger nos endpoints e questionou a mudança no `pom.xml`.

## Interação 9 — Esclarecimento de conceitos

- Perguntas do usuário respondidas pela IA: o que é o Cucumber e o `CucumberTests`, camadas e níveis do DDD, o que é `Optional`, o que é o `ui-backend`, onde fica a segurança, como a programação defensiva foi aplicada e quais DBML existem no projeto.
- Observação: a IA sugeriu o nome de cada commit e os comandos de teste; os commits foram feitos pelo usuário.

## Pendências

- Etapa 9 (frontend em React) ainda não foi iniciada.
- MIRCIO-F2 (comentários) e MIRCIO-F3 (avisos) ainda não foram especificadas nem implementadas.
