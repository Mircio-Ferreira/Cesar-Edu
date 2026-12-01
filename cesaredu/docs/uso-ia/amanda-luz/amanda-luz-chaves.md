# Uso de IA — Amanda Luz Chaves

**Ferramenta:** Claude Code (modelos Sonnet 5.5 e Opus 5.5), em 29/11/2026.
**Funcionalidades trabalhadas:** documentação do projeto, AMANDA-F2 (progresso e consumo de aulas do curso) e AMANDA-F1 (solicitação de acesso a outras trilhas). AMANDA-F3 tem cenários de teste, mas ainda não foi implementada.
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

## Interação 13 — Voltar antes da mudança na UI e merge com a main

- Contexto: depois da F2, a IA fez as telas do aluno e um endpoint de cursos disponíveis (4 commits). Enquanto isso, o PR da F2 foi juntado à `main`, que também recebeu o trabalho do Eric.
- Pedido da Amanda: voltar para o commit anterior à mudança na UI e ajustar o merge.
- Decisões: guardar os 4 commits na branch `backup/telas-amanda-f2`, voltar `funcionalidades_amanda` ao último commit enviado (`ce3332e`) e trazer a `main`. Como o `ce3332e` já estava dentro da `main`, o merge foi um avanço direto, sem conflito.
- Validações: nenhum `.class` voltou ao Git; nenhum passo de teste duplicado entre as classes (167 frases); o domínio mesclado e todos os passos de teste compilam com `javac`; no `mvn test` do domínio, 102 testes, 0 falhas e 23 erros, todos "undefined step" das features da F1 e da F3. O build vermelho que o amigo da Amanda relatou é compatível com essas features sem passos, e não indica falha do merge; a causa exata dele não foi confirmada.

## Interação 14 — AMANDA-F1, etapas 1 e 2: especificação e cenários

- Objetivo: reaproveitar o que o Eric entregou (agregado, serviço e API de `solicitar`) e fazer só o que faltava.
- Decisões: trocar "secretaria" por "gestor da trilha", porque o modelo do Eric não tem secretaria; a RN1 já era aplicada pelo serviço dele, então os cenários ficam só com os casos que não bloqueiam (pedido pendente em outra trilha e pedido rejeitado antes); RN2 e RN3 são novas.
- Artefatos: `funcionalidades.md`, `solicitacao-trilha.feature` (10 cenários, 13 execuções) e `cenarios-de-teste-de-solicitacao-trilha.md`.
- Aprovação humana: a Amanda aprovou o plano e o escopo do front ("só os endpoints").

## Interação 15 — AMANDA-F1, etapas 3 e 4: modelo e domínio

- Decisões: agregado `Notificacao`, evento `SolicitacaoRegistrada` e observador `NotificadorDeGestor`, em blocos novos do context map; objeto de valor `Justificativa` (10 a 500 caracteres); alteração **só aditiva** no `SolicitacaoAcessoTrilhaServico` do Eric, **autorizada pela Amanda**: um construtor extra com o publicador e o relógio (o antigo passa a delegar a ele, então os testes do Eric não mudam) e, no `solicitar`, a validação e a publicação do evento depois de gravar.
- Validações: Context Mapper 6.12.0, `validated without errors`, executado pela Amanda; compilação com `javac -Xlint:all`, sem erros nem avisos, incluindo os testes do Eric.

## Interação 16 — AMANDA-F1, etapa 5: automação dos cenários

- Decisão: contexto de teste próprio (`ContextoSolicitacaoTrilha`), em vez do `CadastroTrilhaCenario` do Eric, porque cada classe de passos dele cria o seu contexto (os passos dele não enxergam o meu estado) e o dele monta o serviço sem publicador. As frases de contexto do `.feature` foram trocadas por frases distintas das dele.
- Validações: conferência estática de que cada um dos 29 passos casa com exatamente uma definição; simulação das 13 execuções com os passos reais e o Observer ligado. A Amanda confirmou no Cucumber de verdade (`mvn test` do domínio): 129 testes, 0 falhas e 10 erros, que são os 10 cenários da F3, ainda sem passos. O total que a IA tinha previsto (102) estava errado; 129 é a soma das execuções de cenário de todos os `.feature`.

## Interação 17 — AMANDA-F1, etapas 6 e 7: banco e infraestrutura

- Decisões: tabela `NOT_NOTIFICACAO` ligada ao `USU_USUARIO` do Eric; persistência da notificação; consulta de leitura "outras trilhas do aluno", feita com dois `select` simples montados em Java, em vez de um `case when exists` único, para evitar um erro de HQL só visível no Maven. As entidades do Eric são apenas lidas.
- Validações: `mvn test` da infraestrutura, 81 testes, `BUILD SUCCESS`. A sintaxe do DBML não foi validada, por falta do `dbml2sql`.

## Interação 18 — AMANDA-F1, etapa 8: backend

- Decisões: `GET /outra-trilha` (só servidor) e `GET /notificacao/minhas`, com Swagger; o `POST solicitar` do Eric continua sendo o ponto de entrada e passa a aplicar a RN2 e a RN3 pelo serviço; a notificação passou a dizer o nome do servidor, e não o id numérico.
- Correção: um teste esperava 422 para justificativa só com espaços, mas a validação `@NotBlank` da requisição da ERIC-F3 recusa antes, com 400. O teste passou a aceitar os dois caminhos; o controlador do Eric não foi alterado.
- Validações: `mvn test` com 43 testes no `ui-backend`, incluindo os do Eric e os da F2.

## Interação 19 — AMANDA-F1, etapa 9: frontend (apenas os endpoints)

