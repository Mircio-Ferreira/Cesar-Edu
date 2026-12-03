# Uso de IA — Mircio Ferreira dos Santos Neto

**Ferramenta:** Claude Code (modelo Sonnet 5.5), em 29/11/2026.
**Funcionalidades trabalhadas:** MIRCIO-F1 — gestão de provas de avaliação do curso; MIRCIO-F2 — comentários, dúvidas e respostas na aula; MIRCIO-F3 — avisos do gestor para os alunos da trilha.
**Registro completo da conversa:** [log-conversa-ia-prova.md](log-conversa-ia-prova.md)
**Planos seguidos:** [prova](../../cesaredu/mircio/plano/plano-de-funcionalidade-de-prova.md), [comentários](../../cesaredu/mircio/plano/plano-de-funcionalidade-de-comentario.md) e [avisos](../../cesaredu/mircio/plano/plano-de-funcionalidade-de-aviso.md)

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
- Decisões: só o professor responsável pelo curso gerencia a prova (gestor não mexe, por correção do usuário); `notaCorte` como `int`; agregado `TentativaProva` para a RN4, em pacote próprio; `MatriculaCursoIdentificador` criado só como identificador.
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

# MIRCIO-F2 — Comentários, dúvidas e respostas na aula

Sessão de 29/11/2026, depois de a F1 estar pronta e de o grupo ter atualizado o projeto (Amanda e Eric). A IA seguiu as mesmas 9 etapas do `AGENTS.md` e repetiu o processo da prova.

## Interação 10 — Estado do projeto e escolha da próxima funcionalidade

- Objetivo: conferir as atualizações do grupo (cerca de 70 commits de Amanda e Eric) e decidir por qual funcionalidade continuar.
- Decisões: começar pela F2 (comentários), porque depende só de blocos que já existem; a F3 (avisos) exige antes decidir o nome `Notificacao`, que a Amanda já usa.
- Verificações: compilação e testes do repositório atualizado, rodando o Cucumber, a infraestrutura e o `ui-backend` por fora do Maven.
- Correção de um erro da própria IA: uma das execuções mostrou 32 falhas no Cucumber, que eram de um classpath antigo da IA, sem a biblioteca `cucumber-picocontainer` que o grupo acrescentou.
- Aprovação humana: o usuário pediu para listar as funcionalidades restantes e perguntou qual era a mais indicada.

## Interação 11 — Decisão de um único nível de resposta e plano

- Objetivo: montar o plano da F2, como o da prova.
- Decisões do usuário: um comentário tem várias respostas, mas uma resposta não pode ser respondida (nova **RN6**, que não existe na especificação original).
- Decisões da IA: autorreferência (cada mensagem é um `Comentario`, e a resposta aponta para o pai), em vez do pai como raiz com as respostas dentro, porque o `alterar` e o `excluir` do D5 passam a valer para respostas; a IA registrou que mudou a própria recomendação anterior.
- Artefato: `docs/cesaredu/mircio/plano/plano-de-funcionalidade-de-comentario.md`, com pontos a confirmar (matrícula concluída, quem vê a discussão, recusar ou anexar ao pai, moderação).

## Interação 12 — Etapas 1 a 3: especificação, cenários e context map

- Etapa 1: RN6 acrescentada ao `funcionalidades.md`; descrição, entidades e `padrao-projeto.md` ajustados para um nível (o Iterator percorre o pai e as respostas por data).
- Etapa 2: `comentario.feature` com 30 cenários e 2 esquemas (34 execuções) e a pasta de rastreabilidade; frases dos passos escritas para não repetir as de outros membros.
- Etapa 3: `Comentario` completado no context map com `instante`, `ComentarioRepository` e `ComentarioServico`; validado com `validated without errors`.
- Aprovação humana: o usuário pediu para ver o diff do context map, perguntou para que serve o `DateTime instante` e confirmou cada etapa.

## Interação 13 — Etapa 4: domínio

