# Plano de implementação — AMANDA-F1, AMANDA-F2 e AMANDA-F3

**Responsável:** Amanda Luz Chaves
**Perfil:** Aluno (papel `SERVIDOR`)
**Complexidade:** F1 Fácil, F2 Média, F3 Fácil (alternativa 2 do trabalho: 1 média e 2 fáceis)
**Subdomínio:** cesaredu
**Padrão de projeto:** Observer (ver [padrao-projeto.md](../padrao-projeto.md))
**Fonte da especificação:** [funcionalidades.md](../funcionalidades.md)
**Cenários:** [cenarios-teste-bdd.md](../cenarios-teste-bdd.md)
**Situação:** F2, F1 e F3 implementadas na branch `funcionalidades_amanda` (com as telas do servidor, no visual do protótipo). Os testes da F3 passaram no Maven da Amanda (domínio, infraestrutura e `ui-backend`); o context map também foi validado pelo Context Mapper, sem erros. As telas foram refeitas na branch `telas`, no visual do `docs/prototipo-telas`, e o endpoint de cursos disponíveis voltou do backup. Os testes de frontend passam (88), mas o visual não foi conferido em um navegador pela IA, e o backend restaurado (cursos disponíveis) ainda não foi rodado no Maven.

Um único plano cobre as três funcionalidades, porque elas compartilham o agregado `MatriculaCurso` e a infraestrutura do Observer.

## 1. Funcionalidades

### AMANDA-F1 — Solicitação de acesso a outras trilhas de aprendizagem (Fácil)

O aluno pede acesso a uma trilha de outra secretaria, com justificativa. O sistema registra o pedido para análise do gestor e notifica o gestor da trilha.

**Entidades:** Aluno, TrilhaDeAprendizagem, SolicitacaoTrilha, Notificacao, Gestor

| RN | Regra | Complexidade |
|---|---|---|
| RN1 | Não permite nova solicitação se já houver solicitação pendente ou vínculo ativo na trilha. | Baixa |
| RN2 | Justificativa com 10 a 500 caracteres válidos. Não aceita texto em branco ou só com espaços. | Baixa |
| RN3 | Ao registrar a solicitação, o gestor responsável pela trilha recebe uma notificação. | Baixa |

### AMANDA-F2 — Progresso e consumo de aulas do curso (Média)

O aluno se matricula no curso, conclui aulas e acompanha o percentual. O sistema conclui a matrícula em 100%, registra o log diário de estudo e calcula a sequência de dias consecutivos (streak).

**Entidades:** Aluno, Curso, Aula, Matricula, ProgressoAula, LogEstudo

| RN | Regra | Complexidade |
|---|---|---|
| RN1 | Só aluno com matrícula ativa acessa conteúdo e registra progresso. | Baixa |
| RN2 | Concluir uma aula recalcula o percentual do curso. Em 100%, a matrícula passa a concluída. | Média |
| RN3 | A primeira aula concluída no dia grava o log de estudo e incrementa a sequência de dias consecutivos. | Média |

### AMANDA-F3 — Avaliação e feedback do curso (Fácil)

O aluno dá nota (estrelas) e comentário a um curso em que está matriculado, mesmo sem concluir. O sistema atualiza a média do curso.

**Entidades:** Aluno, Curso, Matricula, AvaliacaoCurso

| RN | Regra | Complexidade |
|---|---|---|
| RN1 | Só aluno com matrícula ativa avalia, tendo concluído ou não. | Baixa |
| RN2 | Uma avaliação por aluno por curso. Se já existe, o aluno pode alterar nota e comentário. | Baixa |
| RN3 | Depois de enviar ou alterar, a média aritmética e o total de avaliações do curso são recalculados. | Baixa |

## 2. Situação atual do repositório

- **Cenários BDD:** já existem `solicitacao-trilha.feature`, `progresso-aula.feature` e `avaliacao-curso.feature` em `dominio-cesaredu/src/test/resources/features`, sem step definitions.
- **Context map:** `docs/cesaredu/context-map.cml` já atribui à Amanda os agregados `MatriculaCurso`, `ProgressoAula`, `LogEstudo`, `AvaliacaoCurso` e `Certificado`, e divide `SolicitacaoAcessoTrilha` com o Eric. Nenhum deles tem `Service` nem `Repository`. Não há agregado `Notificacao`.
- **Banco:** `docs/cesaredu/projeto.dbml` já tem `MTC_MATRICULA_CURSO`, `PRA_PROGRESSO_AULA` e `CER_CERTIFICADO`. O Gabriel as criou para consulta. Faltam o percentual, a data de conclusão da aula, o log, a avaliação, a solicitação e a notificação.
- **Infraestrutura existente que lê as tabelas da Amanda:**
  - `infraestrutura...integracao.MatriculaCursoJpa` e `ProgressoAulaJpa` são entidades JPA só de leitura, sem agregado de domínio.
  - `CursoJpaRepositorio` (Gabriel) libera o curso ao servidor com matrícula `MTC_SITUACAO = 'ATIVA'`.
  - `AulaJpaRepositorio` (Gabriel) usa `ProgressoAulaJpa` para impedir a exclusão de aula com progresso.
  - `MatriculaReferenciaJpaRepositorio` (Mircio) referencia `MatriculaCursoJpa` na tentativa de prova.
- **Identificadores:** `MatriculaCursoIdentificador` já existe (criado pelo Mircio), só o identificador. `UsuarioIdentificador` e `TrilhaDeAprendizagemIdentificador` não existem em código.
- **Eric:** nenhum commit. `Usuario`, `TrilhaDeAprendizagem`, `Professor` e `MatriculaTrilha` existem apenas no context map.
- **Segurança:** usuários em memória em `SegurancaConfiguracao` (`a`, `professor`, `servidor`, `u`). O aluno é o papel `SERVIDOR`, identificado pelo login. `MTC_SERVIDOR` guarda esse login.
- **D5:**
  - `AgregadoServicoAbstrato` não tem gancho depois de gravar, e as ações herdadas (`incluir`, `alterar`) não devem ser sobrescritas.
  - `AgregadoRegistrador` registra sozinho só serviços e repositórios. Observadores precisam de configuração Spring explícita.