- Decisão: por pedido da Amanda, só as chamadas à API (`listarOutrasTrilhas`, `solicitarAcessoATrilha`, `listarMinhasNotificacoes`) e a função `justificativaValida`, que repete no navegador a regra do backend; sem telas, rotas nem menu.
- Validações: `tsc` sem erros e `npm test`, 31 testes aprovados.

## Interação 20 — AMANDA-F3, etapas 1 a 10, feitas de uma vez

- Contexto: a Amanda pediu "faça a f3 agora, só me chame quando precisar testar algo, pode ir fazendo os commits da forma que estava sendo feita". É uma exceção à regra de commitar só depois de aprovação: valeu só para a F3, com um commit pequeno por etapa.
- Decisões da IA, sem aprovação prévia da Amanda (a revisar): nota inteira de 1 a 5; comentário opcional de até 1000 caracteres, e em branco vale como sem comentário; matrícula concluída também avalia, e só a inativa ou a ausência de matrícula impede; média aritmética de todas as avaliações; o resumo (média e total) fica em um agregado próprio, `ResumoAvaliacaoCurso`, atualizado pelo observador `RecalculadorDeMediaDoCurso`, sem alterar o `Curso` do Gabriel; endpoints `POST avaliar`, `GET minha` e `GET resumo`, sem pesquisa; só as chamadas à API no front, como na F1.
- Artefatos: especificação e cenários (14 execuções), context map, domínio, passos Cucumber, tabelas `AVC_AVALIACAO_CURSO` e `RAC_RESUMO_AVALIACAO_CURSO`, entidades e repositórios JPA, serviço de leitura, controlador com Swagger e `avaliacao-curso-api.ts`.
- Arquivos de colegas: nenhum foi alterado nesta funcionalidade.
- Validações feitas: conferência estática de que os 55 passos casam com uma única definição; simulação das 14 execuções com os mesmos passos; compilação com `javac` do domínio, da infraestrutura, do backend e dos testes; `tsc` sem erros e `npm test` com 38 testes aprovados.
- Maven: a Amanda rodou o `mvn test` do domínio, da infraestrutura e do `ui-backend`, e passaram. A primeira rodada do backend falhou por um erro do NullAway (comentário `@Nullable` passado a parâmetro não nulo), que o `javac` da IA não detecta; o controlador passou a enviar texto vazio quando o comentário falta.
- Context Mapper 6.12.0: a Amanda validou o `context-map.cml` da F3, "validated without errors" (o `InterruptedException` que aparece depois é só ruído do encerramento da ferramenta).
- **Não verificado:** a sintaxe do DBML.

## Interação 21 — Telas do servidor no visual do protótipo (branch `telas`)

- Contexto: a Amanda pediu as telas de todas as funcionalidades dela iguais às do submódulo `prototipo-telas`, em React, com a tela inicial. Depois de aprovar o plano e os três pontos de decisão, autorizou seguir as etapas sozinha, com um commit por etapa, chamando-a só para testar.
- Decisões escolhidas pela Amanda: CSS do protótipo isolado (sem importar globalmente), alterar os arquivos compartilhados só no necessário (`rotas.tsx`, `App.tsx`, `Login.tsx`) e mostrar só o que o backend já entrega; restaurar o endpoint "cursos disponíveis" do backup.
- Decisões da IA, a revisar: renomear com `ce-` as classes do protótipo que o Bootstrap também define; mapear a tela "Avisos" para as notificações da F1 (o mural do gestor não existe no backend); não fazer "Meus pedidos", dados da trilha, vídeo, materiais, comentários e prova; os três cartões da tela inicial levam ao mesmo login.
- Artefatos: `app/aluno/` (CSS isolado, componentes, hooks, modelo, páginas e testes), o commit `8283371` do backup (cursos disponíveis e dados de curso e aula nas consultas) e as rotas do servidor.
- Alterações em arquivos de colegas, todas necessárias à tela inicial e ao layout sem a barra escura: `rotas.tsx`, `App.tsx`, `Login.tsx` e uma asserção de `App.test.tsx` (que esperava a barra no login).
- Validações: `tsc` sem erros, `vite build` e 88 testes de frontend aprovados, com o `fetch` simulado. O backend restaurado compila com `javac`.
- **Não verificado:** a aparência em um navegador (o sandbox da IA bloqueia o Chrome), e o `mvn test` da infraestrutura e do `ui-backend` depois da restauração do endpoint.

## Observações sobre o processo

- A IA propôs cada etapa, o usuário aprovou, e os commits foram feitos pela IA depois da autorização do usuário. Um commit foi feito antes de a autorização ser pedida; o usuário apontou o erro, o commit foi desfeito e refeito com autorização, e desde então nenhum commit foi feito sem pedido expresso.
- A IA não alterou arquivos de outros integrantes sem perguntar. Os arquivos de colegas alterados estão listados nas interações 9, 10, 12 e 15.

## Pendências

- AMANDA-F3: implementada em todas as etapas, com os testes aprovados no Maven. Falta só validar a sintaxe do DBML.
- Telas do servidor: feitas na branch `telas`; falta conferir a aparência no navegador e rodar o `mvn test` da infraestrutura e do `ui-backend` com o endpoint de cursos disponíveis restaurado. A branch `backup/telas-amanda-f2` guarda a primeira versão das telas da F2.
- DBML: sintaxe ainda não validada com `dbml2sql`.
- Avisar o grupo antes do pull request: as mudanças em arquivos de colegas (Gabriel: `MatriculaCursoJpa`, `ProgressoAulaJpa`, `CursoJpaRepositorio`, `App.tsx`, `rotas.tsx`, `Login.tsx` e uma asserção de `App.test.tsx`, nas telas novas; Mircio: `AutenticacaoControlador` e `AutenticacaoRecurso`; Eric: `SolicitacaoAcessoTrilhaServico`) e a remoção dos `.class` do controle de versão.