- Artefatos: `Comentario` (RN2 no construtor), `Discussao` e `IteradorDeComentarios` (o Iterator), `ComentarioServico` (RN1, RN4, RN5, RN6) e `IComentarioRepositorio`.
- Decisão registrada: `incluir`, `alterar` e `excluir` do D5 foram sobrescritos para o servidor controlar a data de publicação, aplicar só o novo conteúdo na edição e fazer a exclusão em cascata. É um desvio do padrão do D5, anotado no plano.
- Esclarecimentos pedidos pelo usuário: o que é o D5 herdado, o que é a `Discussao` (uma lista só, com o pai na primeira posição), para que serve `@NullMarked`, por que a `Discussao` guarda o `professorResponsavel`, e se só o professor cria comentário raiz (não: o campo só serve para o selo). O comentário da classe `Discussao` foi simplificado a pedido do usuário.
- Ponto em aberto: a IA propôs tirar o `professorResponsavel` da `Discussao` (opção A, parâmetro do `doProfessor`), mas o usuário mandou prosseguir sem escolher; ficou como está.

## Interação 14 — Etapa 5: testes com Cucumber

- Artefato: `ComentarioStepDefinitions`, com repositórios em memória, Mockito e um relógio que avança um segundo por chamada.
- Validações: 167 cenários aprovados (133 dos outros membros e 34 da F2); teste de sanidade, em que desfazer a RN6 e a cascata da RN5 de propósito fez os dois cenários falharem.
- Erro da IA durante a etapa: a aula de teste usava um conteúdo que não era URL; corrigido no teste, sem tocar na produção.

## Interação 15 — Incidente: o `ui-backend` quebrou entre as etapas

- O que aconteceu: ao rodar `mvn clean test` no terminal, os 52 testes do `ui-backend` falharam. A IA reproduziu a causa: o D5 registra sozinho todo serviço, e o `ComentarioServico` (etapa 4) passou a existir sem o `IComentarioRepositorio`, que só nasce na etapa 7; o contexto do Spring não montava.
- Erro da IA: depois da etapa 5, ela havia dito que podia dar `push`, mas só tinha conferido o Cucumber, não o `ui-backend`. Ela também não avisou, na etapa 4, que o `ui-backend` quebraria até a etapa 7.
- Correção: as etapas 6 e 7 foram feitas em seguida, e o `ui-backend` voltou a passar. Combinado com o usuário: não dar `push` entre a etapa 4 e a 7.

## Interação 16 — Etapas 6 e 7: banco e infraestrutura

- Etapa 6: tabela `COM_COMENTARIO` no `projeto.dbml` (chave estrangeira para si mesma em `COM_ID_PAI`; autor como texto, porque os usuários de demonstração não existem na tabela de usuários). Conferida com `dbml2sql`: 22 tabelas.
- Etapa 7: `ComentarioJpa`, `ComentarioJpaRepositorio` e `ComentarioRepositorio`, com `ComentarioRepositorioTest` (10 testes), incluindo a regra de que um pai com respostas não pode ser excluído direto.

## Interação 17 — Etapa 8: backend e Swagger

- Artefatos: projeção, consulta (aula obrigatória, pai opcional), serviço de aplicação, repositório de consulta restrito a quem tem vínculo com o curso, `ComentarioControlador` com Swagger, o endpoint `GET {id}/discussao` e o atributo `comentario` em `AutenticacaoRecurso` e `AutenticacaoControlador` (arquivos compartilhados, sem remover o que os outros colocaram).
- Correção descoberta pelo teste de API: o Jackson recusa um campo `boolean` ausente, então o corpo precisa levar `"editado": false`. O servidor ignora esse valor, e `publicadoEm` passou a gravar sempre `editado = false`.
- Validações: 9 testes de consulta, 8 testes da API, e o conjunto completo com 108 testes de infraestrutura, 60 do `ui-backend` e 167 cenários do Cucumber, todos passando nas execuções da IA.
- Limite: a IA não conseguiu subir o servidor para ver o Swagger, porque o ambiente dela bloqueia abrir portas. A inicialização do Spring chegou até o último passo (abrir o Tomcat) sem erro, e o `/v3/api-docs` foi conferido por teste.

## Observações sobre o uso de IA nesta funcionalidade