- **Cucumber:** não há `cucumber-picocontainer`. Cada classe de steps tem estado próprio, e uma mesma frase não pode ter duas step definitions.

## 2.1 O context map como guia

O context map continua sendo a fonte de verdade para nomes, agregados e referências, como no plano do Mircio.

- **Já modelado e mantido:**
  - `MatriculaCurso` (servidor, curso, situacao, percentualConclusao)
  - `ProgressoAula` (matricula, aula, concluida)
  - `LogEstudo` (servidor, data)
  - `AvaliacaoCurso` (matricula, nota, comentario)
  - `SolicitacaoAcessoTrilha` (servidor, trilha, justificativa, situacao, parecer)
- **A completar na etapa 3:**
  - `Service` e `Repository` de cada agregado.
  - `dataConclusao` em `ProgressoAula`.
  - Os agregados `Notificacao` e `ResumoAvaliacaoCurso`.
  - Os eventos do Observer.
- **Referências por identificador:** `CursoIdentificador`, `AulaIdentificador`, `UsuarioIdentificador` e `TrilhaDeAprendizagemIdentificador`. Nenhum agregado guarda o objeto referenciado.
- **Fora do escopo:** `Certificado` está atribuído à Amanda no mapa, mas não aparece em F1, F2 nem F3. Não será implementado neste plano.

## 3. Decisões de projeto

| Tema | Decisão |
|---|---|
| Agregados | `MatriculaCurso`, `ProgressoAula`, `LogEstudo` e `AvaliacaoCurso`, como no mapa. Mais `SolicitacaoAcessoTrilha` (compartilhado com o Eric), `Notificacao` (novo) e `ResumoAvaliacaoCurso` (novo). |
| Identificadores | Artificiais e autoincrementados (`...Identificador`), como no `CursoIdentificador`. |
| Aluno | O aluno é o usuário autenticado com papel `SERVIDOR`. `UsuarioIdentificador` guarda o login, como `MTC_SERVIDOR`. A classe é criada pela Amanda só como identificador, no pacote `usuario`, e o Eric completa o agregado depois. |
| Matrícula (F2) | `MatriculaCursoServico.incluir` (herdada): o curso precisa estar publicado, o servidor é o usuário autenticado e há uma matrícula por (servidor, curso). Situações: `ATIVA`, `CONCLUIDA` e `INATIVA`. `percentualConclusao` é um `int` de 0 a 100. |
| Situação `CONCLUIDA` | Hoje o Gabriel só libera o curso com `'ATIVA'`. Para o aluno que concluiu continuar vendo o curso e avaliando (F3 RN1), a consulta dele passa a aceitar `'ATIVA'` e `'CONCLUIDA'`. Combinar com o Gabriel (risco 2). |
| Matrícula "ativa" nas regras | Para F2 RN1 e F3 RN1, "ativa" significa situação `ATIVA` ou `CONCLUIDA`. Só `INATIVA` bloqueia. O método do domínio `MatriculaCurso.permiteAcesso()` concentra isso. |
| Percentual (F2 RN2) | Aulas concluídas dividido pelo total de aulas ativas do curso, arredondado para baixo. O total vem de `IProgressoAulaRepositorio.contarAulasDoCurso`, para não mexer na interface do Gabriel. `MatriculaCurso.atualizarProgresso(concluidas, total)` aplica a regra e conclui em 100%. |
| Streak (F2 RN3) | A sequência é calculada a partir das datas de `LogEstudo` do aluno, sem coluna própria, para não ter estado duplicado. A classe `SequenciaDeEstudo` (objeto de valor) conta os dias consecutivos que terminam na data do último log. Um log por (servidor, data). |
| Data atual | Os serviços recebem um `java.time.Clock`. Os testes usam `Clock.fixed`, e o `ui-backend` declara um bean `Clock`. |
| Nota (F3) | `int` de 1 a 5, validado no construtor de `AvaliacaoCurso`. O comentário é opcional, com até 1000 caracteres. |
| Média (F3 RN3) | Fica no agregado próprio `ResumoAvaliacaoCurso` (curso, média, total), mantido pelo observador. Não mexe em `Curso` (Gabriel). A tela de catálogo lê esse resumo. É o lado de leitura do CQRS. |
| Justificativa (F1 RN2) | Objeto de valor `Justificativa`, no pacote `solicitacaoacessotrilha` (herda de `ObjetoValorStringAbstrato`). Remove os espaços das extremidades antes de contar e exige de 10 a 500 caracteres. É validada no `solicitar`, e não no construtor do agregado do Eric, para não recusar dados já gravados. |
| Solicitação (F1) | O agregado, o serviço e o `solicitar` já foram feitos pelo Eric (ERIC-F3), com as situações `PENDENTE`, `APROVADA` e `REJEITADA`. A F1 reaproveita tudo isso e só acrescenta ao `solicitar` a validação da justificativa e a publicação do evento `SolicitacaoRegistrada`, por uma alteração só aditiva e autorizada. |
| Notificação (F1 RN3) | Agregado `Notificacao` (destinatário, mensagem, instante, lida), no pacote `notificacao`, junto com o evento `SolicitacaoRegistrada` e o observador `NotificadorDeGestor`. O destinatário é o `gestor` da `TrilhaDeAprendizagem`, e a mensagem traz o nome do servidor e o da trilha. O modelo não tem "secretaria", então a regra usa o gestor da trilha. |
| Autorização | O papel `SERVIDOR` solicita, matricula, conclui aula e avalia. Ninguém altera nem exclui a avaliação de outro aluno. O gestor só lê as notificações dele. |

### 3.1 Observer

O Observer segue [padrao-projeto.md](../padrao-projeto.md), com estes ajustes que o D5 exige:

