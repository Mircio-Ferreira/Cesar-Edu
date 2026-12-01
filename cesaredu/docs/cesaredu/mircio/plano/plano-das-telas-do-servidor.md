# Plano das telas do servidor — consumo do que o professor cria, prova, outras trilhas e feed do gestor

**Responsável:** Mircio Ferreira dos Santos Neto
**Perfil:** Servidor (papel `SERVIDOR`), chamado de aluno nas telas
**Funcionalidades cobertas:** MIRCIO-F1 (realização da prova, nova parte), MIRCIO-F2 (comentários na aula), MIRCIO-F3 (feed de avisos), GABRIEL-F1 a F4 (leitura de curso, módulo, aula e material), AMANDA-F1 (outras trilhas, já pronta), AMANDA-F2 RN4 (matrícula no curso, regra nova de trilha)
**Subdomínio:** cesaredu
**Fonte visual:** submódulo `docs/prototipo-telas`, arquivos `aluno-*.html`
**Situação:** implementado (domínio, banco, infraestrutura, backend e telas em React) na `main`, em 10 commits. O que foi diferente do plano está na seção 9. O visual não foi conferido em um navegador pela IA.

## 1. Objetivo

Integrar a área do servidor com o que o professor cria: o servidor vê só os cursos das trilhas em que tem matrícula ativa, assiste às aulas, lê os materiais, comenta, faz a prova do curso e vê o resultado com a revisão. Além disso, continua pedindo acesso a outras trilhas e passa a ver o feed de avisos do gestor de cada trilha dele.

## 2. Decisões tomadas com o usuário

| Ponto | Decisão |
|---|---|
| Cursos que o servidor vê | Só os cursos das trilhas em que ele tem matrícula ativa. Pode ser mais de uma, quando uma solicitação de acesso a outra trilha é aprovada. |
| Matrícula em curso de outra trilha | Bloqueada também no backend, não só escondida na tela. Regra nova na AMANDA-F2 (matrícula no curso). |
| Quando fazer a prova | A qualquer momento, com matrícula no curso. Tentativas ilimitadas. |
| Questões em branco | Não pode enviar: o botão só libera com todas respondidas, e o backend recusa tentativa incompleta. |
| Revisão da prova | O backend corrige, grava a nota e também o que o servidor marcou em cada questão. Qualquer tentativa antiga pode ser revista com o gabarito. |
| Tela de avisos | Feed do gestor da trilha no topo (como no protótipo) e, abaixo, as notificações dos pedidos de acesso (AMANDA-F1). A tela Trilhas ganha o "Mural de avisos" com o último aviso. |
| Dados de demonstração | Apagar os 4 cursos do usuário `professor`. O banco começa só com as 6 trilhas e as 18 contas delas (`CONTAS-DE-SERVIDORES.md`). |
| Contas fixas | Remover `gestor`, `professor`, `servidor` e `u` da aplicação de produção. |
| Processo | As 9 etapas do `AGENTS.md`, um commit por etapa na `main`, sem `push`. |
| Logout | Ao sair, qualquer perfil vai para a página inicial do projeto (`/`). |

## 3. Telas do protótipo e rotas

| Protótipo | Rota | Situação |
|---|---|---|
| `aluno-trilha.html` | `/aluno/trilhas` | Existe. Passa a agrupar os cursos por trilha e ganha o "Mural de avisos". |
| `aluno-curso.html` | `/aluno/cursos/:curso` | Existe. Ganha o atalho para a prova. |
| `aluno-aula.html` | `/aluno/cursos/:curso/aulas/:aula` | Existe (com o vídeo). Ganha os materiais e os comentários. |
| `aluno-comentarios.html` | `/aluno/cursos/:curso/aulas/:aula/comentarios` | Nova. |
| `aluno-prova.html` | `/aluno/cursos/:curso/prova` | Nova: sobre a prova e histórico de tentativas. |
| `aluno-prova-fazer.html` | `/aluno/cursos/:curso/prova/tentativa` | Nova: responder e enviar. |
| `aluno-prova-resultado.html` | `/aluno/cursos/:curso/prova/tentativas/:tentativa` | Nova: resultado e revisão. |
| `aluno-avisos.html` | `/aluno/avisos` | Existe. Ganha o feed do gestor acima das notificações. |
| `aluno-outras-trilhas.html`, `aluno-solicitar.html` | já existentes | Sem mudança. |