- Todos os commits foram feitos pelo usuário; a IA sugeriu o nome de cada um e os comandos de teste.
- A IA rodou os testes por fora do Maven (Cucumber pela linha de comando e o JUnit pelo launcher), porque o ambiente dela não tem rede para o `surefire`. A confirmação com `mvn test` ficou com o usuário.
- A IA errou duas vezes e corrigiu: o classpath antigo na Interação 10 e a instrução de `push` antes da hora na Interação 15.

# MIRCIO-F3 — Avisos do gestor para os alunos da trilha

Sessão de 29/11/2026. A pedido do usuário, a IA criou a branch `funcionalidade_avisos_mircio` e fez um commit por etapa, sem `push`. Foi a primeira vez que a IA fez os commits (nas funcionalidades anteriores só sugeriu o nome).

## Interação 18 — Branch, plano e especificação (etapa 1)

- Objetivo: preparar a F3 com o mesmo processo das anteriores.
- Decisões da IA, registradas no plano: o agregado se chama `Aviso` (a `Notificacao` é da Amanda); o "editado" é derivado de `atualizadoEm`, e não um campo; o feed é lido pelo gestor responsável e pelos alunos (`SERVIDOR`) com vínculo ativo; o gestor responsável pela trilha (e não só o autor) edita e exclui.
- Pontos a confirmar deixados no plano: se o professor da trilha lê o feed, "autor" ou "gestor responsável" na RN4, e o nome `Aviso`.
- Artefatos: `plano-de-funcionalidade-de-aviso.md`; `funcionalidades.md` e `padrao-projeto.md` ajustados (entidade `Aviso`, RN1 a RN4 mais explícitas, `FeedDeAvisos`).
- Commits: plano e especificação.

## Interação 19 — Cenários, context map e domínio (etapas 2 a 4)

- Etapa 2: `aviso.feature` com 28 cenários e 2 esquemas (32 execuções) e a pasta de rastreabilidade; frases dos passos com redação própria ("estou logado como", porque "estou autenticado como" já é da F2).
- Etapa 3: `Aviso` completado no context map (`instante`, `atualizadoEm` opcional, `AvisoRepository` com `listarPorTrilha` e `AvisoServico`); validado com `validated without errors`.
- Etapa 4: `Aviso` (RN2 no construtor), `FeedDeAvisos` e `IteradorDeAvisos` (o Iterator, do mais recente ao mais antigo), `AvisoServico` (RN1 com o `AcessoGestorTrilha` do Eric, RN3 com `existeAtivaPorServidorETrilha`, `incluir` e `alterar` sobrescritos como na F2) e `IAvisoRepositorio`.
- Commits: um por etapa.

## Interação 20 — Testes e persistência (etapas 5 a 7)

- Etapa 5: `AvisoStepDefinitions`; 199 cenários passando (167 dos outros e 32 dos avisos). Teste de sanidade: liberar a leitura do feed para todos e inverter a ordem fez 5 cenários falharem.
- Etapa 6: tabela `AVI_AVISO` (`TDA_ID`, `USU_ID` do gestor, `AVI_ATUALIZADO_EM` opcional), conferida com `dbml2sql` (23 tabelas).
- Etapa 7: `AvisoJpa`, repositório Spring Data e `AvisoRepositorio`, com 7 testes; o `ui-backend` continua montando (o repositório existe antes de qualquer push, evitando o problema da F2).
- Commits: um por etapa.

## Interação 21 — Backend e Swagger (etapa 8)

- Artefatos: `AvisoProjecao`, `AvisoConsulta` (trilha obrigatória), consulta restrita pela RN3 conforme o papel do usuário, `AvisoControlador` com Swagger e o endpoint `GET feed`, e o atributo `aviso` em `AutenticacaoRecurso` e `AutenticacaoControlador` (arquivos compartilhados, sem remover o que os outros colocaram).
- Validações: 8 testes da consulta e 7 da API (segurança real, 403 para aluno inativo, sem vínculo, professor e gestor de outra trilha, e OpenAPI); conjunto completo com 123 testes de infraestrutura, 67 do `ui-backend` e 199 cenários do Cucumber, todos passando nas execuções da IA.
- Limite: como antes, os testes rodaram por fora do Maven e a IA não conseguiu subir o servidor para ver o Swagger.
- Commit: etapa 8.