| Item | Decisão |
|---|---|
| Contrato | `IObservador<E>` (método `notificar(E evento)`) e `PublicadorDeEventos` (lista de observadores, método `publicar(Object evento)` que repassa o evento a quem trata aquele tipo). Ficam em `dominio-compartilhado`, pacote `cesar.edu.cesaredu.dominio.evento`, porque não pertencem a um agregado. |
| Eventos (sujeito) | `record` imutáveis no pacote do agregado que os produz: `SolicitacaoRegistrada` (solicitacaoacessotrilha), `AulaConcluida` (progressoaula) e `AvaliacaoEnviada` (avaliacaocurso). |
| Publicador | Cada serviço publica o evento numa **ação adicional**, depois de gravar: `solicitar`, `concluirAula` e `avaliar`. Não sobrescrevemos `incluir` nem `alterar`, que o D5 não deixa estender depois de gravar. |
| Observadores | `NotificadorDeGestor`, `RecalculadorDeProgresso`, `RegistradorDeLogDeEstudo` e `RecalculadorDeMediaDoCurso`. |
| Onde ficam os observadores | No `dominio-cesaredu`, ao lado do agregado que alteram, e não em `aplicacao`. Eles aplicam regras de negócio (RN2, RN3), e tirá-los do domínio deixaria o modelo anêmico. Usam só interfaces SPI. Isso muda o "Módulos previstos" de `padrao-projeto.md`, que será atualizado. |
| Registro | `EventosConfiguracao` (`@Configuration` no `ui-backend`) cria os observadores e o `PublicadorDeEventos`, porque o `AgregadoRegistrador` do D5 não os encontra. |
| Transação | O D5 roda cada POST em uma transação. Os observadores rodam na mesma, então uma falha desfaz a operação inteira. |

## 4. Etapas de implementação

Seguem o processo do `AGENTS.md`. A ordem é **F2, depois F3, depois F1**:
- **F2** cria `MatriculaCurso`, que F3 usa e que o Gabriel e o Mircio já leem.
- **F3** depende só de F2.
- **F1** é a única que depende do Eric (seção 7).

### Etapa 1 — Especificar funcionalidade
Skill: `especificar-funcionalidade`.
- [x] `docs/cesaredu/amanda/funcionalidades.md` já tem F1, F2 e F3.
- [x] F2: acrescentada a RN 4 (matrícula em curso publicado, uma por curso, começa ativa com 0%) e, na RN 1, que a matrícula concluída mantém o acesso.
- [ ] Trocar "secretaria da trilha" por "gestor da trilha" na F1 RN3, para bater com o context map.
- [ ] Alinhar com o Eric a duplicidade entre AMANDA-F1 RN1 e ERIC-F3 RN4 (as duas bloqueiam pedido duplicado). Proposta: a regra fica só na F1, e o Eric referencia.
- [ ] Revisar `funcionalidades-gerais.md`.

### Etapa 2 — Especificar testes (BDD)
Skill: `especificar-testes`.
- [x] `progresso-aula.feature` (12 cenários), `avaliacao-curso.feature` (14 execuções, com nota de 1 a 5 e comentário) e `solicitacao-trilha.feature` (10, mais dois esquemas).
- [ ] Renomear `solicitacao-trilha.feature` para `solicitacao-acesso-trilha.feature`, porque a skill pede o nome do agregado.
- [ ] Trocar "secretaria" por "gestor da trilha" no `Contexto` e nos cenários de RN3 da F1.
- [x] F2: cenários de matrícula (RN4) em `progresso-aula.feature`; RN1 passou a ser testada na consulta do progresso e no registro de progresso, com cenário da matrícula concluída. 17 cenários.
- [x] F2: o cenário de outro aluno ganhou o `Quando` ("Progresso de outro aluno não altera o meu percentual").
- [x] F2: mudanças copiadas para `cenarios-de-teste-de-progresso-aula.md`.
- [ ] F1: copiar as mudanças quando forem feitas.
- [x] F3: as decisões (nota de 1 a 5, comentário opcional de até 1000 caracteres, matrícula concluída também avalia) foram copiadas para `cenarios-de-teste-de-avaliacao-curso.md`.

### Etapa 3 — Projetar software
Skills: `projetar-software` e `validar-modelo`.
- [ ] Em `docs/cesaredu/context-map.cml`, completar:
  - `MatriculaCurso`: `MatriculaCursoServico` (`incluir`, `buscar`) e `MatriculaCursoRepository` (`existePorServidorECurso`, `buscarPorServidorECurso`).
  - `ProgressoAula`: atributo `Date dataConclusao nullable`, `ProgressoAulaServico` (`concluirAula`) e `ProgressoAulaRepository` (`buscarPorMatriculaEAula`, `contarConcluidas`, `contarAulasDoCurso`, `aulaPertenceAoCurso`).
  - `LogEstudo`: `LogEstudoRepository` (`existePorServidorEData`, `listarDatas(servidor)`). Sem serviço, porque só o observador escreve.
  - `AvaliacaoCurso`: `AvaliacaoCursoServico` (`avaliar`, `buscar`) e `AvaliacaoCursoRepository` (`buscarPorMatricula`, `calcularResumo(curso)`).
  - `ResumoAvaliacaoCurso` (curso, `double media`, `int total`) e o repositório dele.
  - `SolicitacaoAcessoTrilha`: `SolicitacaoAcessoTrilhaServico` (`solicitar`, `buscar`) e `SolicitacaoAcessoTrilhaRepository` (`existePendente`, `existeTrilha`, `buscarGestorDaTrilha`, `possuiVinculoAtivo`).
  - `Notificacao` (destinatario, mensagem, instante, lida) e o repositório dele.
  - Eventos como `DomainEvent`: `SolicitacaoRegistrada`, `AulaConcluida` e `AvaliacaoEnviada`.
- [x] F2: blocos `MatriculaCurso`, `ProgressoAula` (com `DomainEvent AulaConcluida` e o observador `RecalculadorDeProgresso`) e `LogEstudo` (com `SequenciaDeEstudo` e o observador `RegistradorDeLogDeEstudo`) completados e validados sem erros. O validador foi rodado pela Amanda no terminal, porque o sandbox da IA não acessa o Maven Central.
- [ ] F1: completar os blocos e validar.
- [x] F3: blocos `AvaliacaoCurso` (com `Repository`, `DomainEvent AvaliacaoEnviada` e `Service AvaliacaoCursoServico`) e `ResumoAvaliacaoCurso` (com `RecalculadorDeMediaDoCurso`) reescritos no `context-map.cml`. Validados pela Amanda com o Context Mapper 6.12.0, sem erros.