## 4. Situação atual do repositório

- **Já integrado:** trilhas e cursos (meus e disponíveis), curso, aula com vídeo e "Marcar como concluída", avaliação do curso, solicitação de acesso a outras trilhas e as notificações.
- **Backend pronto, sem tela do servidor:** materiais (`/material`), comentários (`/comentario`, RN1 exige matrícula ativa) e feed (`/aviso/feed`, RN3 exige matrícula ativa na trilha).
- **Falta no backend:**
  - realizar a prova: o `TentativaProva` existe e é persistido, mas não tem serviço, correção nem endpoint, e não guarda as respostas;
  - a prova só pode ser lida pelo professor (RN6); o servidor precisa de uma leitura sem gabarito;
  - "cursos disponíveis" mostra todo curso publicado, e a matrícula aceita qualquer curso publicado;
  - não há consulta das trilhas do servidor (o feed exige o identificador da trilha);
  - o feed não traz o nome do gestor.

## 5. Backend

### 5.1 Realização da prova (MIRCIO-F1, regras novas)

Regras novas na especificação da F1:

- **RN 7 — Realização pelo servidor matriculado:** só o servidor com matrícula no curso (ativa ou concluída) realiza a prova, a qualquer momento e quantas vezes quiser. Cada tentativa recebe o número seguinte ao da última.
- **RN 8 — Tentativa completa e correção pelo sistema:** a tentativa só é aceita com exatamente uma alternativa marcada em cada questão. O sistema corrige pelo gabarito vigente: nota = acertos ÷ questões × 100, arredondada para baixo; aprovada se a nota for maior ou igual à nota de corte vigente (RN4).
- **RN 9 — Gabarito protegido e revisão própria:** a prova lida pelo servidor não traz o gabarito. Depois de enviada, a tentativa guarda o que o servidor marcou e a resposta correta, e só o próprio servidor revê as suas tentativas.

Modelo:

- `TentativaProva` ganha `enviadaEm` e a lista de `RespostaDaTentativa` (enunciado, alternativa marcada e alternativa correta, copiados da prova no envio). A cópia mantém a revisão fiel mesmo se o professor editar a prova depois, no mesmo espírito da RN4.
- A correção fica no domínio: `Prova.corrigir(respostas)` valida a RN8 e devolve as respostas corrigidas; `TentativaProva.registrar` usa o resultado.
- `TentativaProvaServico` (novo) aplica a RN7 e a RN9, com o padrão Iterator já usado na prova para percorrer as questões.
- O cenário da RN6 ("servidor não busca prova") continua valendo: a leitura do servidor é outra operação, sem gabarito.

Banco: `TEN_TENTATIVA_PROVA` ganha `TEN_ENVIADA_EM`; tabela nova `RTP_RESPOSTA_TENTATIVA` (`TEN_ID`, `RTP_INDICE`, `RTP_ENUNCIADO`, `RTP_MARCADA`, `RTP_CORRETA`).

API (`/backend/cesaredu/tentativa-prova`):

- `GET prova?curso=` — prova para responder (questões e alternativas, sem gabarito) e o número da próxima tentativa;
- `POST realizar` — envia as respostas e devolve o resultado com a revisão;
- `GET pesquisa?curso=` — as tentativas do servidor no curso;
- `GET {id}` — resultado e revisão de uma tentativa do próprio servidor.

### 5.2 Cursos por trilha (AMANDA-F2, regra nova)