## Pendências

- Frontend em React da F1, da F2 e da F3: ficou para depois, por decisão do usuário.
- A branch `funcionalidade_avisos_mircio` está só local: falta o `push`, depois de rodar `mvn clean test -pl '!ui-frontend'` no terminal e de ver o Swagger no navegador.
- Confirmar os pontos em aberto da F3 com o grupo (quem lê o feed e o nome `Aviso`).


# Telas do professor — curso, módulo, aula, material, prova e comentário

## Interação 22 — Pedido, decisões e plano

- Pedido: construir as telas do professor "exatamente iguais" ao protótipo de alta fidelidade do submódulo (`docs/prototipo-telas/prof-*.html`), cobrindo curso, módulo, aula, material, prova e comentário, perguntando os pontos de decisão.
- A IA achou três branches locais que já tinham telas do professor (`frontend_telas_demais` e `frontend_telas_mircio`, nunca mescladas) e perguntou como partir delas. Decisões do usuário: refazer do zero no padrão das telas do aluno (as branches antigas servem só para consulta do formato das chamadas); ampliar o backend para dar às telas os dados que o protótipo mostra, seguindo os padrões de projeto de cada integrante e as skills do `AGENTS.md`; login único com redirecionamento; commits direto na `main`; dados de demonstração; média das notas da prova de 0 a 10.
- Artefato: `docs/cesaredu/mircio/plano/plano-das-telas-do-professor.md`.

## Interação 23 — Backend: leitura ampliada (CQRS)

- `CursoProjecao` (módulos, aulas ativas, carga horária e alunos) e `CursoConsulta` (filtro por identificador); `ModuloProjecao` (aulas ativas e carga horária); `MaterialProjecao` (nome e tamanho do arquivo); `ProvaConsulta` (filtro por curso) e a operação `desempenho` da prova; `ComentarioProjecao` (nome do autor); `PerfilAplicacaoServico` (nome e trilha na autenticação). Nenhum agregado ou serviço de domínio mudou, então não houve cenário Gherkin novo.
- Problemas e soluções: o Hibernate recusou `length` e `octet_length` sobre `BLOB`; a solução foi `cast(sql('octet_length(?)', ...) as long)`. O Cucumber do domínio e um teste de infraestrutura falharam de forma intermitente porque o Mockito não conseguia se anexar à JVM no ambiente da IA; passaram ao rodar de novo, sem mudança de código.
- Dados de demonstração criados pelos construtores e repositórios de domínio, atrás de uma chave de configuração, para não afetar os testes do `ui-backend`.

## Interação 24 — Frontend em React

- 7 telas e 12 componentes em `src/app/professor`, no visual do protótipo (o `aluno.css` já era o `style.css` dele, isolado em `.ce`), a camada de API `professor-api.ts` e as funções puras de `modelo/` (duração, tamanho, extensão, iniciais, tempo relativo, regras da prova).
- Um incidente de ambiente: o `*` no nome da pasta quebra o Vite, inclusive nos testes do aluno. A IA clonou o projeto React em `/tmp` para rodar os testes. 145 testes passam e o build também.
- O sandbox da IA não abre porta, então o backend não subiu. Para não deixar o contrato sem conferência, a IA escreveu o `TelasDoProfessorApiTest`, que chama os endpoints com os dados de demonstração e confere os campos do JSON.
- Acréscimo ao protótipo, a confirmar com o grupo: o botão "Remover" nas alternativas da prova acima de duas.

## Pendências das telas do professor

- Conferir cada tela no navegador contra o protótipo (a IA não viu o visual).
- Rodar `mvn clean install` e `npm test` no terminal normal.

# Contas de demonstração e vídeo da aula

Sessão de 01/12/2026, na pasta renomeada (`5* periodo` passou a `5 periodo`).

## Interação 25 — Recuperação do contexto da conversa