### Etapa 4 — Desenvolver o domínio
Skill: `desenvolver-dominio-d5`. Módulo `dominio-cesaredu`, um pacote por agregado em `cesar.edu.cesaredu.dominio.cesaredu`.
- [x] Observer em `dominio-cesaredu`, pacote `cesar.edu.cesaredu.dominio.cesaredu.evento`: `IObservador<E>` (`getTipoEvento`, `notificar`) e `PublicadorDeEventos`. Decisão da Amanda: ficar no `dominio-cesaredu`, e não no `dominio-compartilhado`, para não mexer em módulo comum ao grupo.
- [x] `usuario.UsuarioIdentificador` (o login, `TAMANHO = 100`), só o identificador. Avisar o Eric.
- [ ] `trilhadeaprendizagem.TrilhaDeAprendizagemIdentificador` (F1).
- [x] **F2** — compilado com `javac -Xlint:all` junto com o código-fonte do D5, sem erros nem avisos. O build Maven ainda não foi rodado, porque o D5 não está no cache local e o sandbox não acessa a internet.
  - `concluirAula` rejeita aula já concluída ("A aula %s já foi concluída"), por decisão da Amanda.
  - `RecalculadorDeProgresso` fica em `progressoaula` e `RegistradorDeLogDeEstudo` em `logestudo`.
  - O percentual é arredondado para baixo, e `MatriculaCurso` é imutável: `atualizarProgresso` devolve uma nova matrícula.
  - `matriculacurso`: `MatriculaCurso`, `SituacaoMatricula`, `MatriculaCursoServico` e `spi/IMatriculaCursoRepositorio`. Métodos de domínio: `permiteAcesso()` e `atualizarProgresso(concluidas, total)`.
  - `progressoaula`: `ProgressoAula`, `ProgressoAulaIdentificador`, `AulaConcluida`, `ProgressoAulaAutorizacoes` (ação `concluirAula`), `ProgressoAulaServico.concluirAula(matricula, aula)` e `RecalculadorDeProgresso`.
  - `logestudo`: `LogEstudo`, `LogEstudoIdentificador`, `SequenciaDeEstudo` e `RegistradorDeLogDeEstudo`.
- [x] **F3** — compilado com `javac` junto com o D5, sem erros:
  - `avaliacaocurso`: `AvaliacaoCurso` (nota de 1 a 5 e comentário opcional de até 1000 caracteres, com `nova` e `reavaliar`), `AvaliacaoCursoIdentificador`, `AvaliacaoEnviada` e `spi/IAvaliacaoCursoRepositorio`.
  - `AvaliacaoCursoServico.avaliar(curso, nota, comentario)`: exige matrícula ativa ou concluída (RN1), cria ou altera a avaliação da matrícula (RN2) e publica `AvaliacaoEnviada` depois de gravar. Usa `AgregadoAutorizacoes` do D5 (sem classe de autorizações própria): só o servidor avalia, só o dono consulta e altera, ninguém exclui.
  - `resumoavaliacaocurso`: `ResumoAvaliacaoCurso` (média e total), `ResumoAvaliacaoCursoIdentificador`, `spi/IResumoAvaliacaoCursoRepositorio` e o observador `RecalculadorDeMediaDoCurso` (RN3).
- [x] **F1** — compilado com `javac -Xlint:all`, sem erros nem avisos:
  - `notificacao`: `Notificacao`, `NotificacaoIdentificador`, `SolicitacaoRegistrada`, `NotificadorDeGestor` e `spi/INotificacaoRepositorio`.
  - `solicitacaoacessotrilha`: `Justificativa` (arquivo novo) e a alteração **só aditiva** em `SolicitacaoAcessoTrilhaServico` (do Eric, com autorização da Amanda): construtor extra com `PublicadorDeEventos` e `Clock`, em que o construtor antigo passa a delegar com um publicador vazio, e o `solicitar` valida a justificativa e publica o evento depois de gravar.
- [ ] Mensagens de erro como constantes públicas, `package-info.java` com `@NullMarked` e programação defensiva (`Objects.requireNonNull`, `Validate`).

### Etapa 5 — Desenvolver os testes
Skill: `desenvolver-testes`.
- [x] Adicionado `cucumber-picocontainer` 7.34.8 (escopo `test`) ao `dominio-cesaredu/pom.xml`, com autorização da Amanda, e criado `ContextoAluno` (`...dominio.cesaredu.matriculacurso`, em `src/test/java`), o estado compartilhado: usuário atual, relógio, repositórios em memória e última exceção. Assim as frases comuns às três `.feature` ("que sou o aluno", "que possuo matrícula ativa no curso") têm uma só step definition. Confirmar com o grupo, porque muda o `pom` (risco 5).
- [x] F2: `MatriculaCursoStepDefinitions` (frases comuns de aluno e matrícula) e `ProgressoAulaStepDefinitions` (progresso e log de estudo).
- [x] F3: `AvaliacaoCursoStepDefinitions` (55 frases de passo, cada uma casando com exatamente uma definição) e `ContextoAluno` estendido com os repositórios da avaliação e do resumo e com o `RecalculadorDeMediaDoCurso` ligado ao publicador. As 14 execuções passaram em um executor descartável que chama os mesmos passos. Depois, a Amanda rodou o `mvn test -pl dominio-cesaredu -am` e passou.
- [x] F1: `ContextoSolicitacaoTrilha` e `SolicitacaoTrilhaStepDefinitions`. O contexto é próprio, e não o `CadastroTrilhaCenario` do Eric, porque cada classe de passos dele cria o seu contexto e o dele monta o serviço sem publicador. As frases de contexto são distintas das dele. Os 13 cenários (10, com os esquemas) passaram em uma simulação e **no `mvn test -pl dominio-cesaredu -am` da Amanda: 129 testes (a soma de todos os cenários dos `.feature`), 0 falhas e 10 erros, que são os 10 cenários da F3, ainda sem passos**.
- [ ] Os observadores reais ficam ligados ao `PublicadorDeEventos` nos testes, para que os cenários de RN2 e RN3 testem o Observer de ponta a ponta.
- [ ] Não alterar `CucumberTests`.
- [ ] `mvn test -pl dominio-cesaredu -am`, com todos os cenários verdes, incluindo os do Gabriel e do Mircio. **Pendente:** o sandbox da IA não acessa o Maven Central, então a Amanda roda no terminal. Já verificado: os steps da F2 compilam com `javac` (com anotações do Cucumber simuladas) e os 17 cenários de `progresso-aula.feature` passaram em um executor descartável que chama os mesmos steps.

