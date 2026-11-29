# Uso de IA — Amanda Luz Chaves

**Ferramenta:** Claude Code (modelos Sonnet 5.5 e Opus 5.5), em 29/11/2026.
**Funcionalidades trabalhadas:** documentação do projeto e AMANDA-F2 — progresso e consumo de aulas do curso. AMANDA-F1 e AMANDA-F3 têm cenários de teste, mas ainda não foram implementadas.
**Plano seguido:** [plano-de-implementacao-amanda.md](../../cesaredu/amanda/plano/plano-de-implementacao-amanda.md)
**Padrão de projeto:** Observer (ver [padrao-projeto.md](../../cesaredu/amanda/padrao-projeto.md))

## Interação 1 — README do projeto

- Objetivo: escrever o README do CESAR EDU, informando que é um projeto em grupo da disciplina de Requisitos de Software e Projetos 5 da CESAR School, com base no site do projeto.
- Decisões: o site não pôde ser lido (o proxy recusou a conexão), então o conteúdo veio da documentação do repositório; a equipe lista apenas os nomes dos alunos; os comandos de compilar, executar e testar vieram das instruções de execução já existentes e dos scripts do `package.json`.
- Artefatos: `README.md`.
- Aprovação humana: o usuário pediu a lista só com os nomes e depois os comandos básicos.

## Interação 2 — Cenários de teste BDD das três funcionalidades

- Objetivo: escrever em Gherkin os cenários das regras de AMANDA-F1, F2 e F3 e documentá-los no formato do Mircio.
- Decisões: o acompanhamento da sequência de dias (streak) foi retirado por pedido do usuário e restaurado logo depois, por decisão dele; solicitação recusada não impede novo pedido; pular um dia reinicia a sequência; nota de 1 a 5 e comentário livre.
- Artefatos: `solicitacao-trilha.feature`, `progresso-aula.feature`, `avaliacao-curso.feature`, `docs/cesaredu/amanda/cenarios-teste/` e `cenarios-teste-bdd.md`.
- Aprovação humana: o usuário pediu para seguir a formatação do Mircio e decidiu manter o streak.

## Interação 3 — Plano de implementação

- Objetivo: montar o plano das três funcionalidades, no padrão do plano do Mircio, e avaliar se dava para começar antes das funcionalidades do Eric.
- Decisões: ordem F2, F3 e F1; Observer adaptado ao D5 (o evento sai de uma ação própria, porque o framework não oferece gancho depois de `incluir` e `alterar`); F2 e F3 não dependem do Eric, e a F1 depende da trilha dele.
- Artefatos: `docs/cesaredu/amanda/plano/plano-de-implementacao-amanda.md`.
- Aprovação humana: o usuário pediu que a IA montasse e mostrasse o plano antes de fazer qualquer coisa, e passou a aprovar cada etapa antes do commit.

## Interação 4 — Etapas 1 e 2 da F2: especificação e cenários

- Objetivo: completar a especificação e os cenários da F2.
- Decisões: nova RN 4 (matrícula em curso publicado, uma por curso) e, na RN 1, a matrícula concluída mantém o acesso; o documento original do grupo (`Funcionalidades-Grupo02.md`) não foi alterado, por decisão do usuário; a RN1 passou a ser testada nas operações da Amanda, porque o acesso à aula em si é do Gabriel.
- Artefatos: `funcionalidades.md`, `progresso-aula.feature` (17 cenários) e o documento de cenários.
- Aprovação humana: o usuário aprovou o texto antes de gravar.

## Interação 5 — Etapa 3: projeto de software no context map

- Objetivo: completar os agregados `MatriculaCurso`, `ProgressoAula` e `LogEstudo` em `docs/cesaredu/context-map.cml`.
- Decisões: só os blocos da Amanda foram alterados; `AulaConcluida` como `DomainEvent`; `SequenciaDeEstudo` como objeto de valor.
- Validações: Context Mapper CLI 6.12.0, `validated without errors`, executado pela Amanda no terminal (o ambiente da IA não acessa o Maven Central).
- Aprovação humana: o usuário aprovou o trecho de modelo antes da edição.

## Interação 6 — Etapa 4: camada de domínio

- Objetivo: desenvolver o domínio da F2 com o D5, o Observer e programação defensiva.
- Decisões (escolhidas pelo usuário): o Observer fica no `dominio-cesaredu`, e não no módulo compartilhado; `UsuarioIdentificador` criado só como identificador (o agregado é do Eric); concluir uma aula já concluída é recusado. Os observadores ficaram no domínio por aplicarem regras de negócio.
- Artefatos: `MatriculaCurso`, `MatriculaCursoServico`, `ProgressoAula`, `ProgressoAulaServico`, `AulaConcluida`, `RecalculadorDeProgresso`, `LogEstudo`, `RegistradorDeLogDeEstudo`, `SequenciaDeEstudo`, `IObservador`, `PublicadorDeEventos` e as SPIs.
- Validações: compilação com `javac -Xlint:all`, sem erros nem avisos.