- **Regra nova na AMANDA-F2:** o servidor só se matricula em curso cujo professor responsável tem vínculo com uma trilha em que o servidor tem matrícula ativa.
- `MatriculaCursoServico.validarInclusao` passa a conferir isso com `IProfessorRepositorio` (nova operação `buscarPorUsuario`) e `IMatriculaTrilhaRepositorio.existeAtivaPorServidorETrilha`.
- Cenários novos em `progresso-aula.feature` e ajuste nos passos da Amanda para os cenários atuais continuarem passando.
- "Cursos disponíveis" filtra pela mesma regra. As projeções de curso disponível e de matrícula ganham a trilha (identificador e nome), para a tela agrupar os cursos por trilha.

### 5.3 Leituras novas para as telas

- **Minhas trilhas:** trilhas com matrícula ativa do servidor autenticado (identificador, nome e nome do gestor).
- **Feed:** nome do gestor em cada aviso.
- **Curso, módulo, aula e material:** os endpoints de leitura já atendem o servidor; ajustes só se os testes de contrato mostrarem falta.

### 5.4 Contas e dados de demonstração

- Apagar `ProfessorDemonstracaoInicializador`, `ProfessorDemonstracaoInicializadorTest` e `TelasDoProfessorApiTest`.
- As contas fixas `a`, `professor`, `servidor` e `u` passam a depender de uma chave (`cesaredu.contas-fixas.ativa`): desligada na aplicação e ligada só nos testes do `ui-backend`. Assim a aplicação só tem as contas das trilhas, e os testes de outros integrantes que entram com essas contas continuam funcionando.
- O `ServidoresDemonstracaoInicializador` continua criando as 6 trilhas e as 18 contas. Ele ganha 2 avisos por gestor, para o feed não abrir vazio.

## 6. Frontend

- Seguir o padrão de `src/app/aluno` e o visual do protótipo (classes do `aluno.css`).
- API nova em `src/app/aprendizagem` (prova, materiais, comentários, feed e minhas trilhas), com hooks em `aluno/hooks`.
- Reaproveitar o componente de discussão do professor onde o visual for o mesmo, sem misturar o papel.
- Cada tela com estado de carregando, erro e vazio, como as atuais.

### 6.1 Logout para a página inicial

- Ao sair, qualquer perfil vai para a página inicial do projeto (`/`, `PaginaInicial`), e não para `/login`.
- Hoje há três botões "Sair": `LayoutAluno` e `LayoutProfessor` já chamam `navegar('/')`, e a barra genérica do `App.tsx` (usada pelo gestor) chama `navegar('/login')`.
- Ajuste: unificar o destino em `/` nos três. Conferir também se, ao limpar a sessão, a `RotaProtegida` redireciona para `/login` antes do `navegar('/')`; se sim, navegar primeiro e limpar a sessão depois.
- Teste: em cada layout, clicar em "Sair" leva à página inicial.

## 7. Etapas de implementação (commits na `main`)

Cada etapa termina com os testes da camada verdes e um commit `tipo: descrição (MIRCIO)`. Não dar `push` entre as etapas 4 e 7, porque o `ui-backend` só volta a montar quando o repositório da etapa 7 existe.

1. **Especificação:** RN7 a RN9 da prova em `mircio/funcionalidades.md`, a regra nova em `amanda/funcionalidades.md` e este plano.
2. **Cenários BDD:** realização da prova em `prova.feature` (ou `tentativa-prova.feature`) e a regra de trilha em `progresso-aula.feature`, com a rastreabilidade em `cenarios-teste`.
3. **Context map:** `TentativaProva`, `RespostaDaTentativa`, `TentativaProvaServico` e a mudança na matrícula, validados com o Context Mapper.
4. **Domínio:** correção na `Prova`, `TentativaProva` com respostas, `TentativaProvaServico`, regra de trilha na matrícula.
5. **Testes:** passos do Cucumber e teste de sanidade.
6. **Banco:** `projeto.dbml` com as mudanças, conferido com `dbml2sql`.
7. **Infraestrutura:** JPA, repositórios e testes de repositório (inclusive `buscarPorUsuario` e o filtro de cursos por trilha).
8. **Backend:** controlador da tentativa com Swagger, minhas trilhas, nome do gestor no feed, contas fixas atrás da chave, fim dos dados do `professor` e avisos de demonstração; testes de API.
9. **Frontend:** trilhas agrupadas e mural, aula com materiais e comentários, comentários, prova (sobre, fazer, resultado), avisos com feed e logout para a página inicial; testes, `tsc` e `npm run build`.
10. **Fechamento:** `README.md`, `CONTAS-DE-SERVIDORES.md`, registro de uso de IA e a seção "O que mudou em relação ao plano".