### Etapa 6 — Projetar o banco
Skill: `projetar-banco`. Arquivo `docs/cesaredu/projeto.dbml`.

| Tabela | Prefixo | Mudança |
|---|---|---|
| `MTC_MATRICULA_CURSO` | MTC (existe) | + `MTC_PERCENTUAL_CONCLUSAO` int. Índice único (`CUR_ID`, `MTC_SERVIDOR`). |
| `PRA_PROGRESSO_AULA` | PRA (existe) | + `PRA_DATA_CONCLUSAO` date. Índice único (`MTC_ID`, `AUL_ID`). |
| `LES_LOG_ESTUDO` | LES | `LES_ID`, `LES_SERVIDOR`, `LES_DATA`. Índice único (`LES_SERVIDOR`, `LES_DATA`). |
| `AVC_AVALIACAO_CURSO` | AVC | `AVC_ID`, `MTC_ID` (fk, **único**, garante RN2), `AVC_NOTA`, `AVC_COMENTARIO` (1000, opcional). |
| `RAC_RESUMO_AVALIACAO_CURSO` | RAC | `RAC_ID`, `CUR_ID` (fk, **único**: uma linha por curso), `RAC_MEDIA`, `RAC_TOTAL`. Mantida pelo observador. |
| `RAC_RESUMO_AVALIACAO_CURSO` | RAC | `RAC_ID`, `CUR_ID` (fk, único), `RAC_MEDIA`, `RAC_TOTAL`. |
| `SAT_SOLICITACAO_ACESSO_TRILHA` | SAT | Já existe (ERIC-F3). A F1 não alterou. |
| `NOT_NOTIFICACAO` | NOT | `NOT_ID`, `USU_ID` (fk do destinatário), `NOT_MENSAGEM` (500), `NOT_INSTANTE`, `NOT_LIDA`. Índice (`USU_ID`, `NOT_INSTANTE`). |

- [x] F3: `AVC_AVALIACAO_CURSO` e `RAC_RESUMO_AVALIACAO_CURSO` acrescentadas; os prefixos não colidem com nenhum em uso. Sintaxe do DBML não validada.
- [x] F1: `NOT_NOTIFICACAO` acrescentada; o prefixo `NOT` não colide com nenhum em uso. Sintaxe do DBML não validada (sem `dbml2sql` no ambiente da IA).

### Etapa 7 — Infraestrutura do domínio
Skill: `desenvolver-infraestrutura-dominio-d5`.
- [ ] Mover `MatriculaCursoJpa` e `ProgressoAulaJpa` de `infraestrutura...integracao` para `...matriculacurso` e `...progressoaula`, **mantendo o nome das classes**. Assim as consultas JPQL do Gabriel (`from MatriculaCursoJpa m`) continuam funcionando. Atualizar o import em `MatriculaReferenciaJpaRepositorio` (Mircio). Não pode haver duas entidades com o mesmo nome.
- [ ] Na consulta do Gabriel, trocar `m.situacao = 'ATIVA'` por `m.situacao in ('ATIVA', 'CONCLUIDA')`, depois de combinar com ele.
- [x] F2 e F1: entidades JPA, interfaces Spring Data, repositórios e testes `@DataJpaTest`. Na F1: `NotificacaoJpa`, `NotificacaoRepositorio` e `OutraTrilhaAplicacaoRepositorio` (consulta de leitura, com dois `select` simples montados em Java). As entidades do Eric só são lidas.
- [x] F3: `AvaliacaoCursoJpa` e `ResumoAvaliacaoCursoJpa` (em `integracao`, como as entidades da F2), `AvaliacaoCursoRepositorio` (com soma e contagem das notas por curso via JPQL) e `ResumoAvaliacaoCursoRepositorio`, com o teste `@DataJpaTest` `AvaliacaoCursoRepositorioTest`. Aprovados no `mvn test -pl infraestrutura -am` da Amanda.
- [ ] `mvn test -pl infraestrutura -am`, incluindo os testes já existentes do Gabriel e do Mircio.

### Etapa 8 — Backend
Skill: `desenvolver-backend-d5`.
- [x] F2: `AprendizagemConfiguracao` no `ui-backend` (pacote `...ui.backend.aprendizagem`; o nome do plano era `EventosConfiguracao`): beans `Clock`, `RecalculadorDeProgresso`, `RegistradorDeLogDeEstudo`, `PublicadorDeEventos` e `SequenciaDeEstudoAplicacaoServico`.
- [x] F2 `aplicacao`: projeções, consultas, ordenações, serviços e SPIs de "Meus cursos" (`matriculacurso`) e "Aulas do curso com progresso" (`progressoaula`), mais `logestudo.SequenciaDeEstudoAplicacaoServico`.
- [x] F2 `infraestrutura`: `MatriculaCursoAplicacaoRepositorio` e `ProgressoAulaAplicacaoRepositorio`, com as consultas JPQL nos `...JpaRepositorio` da própria Amanda e testes `@DataJpaTest`. A lista de aulas exige matrícula ativa ou concluída (RN1).
- [x] F3 `aplicacao`: `AvaliacaoCursoAplicacaoServico` (`resumo` e `minha`) e as projeções `ResumoAvaliacaoProjecao` e `MinhaAvaliacaoProjecao`. A `AprendizagemConfiguracao` passou a registrar o `RecalculadorDeMediaDoCurso`, sem o qual o evento não teria observador, e esse serviço.
- [x] F1: "outras trilhas" do aluno (`GET /backend/cesaredu/outra-trilha`, com `DISPONIVEL`, `PENDENTE` e `REJEITADA`) e "minhas notificações" (`GET /backend/cesaredu/notificacao/minhas`).
- [x] F2 controladores:
  - `/backend/cesaredu/matricula-curso`: `POST cursos/{curso}/matricular` (endpoint dedicado, sem corpo, por decisão da Amanda) e `GET pesquisa` ("Meus cursos"). Os endpoints herdados do D5 continuam existindo, mas alterar e excluir são negados a todos.
  - `/backend/cesaredu/progresso-aula`: `POST cursos/{curso}/aulas/{aula}/concluir`, `GET pesquisa?curso=...` e `GET sequencia`.