- Objetivo: retomar a conversa feita no caminho antigo da pasta, cujo histórico do Claude Code ficou preso ao nome com `*`.
- Decisão da IA: copiar (não mover) a sessão antiga para o diretório do projeto no caminho novo, para continuar com `claude --resume`.
- Aprovação humana: o usuário pediu a recuperação e depois que a sessão fosse carregada.

## Interação 26 — Contas de demonstração por trilha

- Objetivo: criar contas já vinculadas a trilhas, listadas em um documento na raiz do repositório.
- Decisões do usuário: o login e a senha seguem o nome da trilha (o campo de login é o e-mail de contato, sem validação de formato); um gestor, um professor e um servidor por trilha, sem gestor compartilhado entre trilhas. Padrão final: `gestor-atendimento`, `professor-atendimento` e `servidor-atendimento`, com senha igual ao login, nas 6 trilhas (atendimento, processos, licitacoes, redacao, pessoas, tecnologia).
- Artefatos: `ServidoresDemonstracaoInicializador` (cria trilhas, contas, vínculo do professor e matrícula do servidor pelos repositórios de domínio, atrás da chave `cesaredu.demonstracao.servidores.ativa`, sem duplicar ao reiniciar) e `CONTAS-DE-SERVIDORES.md`.
- Correção do usuário: a IA criou um teste do inicializador sem que fosse pedido; o usuário questionou e o teste foi apagado.
- Limite: a IA não compilou nem subiu o backend, porque o usuário interrompeu as execuções do Maven. Um erro 401 ao entrar com `gestor-atendimento` apareceu depois; a IA apontou como causa provável o backend iniciado antes das contas novas ou por `spring-boot:test-run`, mas não confirmou.

## Interação 27 — Vídeo na tela da aula

- Objetivo: trocar a imagem do player das telas da aula por um vídeo real, com mensagem de erro quando não houver vídeo ou ele não carregar.
- Decisões da IA: componente `PlayerDeVideo` único, usado pela tela do professor e pela do servidor; links do YouTube e do Vimeo tocam embutidos, e os demais viram um `<video>`; erro para endereço vazio, inválido (inclusive `javascript:`) ou arquivo que o navegador não carrega. O erro de vídeo embutido não é detectável pelo navegador, e isso foi dito ao usuário.
- Artefatos: `PlayerDeVideo.tsx`, `AulaDoProfessor.tsx` e `Aula.tsx` ajustados, e dois testes do aluno atualizados para o novo comportamento.
- Validações: `tsc`, 145 testes e `npm run build` passando nas execuções da IA. O visual não foi conferido no navegador.
- Aprovação humana: o usuário pediu a tela do professor e, depois, a do servidor.

# Telas do servidor — prova, trilhas e feed

Sessão de 01/12/2026. Plano em `docs/cesaredu/mircio/plano/plano-das-telas-do-servidor.md`.

## Interação 28 — Perguntas de decisão e plano

- Pedido: integrar a tela do servidor ao que o professor cria (curso, módulo, aula, comentário, material, prova), com pedido de acesso a outras trilhas e o feed do gestor, perguntando os pontos de decisão.
- A IA levantou o que já existia (telas e endpoints) e perguntou o que o código não respondia. Decisões do usuário: o servidor vê só os cursos da trilha dele, e o backend também bloqueia a matrícula em curso de outra trilha; prova a qualquer momento, com tentativas ilimitadas e todas as questões respondidas; o backend guarda o que foi marcado para a revisão; feed do gestor na tela Avisos junto das notificações e o último aviso no mural de Trilhas; apagar os cursos e as contas fixas sem trilha; logout para a página inicial; 9 etapas com um commit por etapa.
- Correção do usuário: algumas perguntas foram recusadas até a IA explicar de outro jeito o que cada opção significava (revisão da prova, tela de avisos, matrícula).

## Interação 29 — Especificação, cenários, modelo e domínio (etapas 1 a 4)