## Interação 7 — Etapa 5: automação dos cenários com Cucumber

- Objetivo: automatizar `progresso-aula.feature` com Cucumber e Mockito.
- Decisões: dependência `cucumber-picocontainer` (escopo de teste), aprovada pelo usuário, para compartilhar as frases comuns do aluno entre as `.feature`; `ContextoAluno` com repositórios em memória e os observadores reais ligados ao publicador.
- Correção: a execução da Amanda no Maven revelou um `NullPointerException` no cenário do "outro aluno", porque o passo supunha uma matrícula que o cenário não cria. A verificação feita pela IA não o tinha pego, pois seu executor de apoio incluía um passo a mais que o `.feature` não tem.
- Validações: no `mvn test`, os cenários da F2 passam; os 23 erros restantes são cenários da F1 e da F3, ainda sem step definitions.

## Interação 8 — Etapa 6: banco de dados em DBML

- Objetivo: projetar as tabelas da F2 em `docs/cesaredu/projeto.dbml`.
- Decisões: `MTC_PERCENTUAL_CONCLUSAO` com valor padrão 0, para o teste do Mircio, que insere matrículas por SQL, continuar válido; `PRA_DATA_CONCLUSAO`; `LES_LOG_ESTUDO`; índices únicos que garantem no banco uma matrícula por curso, um progresso por aula e um log por dia.
- Validações: a sintaxe DBML **não foi validada**, porque não há parser DBML disponível no ambiente da IA.
- Aprovação humana: o usuário autorizou alterar o arquivo compartilhado.

## Interação 9 — Etapa 7: infraestrutura

- Objetivo: persistir a matrícula, o progresso e o log de estudo.
- Decisões: as entidades `MatriculaCursoJpa` e `ProgressoAulaJpa` não mudaram de pacote, para não obrigar mudanças no código do Mircio; três arquivos de colegas foram alterados, **com autorização expressa da Amanda**: `MatriculaCursoJpa`, `ProgressoAulaJpa` e `CursoJpaRepositorio` (a consulta de acesso do Gabriel passou a aceitar `CONCLUIDA`). As alterações só acrescentam.
- Validações: `mvn test` na infraestrutura passou, incluindo os testes do Gabriel e do Mircio.

## Interação 10 — Etapa 8: backend

- Objetivo: expor a F2 como API REST e documentá-la no Swagger.
- Decisões (escolhidas pelo usuário): endpoint dedicado `POST .../cursos/{curso}/matricular`, sem corpo; endpoint da sequência de dias; `AutenticacaoControlador` e `AutenticacaoRecurso`, do Mircio, alterados só para acrescentar as autorizações da matrícula e do progresso.
- Correção: dois testes de controlador estavam errados, e não o código, porque a resposta da pesquisa repete o filtro enviado; as verificações passaram a olhar a lista vazia.
- Validações: `mvn test` com 26 testes no `ui-backend`, `BUILD SUCCESS`, incluindo os do Mircio.

## Interação 11 — Etapa 9: frontend (apenas os endpoints)

- Objetivo: criar a camada de chamadas à API da F2 no front.
- Decisões: por pedido do usuário, só os endpoints, sem telas, rotas nem menu; tipos TypeScript espelhando o JSON do backend.
- Artefatos: `src/app/aprendizagem/aprendizagem-api.ts` e seu teste.
- Validações: `npm test` com 19 testes aprovados (8 novos) e `tsc` sem erros.

## Interação 12 — Etapa 10: fechamento (em andamento)

- Cenário "não é possível concluir a mesma aula duas vezes", com seu passo de teste; no Maven, 81 testes e os mesmos 23 erros da F1 e da F3.
- Limpeza de 10 arquivos `.class` que estavam versionados desde o primeiro commit, apesar do `.gitignore`; entraram 2 deles, por engano, no commit do backend. Os arquivos continuam no disco; a remoção foi autorizada pelo usuário.
- Atualização de `padrao-projeto.md` com a implementação do Observer e deste registro.

## Observações sobre o processo

- A IA propôs cada etapa, o usuário aprovou, e os commits foram feitos pela IA depois da autorização do usuário. Um commit foi feito antes de a autorização ser pedida; o usuário apontou o erro, o commit foi desfeito e refeito com autorização, e desde então nenhum commit foi feito sem pedido expresso.
- A IA não alterou arquivos de outros integrantes sem perguntar. Os arquivos de colegas alterados estão listados nas interações 9, 10 e 12.

## Pendências

- AMANDA-F3 e AMANDA-F1: especificadas e com cenários, mas sem modelo, domínio, testes automatizados, banco, backend e frontend. Os 23 cenários delas ainda aparecem como "undefined step" no `mvn test`.
- AMANDA-F2: telas, rotas e menu do frontend ainda não foram feitos.
- DBML: sintaxe ainda não validada com `dbml2sql`.
- Matriz de rastreabilidade da F2 (regra, cenário, classe e teste).