- [x] F3 controlador `/backend/cesaredu/avaliacao-curso`, com Swagger: `POST cursos/{curso}/avaliar` (corpo `{nota, comentario}`), `GET cursos/{curso}/minha` e `GET cursos/{curso}/resumo`. Não herda do controlador abstrato do D5, porque a F3 não tem pesquisa. Teste de ponta a ponta `AvaliacaoCursoControladorTest` (8 testes). Aprovado no `mvn test` do `ui-backend` da Amanda, depois de uma correção do NullAway (o comentário ausente passa como texto vazio).
- [x] F1: o `POST solicitar` já existia no controlador do Eric e agora aplica a RN2 e a RN3 pelo serviço, sem alterar o controlador. Controladores novos: `OutraTrilhaControlador` e `NotificacaoControlador`, com Swagger. A `AprendizagemConfiguracao` registra o `NotificadorDeGestor` e os serviços de leitura. `SolicitacaoTrilhaControladorTest` (10 testes de ponta a ponta) cobre o fluxo inteiro.
- [x] F2: `AutenticacaoRecurso` e `AutenticacaoControlador` (do Mircio, alterados com autorização da Amanda) ganharam `matriculaCurso` e `progressoAula`.
- F3: sem item de menu nem autorizações em `AutenticacaoRecurso`, como a F1 (sem telas). O Mircio não foi alterado.
- [x] F2: testes de controlador com MockMvc, segurança real e banco em memória (`MatriculaCursoControladorTest` e `ProgressoAulaControladorTest`, com a base `AprendizagemControladorTesteBase`), e Swagger (`@Tag`, `@Operation`, `@ApiResponse`) nos endpoints novos. **Pendente:** rodar no Maven (`mvn test -pl ui-backend -am -Dtest='*ControladorTest,*RepositorioTest' -Dsurefire.failIfNoSpecifiedTests=false`).
- Desvio: o "outro aluno" dos testes é autenticado com `user("aluno2")` do Spring Security Test, então a `SegurancaConfiguracao` **não** foi alterada.

### Etapa 9 — Frontend
Skill: `desenvolver-frontend`. Pasta `ui-frontend/src/main/react/src/app`. Telas no visual do protótipo em `docs/prototipo-telas` (submódulo), organizadas por funcionalidade em `app/aluno/` (`componentes`, `hooks`, `modelo`, `paginas`, `teste`), com TanStack Query e React Hook Form. As chamadas à API continuam em `app/aprendizagem/`.
- [x] **Visual:** `aluno/aluno.css` é o `style.css` do protótipo isolado sob `.ce`, para não colidir com o Bootstrap; as classes que o Bootstrap também define ganharam o prefixo `ce-` (`ce-row`, `ce-col`, `ce-card`, `ce-btn`, `ce-badge`, `ce-progress`, `ce-modal`, `ce-toast`).
- [x] **Tela inicial pública** (`/`) e **login** no visual do protótipo; quem já tem sessão vai para a plataforma (servidor para `/aluno/trilhas`, os demais para `/inicio`).
- [x] **Área do servidor** (`/aluno`, só `SERVIDOR`, sem a barra escura do restante da aplicação), com menu lateral Trilhas, Avisos e Solicitar acesso:
  - `trilhas`: progresso nos meus cursos, sequência de estudo, meus cursos com nota média (F3), cursos disponíveis com o modal "Iniciar curso" e a seção "Outras trilhas" (F1).
  - `cursos/:curso` e `cursos/:curso/aulas/:aula` (F2): módulos e aulas, "Marcar como concluída", progresso do curso e modal "Aula concluída".
  - `cursos/:curso/avaliar` (F3), mais as estrelas de atalho e o modal "Avaliar curso" na aula.
  - `solicitar` (F1): o formulário com a justificativa de 10 a 500 caracteres e o contador.
  - `avisos` (F1): as minhas notificações.
- [x] **Testes:** Testing Library com o `fetch` simulado, rodando as rotas reais (`npm test`, 88 testes aprovados; `tsc` e `vite build` sem erros).
- **Fora do que o backend entrega, e por isso fora das telas:** nome e secretaria da trilha do aluno, quantidade de cursos e aulas das outras trilhas, "Meus pedidos", mural de avisos do gestor, vídeo, materiais e comentários da aula, e a prova do curso.
- **Arquivos compartilhados alterados:** `rotas.tsx` (tela inicial e rotas do aluno), `App.tsx` (esconde a barra nas rotas com `handle.semBarra`), `login/Login.tsx` (só o visual e o destino padrão) e uma asserção de `App.test.tsx`.

### Etapa 10 — Fechamento
- [ ] `mvn test` completo, com todos os cenários Cucumber verdes, incluindo os de colegas.
- [x] Build do frontend (`vite build`) sem erros. **Pendente:** teste manual com o backend, no navegador, pela Amanda.
- [x] F2: rastreabilidade atualizada (seção 5) e `padrao-projeto.md` com a situação "implementado" e o local dos observadores.
- [x] F1: rastreabilidade atualizada (seção 5) e `padrao-projeto.md` com a F1 implementada.
- [x] F3: rastreabilidade atualizada (seção 5) e `padrao-projeto.md` com a F3 implementada.
- [x] F2 e F1: `docs/uso-ia/amanda-luz/` atualizado com o que foi gerado com apoio de IA.
- [ ] Commits pequenos, por etapa, em português, com `(AMANDA-Fx)` no título.