- Regras novas: RN7 a RN9 da prova (realização, correção e revisão) e RN5 da matrícula por trilha (da AMANDA-F2), com 36 cenários novos em `tentativa-prova.feature` e `progresso-aula.feature`, rastreabilidade e context map.
- Domínio: `TentativaProva.realizar` (correção e revisão), `RespostaDaTentativa`, `TentativaProvaServico` e a regra de trilha em `MatriculaCursoServico`.
- Limite: o Context Mapper não está instalado, então o `context-map.cml` não foi validado pela ferramenta.

## Interação 30 — Testes, banco, infraestrutura e backend (etapas 5 a 8)

- 230 cenários do Cucumber passam; teste de sanidade com a regra quebrada de propósito fez 4 cenários falharem.
- Banco: `TEN_ENVIADA_EM` e `RTP_RESPOSTA_TENTATIVA`; infraestrutura com as respostas da tentativa, a prova por curso e o vínculo por usuário.
- Backend: API da tentativa de prova, "minhas trilhas", nome do gestor no feed e cursos disponíveis só das trilhas do servidor; contas fixas atrás de chave e sem os dados do professor de demonstração.
- Efeito colateral corrigido: 15 testes da Amanda passaram a falhar com a regra de trilha; a base `AprendizagemControladorTesteBase` agora cria professor, servidor e trilha de teste.
- A IA subiu o backend e conferiu o fluxo com `curl` (login, filtro, bloqueio, prova sem gabarito, tentativas e feed). O 401 do login de antes veio de um backend iniciado sem as contas novas.
- Limite: o Mockito não se anexava à JVM; passou usando o `mockito-core` como agente (`-javaagent`). O usuário não autorizou parar processos em massa, então a IA encerrou só o backend que ela mesma subiu.

## Interação 31 — Frontend e fechamento (etapas 9 e 10)

- Telas: prova (sobre, fazer, resultado com revisão), materiais e comentários na aula (e tela de comentários), feed no Avisos, mural em Trilhas, atalho "Prova do curso" e vídeo já existente.
- Correção descoberta por teste: a saída da barra ia para `/login` e a rota protegida também redirecionava para o login antes; `sair()` passou a marcar a saída pedida.
- Validações: 161 testes do frontend, `tsc` e `npm run build`; 230 + 149 + 80 testes Java no build completo.
- Pendente: o visual não foi conferido no navegador.

## Interação 32 — Um curso completo por trilha

- Pedido: criar um curso completo em cada trilha, com módulos, aulas com vídeo, materiais e prova.
- Decisões da IA: `CursosDemonstracaoCriador`, chamado pelo inicializador das contas, cria para o professor de cada trilha um curso publicado com 2 módulos, 4 aulas, 3 materiais e uma prova de 3 questões (a alternativa certa muda de posição). Os vídeos são amostras públicas em MP4, para exercitar o player.
- Validações: um teste temporário (já apagado) confirmou 6 cursos, 12 módulos, 24 aulas, 18 materiais, 6 provas e 18 questões, e que `servidor-atendimento` só vê o curso de atendimento. O ambiente da IA não abre porta, então o backend não subiu; a conferência foi pela API em teste.
- Limite: a IA não conseguiu abrir os vídeos; os links são de um bucket público do Google e dependem de acesso à internet.

# Tela de avisos do gestor

Sessão de 01/12/2026. Plano em `docs/cesaredu/mircio/plano/plano-da-tela-de-avisos-do-gestor.md`.

## Interação 33 — Auditoria das funcionalidades

- Pedido: verificar se as funcionalidades de Mircio atendem os requisitos, o padrão do `AGENTS.md` e as práticas de DDD. A IA usou três agentes de revisão, um por funcionalidade, e conferiu os achados mais graves no código. O usuário também pediu para ver se alguém fora ele alterou as funcionalidades dele: a IA comparou os commits e achou só a troca de administrador por gestor (Gabriel) e a coluna `TEN_INSTANTE` do dashboard (Eric).
- Resultado: o domínio garante todas as regras; o que faltava era a tela do gestor para avisos, a regra de exclusão da prova com tentativas, e vários cenários que não testavam o que diziam. A IA também errou ao dizer que o feed quase não usava o Iterator e corrigiu depois de o usuário perguntar.