## 8. Riscos e pontos a confirmar

- A regra de trilha na matrícula muda código e cenários da Amanda. Combinar com ela.
- Sem contas fixas de demonstração, nenhuma tela fica acessível por credenciais artificiais na aplicação de produção.
- O ambiente da IA não abre porta: o visual será conferido pelo usuário no navegador.
- O feed só funciona para quem tem matrícula ativa na trilha (RN3 da F3), então um servidor sem trilha vê a tela vazia com uma mensagem.

## 9. O que mudou em relação ao plano

- **Correção na entidade, não na prova:** a correção fica em `TentativaProva.realizar(prova, matrícula, número, alternativas, instante)`, e não em `Prova.corrigir`, para o pacote da prova não depender do da tentativa. O serviço ganhou também `proximoNumero` e `listarPorCurso`.
- **Cursos por trilha na tela:** a tela Trilhas continua com as listas "Meus cursos" e "Cursos disponíveis", agora já filtradas pelo backend. Não agrupei os cursos por trilha (isso exigia mudar as projeções da Amanda); a trilha aparece no "Mural de avisos".
- **Contas fixas:** `a`, `professor`, `servidor` e `u` ficam atrás de `cesaredu.contas-fixas.ativa`, ligada só nos testes. Para os testes da Amanda continuarem valendo com a regra de trilha, a base `AprendizagemControladorTesteBase` passou a criar o professor, o servidor e a trilha de teste no banco.
- **Saída para a página inicial:** a barra do gestor ia para `/login`. Ao testar, vi que a rota protegida também redirecionava para o login assim que a sessão sumia, então `sair()` passou a marcar que a saída foi pedida e a `RotaProtegida` não redireciona nesse caso.
- **Reuso:** a discussão da aula é o mesmo componente do professor (`DiscussaoDaAula`), com o texto de apoio mudado pelo parâmetro `perfil`.
- **Feed:** o nome do gestor vem do `AvisoControlador`, que consulta o usuário; o aviso do gestor de demonstração sem cadastro mostra o login.
- **Banco de demonstração:** além das 18 contas, cada gestor publica dois avisos de boas-vindas.

## 10. Verificações feitas

- Domínio: 230 cenários do Cucumber passam, com 31 cenários novos da prova e 5 da regra de trilha. Teste de sanidade: arredondar a nota para cima e tirar a checagem de trilha de propósito fez 4 cenários falharem.
- Infraestrutura: 149 testes; ui-backend: 80 testes, com os de prova, minhas trilhas e a matrícula bloqueada por trilha.
- Frontend: 161 testes, `tsc` e `npm run build` passam.
- Backend de verdade: subi o `ui-backend` e conferi, com `curl`, o login das contas das trilhas, o filtro de cursos por trilha, o bloqueio da matrícula em curso de outra trilha, a prova sem gabarito, as tentativas e o feed.
- Limites: o Context Mapper e o `dbml2sql` não estão instalados neste ambiente, então o `context-map.cml` e o `projeto.dbml` não foram validados pelas ferramentas. O Mockito não consegue se anexar à JVM neste ambiente pelo meio padrão; os testes passam usando o próprio `mockito-core` como agente (`-DargLine="-javaagent:<mockito-core.jar>"`).

## 11. Pendências

- Conferir cada tela no navegador contra o protótipo.
- Combinar com a Amanda a regra nova de matrícula por trilha (RN5) e a mudança na base dos testes dela.
- Validar o `context-map.cml` com `cm validate` e o `projeto.dbml` com `dbml2sql`.