## 5. Rastreabilidade

### AMANDA-F2 (implementada)

Cada regra está ligada ao que a aplica, ao banco, à API e aos testes que a exercitam. Os cenários estão em `progresso-aula.feature` (18 cenários, todos aprovados no `mvn test`).

| Regra | Cenários | Domínio | Banco | Endpoint | Testes automatizados |
|---|---|---|---|---|---|
| RN1 — matrícula ativa para acessar e registrar progresso | 5: ativa consulta; concluída mantém o acesso; sem matrícula não consulta; inativa e sem matrícula não registram progresso | `MatriculaCurso.permiteAcesso`, `MatriculaCursoServico.buscarPorCurso`, `ProgressoAulaServico.concluirAula` | `MTC_MATRICULA_CURSO` | `GET .../matricula-curso/pesquisa`, `GET .../progresso-aula/pesquisa?curso=`, `POST .../progresso-aula/cursos/{curso}/aulas/{aula}/concluir` | `ProgressoAulaControladorTest.semMatriculaNaoConcluiAulaNemVeAsAulas`, `ProgressoAulaAplicacaoRepositorioTest.alunoSemMatriculaOuComMatriculaInativaNaoVeAsAulas` e `matriculaConcluidaMantemOAcessoAsAulas` |
| RN2 — progresso e percentual; 100% conclui a matrícula | 5: 25%; 75%; 100% conclui; progresso de outro aluno não conta; aula já concluída é recusada | `AulaConcluida`, `RecalculadorDeProgresso`, `MatriculaCurso.atualizarProgresso`, `ProgressoAulaServico.concluirAula` | `PRA_PROGRESSO_AULA` (único por matrícula e aula), `MTC_PERCENTUAL_CONCLUSAO` | `POST .../progresso-aula/cursos/{curso}/aulas/{aula}/concluir` | `ProgressoAulaControladorTest.concluirUmaAulaAtualizaOPercentualOLogEAsAulas`, `concluirTodasAsAulasConcluiAMatricula`, `naoConcluiAMesmaAulaDuasVezes`, `progressoDeUmAlunoNaoApareceParaOutro`; `ProgressoAulaRepositorioTest` |
| RN3 — log diário de estudo e sequência de dias | 4: primeiro log; mesmo dia não duplica; dia seguinte; pular um dia | `RegistradorDeLogDeEstudo`, `SequenciaDeEstudo`, `SequenciaDeEstudoAplicacaoServico` | `LES_LOG_ESTUDO` (único por servidor e data) | `GET .../progresso-aula/sequencia` | `LogEstudoRepositorioTest`; `ProgressoAulaControladorTest.alunoSemEstudoTemSequenciaZero` e `concluirUmaAulaAtualizaOPercentualOLogEAsAulas` |
| RN4 — matrícula em curso publicado, uma por curso | 4: curso publicado; curso em rascunho recusado; segunda matrícula recusada; matrícula de outro aluno não impede | `MatriculaCurso.nova`, `MatriculaCursoServico` | `MTC_MATRICULA_CURSO` (único por curso e servidor) | `POST .../matricula-curso/cursos/{curso}/matricular` | `MatriculaCursoControladorTest` (matricular, duplicada, rascunho, inexistente, perfis); `MatriculaCursoRepositorioTest.umServidorNaoTemDuasMatriculasNoMesmoCurso` |

Frontend: as chamadas à API estão em `aprendizagem-api.ts`, testadas em `aprendizagem-api.test.ts` (8 testes). As telas estão em `app/aluno` (etapa 9).

### AMANDA-F1 (implementada)

Os cenários estão em `solicitacao-trilha.feature` (10 cenários, 13 execuções, aprovados no `mvn test` do domínio).

| Regra | Cenários | Domínio | Banco | Endpoint | Testes automatizados |
|---|---|---|---|---|---|
| RN1 — sem pedido pendente nem matrícula ativa na trilha | 2 próprios (pendente em outra trilha e rejeitada antes não bloqueiam). O bloqueio da mesma trilha é testado em `solicitacao-acesso-trilha.feature` (RN4 da ERIC-F3) | `SolicitacaoAcessoTrilhaServico` (Eric): `existePendentePorServidorETrilha` e `existeAtivaPorServidorETrilha` | `SAT_SOLICITACAO_ACESSO_TRILHA`, `MTR_MATRICULA_TRILHA` (Eric) | `POST .../solicitacao-acesso-trilha/solicitar` (Eric) e `GET .../outra-trilha` | `OutraTrilhaAplicacaoRepositorioTest`; `SolicitacaoTrilhaControladorTest.servidorVeATrilhaComoDisponivelEDepoisDeSolicitarComoPendente`, `trilhaComMatriculaAtivaSaiDaListaMasComMatriculaInativaContinua`, `pedidoRejeitadoApareceComoRejeitadaENaoImpedeUmNovoPedido` |
| RN2 — justificativa de 10 a 500 caracteres | 7 execuções: 0, 9 e 501 recusados; 10 e 500 aceitos; só espaços; espaços nas pontas | `Justificativa`, usada em `SolicitacaoAcessoTrilhaServico.solicitar` | (sem coluna nova) | `POST .../solicitar` (422 com a mensagem da regra) | `SolicitacaoTrilhaControladorTest.justificativaForaDoTamanhoEhRecusadaENaoGravaNemNotifica` e `justificativaNosLimitesEhAceita`; `justificativaValida` em `solicitacao-trilha-api.test.ts` |
| RN3 — notificação ao gestor da trilha | 4: gestor da trilha notificado; outro gestor não; pedido recusado por justificativa inválida e por duplicidade não notificam | `SolicitacaoRegistrada`, `NotificadorDeGestor`, `Notificacao` | `NOT_NOTIFICACAO` | `GET .../notificacao/minhas` | `NotificacaoRepositorioTest`; `SolicitacaoTrilhaControladorTest.gestorDaTrilhaRecebeANotificacaoEOutrosUsuariosNao` e `pedidoDuplicadoEhRecusadoENaoGeraNovaNotificacao` |