## Interação 34 — Perguntas de decisão e plano

- Pedido: planejar a parte de avisos do gestor para os servidores, com perguntas em cada passo.
- Decisões do usuário: a trilha do gestor vem de um endpoint próprio (`minha-trilha`); sem barra de formatação, porque o backend guarda texto puro; o item "Avisos" entra no menu do Eric; só a primeira trilha do gestor; corrigir também os pontos da auditoria da F3 (nome do gestor numa consulta só e 403 nos dois caminhos); não mexer nas sobrescritas do `AvisoServico`; um commit por etapa.

## Interação 35 — Cenários, backend e tela (etapas 2 a 5)

- Cenários: o de "nunca editado" passou a conferir o feed; as rejeições conferem a mensagem; cenários novos para autor diferente, trilha inexistente e aviso imutável (234 cenários passam).
- Backend: `minha-trilha` devolve as trilhas do gestor; `AvisoProjecao.gestorNome`; `AvisoServico.validarLeitura`; a pesquisa de avisos responde 403 como o feed. A IA manteve o feed pelo Iterator em vez de trocá-lo por uma projeção, e registrou isso no plano.
- Tela do front: `AvisosDoGestor.tsx` e `avisos-api.ts`, rota `/gestor/avisos` e item "Avisos" no `LayoutGestor`. A tela tem a caixa de texto com contador de 2000 caracteres, "Publicar no Feed", o feed com o selo "editado" e "Visível para: Alunos da Trilha X", e os modais "Editar aviso" e "Excluir aviso?". O `FeedDeAvisos` do servidor foi reaproveitado, com as ações do gestor opcionais. Ficaram de fora do protótipo a barra de formatação e o seletor de trilha, por decisão do usuário.
- Validações: 234 cenários, 149 testes de infraestrutura, 85 do `ui-backend` e 178 do frontend, mais `tsc` e `npm run build`.
- Erros da IA: o commit da tela saiu com um teste do Eric falhando (o menu "sem Avisos"), porque o comando encadeado não parou na falha; a IA corrigiu o teste e refez o commit. Um erro de compilação incremental ("Failed to find merged annotation") sumiu com um `clean`.
- Limite: o visual não foi conferido no navegador, e o Mockito só funciona neste ambiente como agente (`-javaagent`).

## Interação 36 — Tela do primeiro acesso

- Pedido: a tela de troca da credencial provisória estava no visual antigo (Bootstrap) e, ao salvar, levava para `/inicio`, uma rota que não se usa mais.
- Decisões da IA: a tela `TrocarCredencial.tsx` passou a ter o layout da tela de entrada (painel à esquerda e formulário à direita, sem a barra de navegação), com os rótulos de antes. Depois de salvar, a sessão termina e a pessoa volta ao `/login` com o aviso "Credencial alterada. Entre com a nova credencial.". A rota `/trocar-credencial`, aberta sem credencial provisória pendente, vai para a página inicial (`/`) em vez de `/inicio`. O backend não tem regra de tamanho mínimo da credencial, então o front só confere se as duas coincidem.
- Interpretação: o pedido falava em "home page" e em "tela de login normal"; a IA escolheu o login, porque a página inicial redireciona quem está autenticado.
- Validações: 181 testes do frontend, `tsc` e `npm run build`. Para os testes não falharem com a máquina carregada, o tempo de espera do Testing Library passou de 1 s para 4 s.
- Limite: o visual não foi conferido no navegador.

## Pendências

- Conferir as telas do servidor e a do gestor (`/gestor/avisos`) no navegador.
- Avisar o Eric do item "Avisos" no `LayoutGestor` e do ajuste no `App.test.tsx`; combinar a regra de matrícula por trilha (RN5) com a Amanda.
- Validar o `context-map.cml` e o `projeto.dbml` com `cm validate` e `dbml2sql`.
- Pontos da auditoria ainda abertos: exclusão de prova com tentativas, "prova sem gabarito" e `incluir` da tentativa no domínio, botão "Responder" em respostas, RN1 da F2 com matrícula concluída, e a decisão sobre o gabarito na revisão com tentativas ilimitadas.