Frontend: as chamadas à API estão em `solicitacao-trilha-api.ts`, testadas em `solicitacao-trilha-api.test.ts` (8 testes). As telas estão em `app/aluno` (etapa 9).

### AMANDA-F3 (implementada)

Os cenários estão em `avaliacao-curso.feature` (14 execuções). Aprovados no `mvn test` do domínio, da infraestrutura e do `ui-backend`, rodado pela Amanda.

| Regra | Cenários | Domínio | Banco | Endpoint | Testes automatizados |
|---|---|---|---|---|---|
| RN1 — matrícula ativa ou concluída, sem exigir conclusão | 4: ativa sem concluir; concluída; sem matrícula; inativa | `AvaliacaoCursoServico.avaliar`, `MatriculaCurso.permiteAcesso` | `MTC_MATRICULA_CURSO` | `POST .../avaliacao-curso/cursos/{curso}/avaliar` | `AvaliacaoCursoControladorTest.alunoMatriculadoAvaliaOCursoSemTerloConcluido`, `alunoSemMatriculaNaoAvalia` |
| RN2 — uma avaliação por aluno e curso, editável | 3: reavaliar atualiza; alunos diferentes; outro curso | `AvaliacaoCursoServico.avaliar` (`existePorMatricula`, `reavaliar`) | `AVC_AVALIACAO_CURSO` (`MTC_ID` único) | `POST .../avaliar`, `GET .../minha` | `AvaliacaoCursoRepositorioTest.alterarMantemUmaUnicaAvaliacaoDaMatricula`; `AvaliacaoCursoControladorTest.reavaliarAtualizaAAvaliacaoSemDuplicar`, `cadaAlunoVeSomenteAPropriaAvaliacao` |
| RN3 — média e total recalculados | 3: primeira; média de dois; editar sem mudar o total | `AvaliacaoEnviada`, `RecalculadorDeMediaDoCurso`, `ResumoAvaliacaoCurso` | `RAC_RESUMO_AVALIACAO_CURSO` (`CUR_ID` único) | `GET .../cursos/{curso}/resumo` | `AvaliacaoCursoRepositorioTest.somaEContaAsAvaliacoesApenasDoCurso`, `guardaEAlteraOResumoDoCurso`; `AvaliacaoCursoControladorTest.mediaEOTotalSaoRecalculadosAoLongoDasAvaliacoes` |
| Nota de 1 a 5 e comentário opcional de até 1000 caracteres | 4: nota 0 e 6 (esquema); comentário em branco; comentário de 1001 caracteres | construtor de `AvaliacaoCurso` | `AVC_NOTA`, `AVC_COMENTARIO` (1000) | `POST .../avaliar` (422) | `AvaliacaoCursoControladorTest.notaForaDoIntervaloEComentarioLongoSaoRecusados`, `comentarioEOpcional` |

Frontend: as chamadas à API estão em `avaliacao-curso-api.ts`, testadas em `avaliacao-curso-api.test.ts` (7 testes; o `npm test` passou com 38 testes no total). As telas estão em `app/aluno` (etapa 9).

## 6. Riscos e pontos a confirmar

1. **Dependência do Eric em F1 (resolvida).** A trilha, o gestor da trilha, a matrícula na trilha e o `solicitar` passaram a existir com a ERIC-F2 e a ERIC-F3, e a F1 foi construída sobre eles. Ver a seção 7.
2. **`CONCLUIDA` x consulta do Gabriel.** Se a consulta dele não aceitar `CONCLUIDA`, o aluno perde acesso ao curso ao terminar. Combinar a mudança antes da etapa 7.
3. **Mover as entidades JPA de `integracao`.** Elas afetam código do Gabriel e do Mircio. Os testes dos dois precisam continuar passando, e a mudança deve ser avisada no grupo.
4. **`Notificacao` x MIRCIO-F3.** A F3 do Mircio também lista `Notificacao`, para avisos aos alunos. A Amanda criou o agregado genérico (destinatário, mensagem, instante e lida) no pacote `notificacao`, e o Mircio pode reaproveitá-lo. Avisar o Mircio, para não haver dois.
5. **`cucumber-picocontainer`.** Muda o `pom` do domínio. A alternativa sem dependência é usar frases diferentes em cada `.feature`, o que duplica passos.
6. **Observadores no domínio.** Diverge do "Módulos previstos" de `padrao-projeto.md`. A justificativa está na seção 3.1.
7. **Certificado.** Está atribuído à Amanda no context map, mas não está em nenhuma funcionalidade dela. Ficou fora do plano. Confirmar com o grupo.
8. **Pontos abertos da especificação:**
   - concluir de novo uma aula já concluída (decidido: é recusado, com cenário em `progresso-aula.feature`);
   - excluir avaliação (fora do escopo);
   - comentário obrigatório (decidido: opcional, com até 1000 caracteres).

## 7. Dependência das funcionalidades do Eric

A F1 dependia do que o Eric entregou. Na versão original deste plano, a trilha e a matrícula na trilha ainda não existiam; hoje elas existem, e a F1 foi implementada sobre elas.

| O que a Amanda usa | Dono | Existe? | Usado em |
|---|---|---|---|
| `Curso`, `Aula`, `Modulo` | Gabriel | Sim | F2, F3 |
| `MatriculaCurso` | Amanda | Sim | F2, F3 |
| `UsuarioIdentificador`, `Usuario` | Eric | Sim | F1, F2 (log) |
| `TrilhaDeAprendizagem` (existência e gestor) | Eric | Sim | F1 RN1, RN3 |
| `MatriculaTrilha` (matrícula ativa) | Eric | Sim | F1 RN1 |
| `SolicitacaoAcessoTrilha` e o `solicitar` | Eric | Sim | F1 (o `solicitar` ganhou a validação da RN2 e a publicação do evento da RN3, só de forma aditiva) |
| Aprovar e rejeitar solicitação | Eric | Sim | Não é da F1 |

Arquivos do Eric alterados pela F1, sempre com autorização da Amanda: `SolicitacaoAcessoTrilhaServico` (construtor extra e o corpo do `solicitar`). Nenhum controlador, entidade JPA, tabela ou arquivo de teste dele foi alterado.
