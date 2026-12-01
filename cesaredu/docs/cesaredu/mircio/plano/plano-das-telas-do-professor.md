# Plano das telas do professor — curso, módulo, aula, material, prova e comentário

**Responsável:** Mircio Ferreira dos Santos Neto
**Perfil:** Professor (papel `PROFESSOR`)
**Funcionalidades cobertas:** GABRIEL-F1 a F4 (cursos, módulos, aulas e materiais), MIRCIO-F1 (prova) e MIRCIO-F2 (comentários)
**Subdomínio:** cesaredu
**Fonte visual:** submódulo `docs/prototipo-telas` (protótipo de alta fidelidade), arquivos `prof-*.html`
**Situação:** implementado (backend e as 7 telas em React) na `main`, em 7 commits. O que foi diferente do plano está na seção 10. O visual não foi conferido em um navegador pela IA: o ambiente dela não abre porta, então o backend não subiu e as telas não foram vistas lado a lado com o protótipo.

## 1. Objetivo

Construir as telas do professor **exatamente iguais ao protótipo**: a mesma estrutura de HTML, as mesmas classes de CSS, os mesmos textos, rótulos, avisos e modais. O protótipo usa dados fixos. A aplicação usa dados reais do backend. Quando o protótipo mostra um dado que o backend ainda não devolve, o backend é ampliado no lado de leitura (CQRS), sem mexer nas regras de domínio.

## 2. Decisões tomadas com o usuário

| Ponto | Decisão |
|---|---|
| Ponto de partida | Do zero, no padrão das telas do aluno (`src/app/aluno`). As branches `frontend_telas_demais` e `frontend_telas_mircio` servem só como consulta para as chamadas de API. |
| Dados que o backend não devolve | Ampliar o backend no lado de leitura (projeções, consultas e repositórios de aplicação), seguindo o padrão de cada integrante e as skills do `AGENTS.md`. |
| Login | Login único (`/login`). Depois de entrar, o professor vai para `/professor/cursos`. |
| Branch | Direto na `main`. |
| Dados de demonstração | Sim. Um inicializador cria para o usuário `professor` os cursos do protótipo, só com o banco vazio. |
| Média das notas da prova | Escala de 0 a 10, igual ao protótipo (a nota de 0 a 100 dividida por 10, ex.: 8,4). |

## 3. Telas do protótipo e rotas

| Protótipo | Rota | Componente | Modais do protótipo |
|---|---|---|---|
| `prof-cursos.html` | `/professor/cursos` | `MeusCursos` | Novo curso, Editar curso, Arquivar curso? |
| `prof-modulos.html` e `prof-modulos-licitacoes.html` | `/professor/cursos/:curso` | `ModulosDoCurso` | Novo módulo, Editar módulo, Não é possível excluir |
| `prof-aulas.html` | `/professor/cursos/:curso/modulos/:modulo` | `AulasDoModulo` | Nova aula, Editar aula, Excluir aula? |
| `prof-aula.html` | `/professor/cursos/:curso/modulos/:modulo/aulas/:aula` | `AulaDoProfessor` | Editar aula, Excluir aula?, Excluir material?, Responder, Editar e Excluir comentário |
| `prof-prova.html` e `prof-prova-vazia.html` | `/professor/cursos/:curso/prova` | `ProvaDoCurso` | Excluir prova? |
| `prof-prova-nova.html` | `/professor/cursos/:curso/prova/nova` | `NovaProva` | — |
| `prof-prova-editar.html` | `/professor/cursos/:curso/prova/edicao` | `EdicaoDaProva` | — |

`prof-modulos-licitacoes.html` é a mesma tela de módulos para um curso em rascunho e sem prova. Ela não vira rota própria: as variações ("Curso em rascunho", alunos "—", selo "Não criada" e botão "Criar prova") saem dos dados. O mesmo vale para `prof-prova-vazia.html`, que é o estado sem prova de `ProvaDoCurso`.

Os comentários não têm tela própria: ficam na aba "Comentários" de `prof-aula.html` (chips "Materiais (n)" e "Comentários (n)").

## 4. Situação atual do repositório

- **Backend existente:** `CursoControlador` (`/backend/cursos`, com `remover`), `ModuloControlador` (`/backend/modulos`), `AulaControlador` (`/backend/aulas`, com `remover`), `MaterialControlador` (`/backend/materiais`, com envio e download de arquivo), `ProvaControlador` (`/backend/cesaredu/prova`) e `ComentarioControlador` (`/backend/cesaredu/comentario`, com `discussao`).
- **Regras já garantidas pelo domínio, e só exibidas pela tela:**
  - remover curso exclui se ele não tem histórico e arquiva se tem (F01-RN04);
  - módulo com aula não pode ser excluído (F02-RN04);
  - aula com progresso é desativada, e aula sem progresso é excluída (F03-RN04);
  - prova com 1 questão ou mais, 2 alternativas ou mais por questão, exatamente 1 correta e nota de corte acima de 50% (MIRCIO-F1 RN1 a RN3);
  - comentário de 1 a 1000 caracteres, edição só pelo autor, selo "Professor" (MIRCIO-F2).
- **Frontend existente:** `aluno.css` já é o `style.css` do protótipo, isolado em `.ce`. As classes que colidem com o Bootstrap ganharam o prefixo `ce-` (`ce-row`, `ce-col`, `ce-card`, `ce-btn`, `ce-badge`, `ce-progress`, `ce-modal` e `ce-toast`). `Logo`, `Migalhas` e `Estados` (carregando, erro e vazio) já existem em `src/app/aluno/componentes`. O professor reaproveita esse CSS e esses componentes, importando-os de `aluno/`, sem movê-los e sem alterar o código da Amanda.
- **Login:** `destinoPadrao` (`aluno/exigir-servidor.ts`) manda o servidor para `/aluno/trilhas` e os demais perfis para `/inicio`.

## 5. Ampliação do backend (lado de leitura)

### 5.1 Princípios

- **CQRS (skill `projetar-repositorios`):** os dados a mais são de exibição. Eles entram nas **projeções**, **consultas** e **repositórios de aplicação** (`aplicacao` e `infraestrutura`), e nunca nos agregados nem nos repositórios de domínio. Os agregados continuam com o mesmo comportamento (sem modelo anêmico e sem campos calculados no domínio).
- **Skill `desenvolver-backend-d5`:** cada projeção ganha os campos novos nos dois construtores (objetos de valor e tipos das colunas, usado no `select new`). A JPQL fica na interface Spring Data do agregado. Os testes ficam em `*AplicacaoRepositorioTest`, com `@DataJpaTest`. Serviços de aplicação e repositórios de aplicação ficam sem anotações do Spring. Nada recebe `@Transactional`.
- **Skill `programar-defensivamente`:** pacotes `@NullMarked`, campos opcionais como `Optional`, `Objects.requireNonNull` e `Validate`.
- **Padrão de cada integrante:**
  - Gabriel (curso, módulo, aula e material): **Template Method**, com as consultas novas dentro de `AgregadoAplicacaoRepositorioAbstrato`; **Repository**, com o domínio isolado de JPA; e **Strategy** no material, preservado sem novos condicionais por tipo.
  - Mircio (prova e comentário): **Iterator**. O desempenho da prova e os nomes da discussão são lidos sem quebrar `IteradorDeQuestoes` e `IteradorDeComentarios`, que continuam sendo o percurso usado pelos serviços.
  - Amanda (matrícula, progresso e avaliação): **Observer**. Não muda. As contagens de alunos só leem `MatriculaCurso`.
- **Sem mudança de regra de negócio, sem `.feature` novo:** como nenhuma regra muda, os cenários Cucumber existentes continuam valendo. Os testes novos são de repositório de aplicação e de controlador.

### 5.2 O que muda em cada agregado

| Agregado (dono) | Dado do protótipo | Mudança |
|---|---|---|
| Curso (Gabriel) | "3 módulos · 11 aulas" e coluna "Alunos" em Meus cursos. KPIs "Módulos", "Aulas", "Carga horária" e "Alunos matriculados" na tela de módulos | `CursoProjecao` ganha `quantidadeModulos`, `quantidadeAulas` (só aulas `ATIVA`), `duracaoMinutos` (soma das aulas `ATIVA`) e `quantidadeAlunos` (matrículas do curso), por subconsultas na JPQL de `CursoJpaRepositorio`. `CursoConsulta` ganha o filtro `identificador`, se a tela de módulos não puder usar a busca de alteração. |
| Módulo (Gabriel) | "3 aulas · 45 min" em cada cartão | `ModuloProjecao` ganha `quantidadeAulas` e `duracaoMinutos` (só aulas `ATIVA`). A quantidade de aulas também decide se o botão Excluir abre "Não é possível excluir". |
| Aula (Gabriel) | Lista do módulo e detalhes da aula | Já atende. A tela do professor mostra só aulas `ATIVA`, porque a aula desativada é histórico (F03-RN04). Se `AulaConsulta` não tiver filtro de situação, ele é acrescentado. |
| Material (Gabriel) | Selo da extensão (PDF, PPT, DOC, LINK) e "Arquivo · 2,4 MB" / "Link externo" | `MaterialProjecao` ganha `tamanhoBytes` (`Optional`, só para `ARQUIVO`) e `nomeArquivo` (`Optional`, de onde sai a extensão). Primeiro passo: verificar em `IArquivoMaterialArmazenamento` e na sua implementação onde o arquivo fica. Se ficar em tabela, a projeção lê o tamanho por subconsulta. Se ficar em disco, `MaterialAplicacaoRepositorio` completa a projeção pelo armazenamento. A Strategy de referência não muda. |
| Prova (Mircio) | Card "Prova do curso" na tela de módulos, que procura a prova do curso | `ProvaConsulta` ganha o filtro `curso` (identificador). |
| Prova (Mircio) | Card "Desempenho": alunos que fizeram a prova, aprovação na 1ª tentativa, média das notas | Projeção nova `DesempenhoProvaProjecao` (`alunosQueFizeram`, `aprovacaoPrimeiraTentativa` em %, `mediaNotas` de 0 a 100), calculada em `TentativaProvaJpa` (`count distinct matricula`; tentativas com `numero = 1` e `nota >= notaCorteAplicada`; `avg(nota)`). Fica em `IProvaAplicacaoRepositorio.desempenho(prova)`, `ProvaAplicacaoServico.desempenho` e `GET /backend/cesaredu/prova/{identificador}/desempenho`, com autorização de visualização do professor responsável (RN6). A divisão por 10 é feita na tela. |
| Comentário (Mircio) | Nome do autor ("Carlos Eduardo Menezes") e iniciais no avatar ("CM") | `ComentarioProjecao` e `MensagemRecurso` ganham `autorNome`. Na discussão, o controlador pede os nomes ao `ComentarioAplicacaoServico.nomesDosAutores(...)`, lidos de `USU_USUARIO` pelo repositório de aplicação. A ordem da discussão continua vindo do `IteradorDeComentarios`. |
| Autenticação | Rodapé da barra lateral: "Roberto Lacerda", "Professor · Trilha Gestão Pública" e iniciais "RL" | O recurso de autenticação ganha `nome` e, para o professor, `trilha` (do vínculo professor–trilha da ERIC-F2), se o vínculo existir. Sem vínculo, mostra só "Professor". Primeiro passo: confirmar como o login `professor` se liga ao `ProfessorIdentificador` e à trilha (ver `AprendizagemControladorTesteBase.inserirAula("professor")`). |

### 5.3 Dados de demonstração

`ProfessorDemonstracaoInicializador` (`ui-backend`, `ApplicationRunner`, no molde de `GestorDemonstracaoInicializador`) roda só se o professor ainda não tiver cursos. Ele usa os serviços e os repositórios de domínio, para que as regras valham também para os dados de demonstração. Ele cria:

- **Atendimento ao Cidadão** (Publicado): 3 módulos (Fundamentos do atendimento; Comunicação clara; Atendimento a públicos específicos), aulas 1.1 a 1.3 com as durações do protótipo, os 4 materiais da aula 1.2 e a prova com as 2 questões do protótipo (nota de corte de 70%);
- **Gestão de Processos** (Publicado), **Licitações e Contratos** (Rascunho, com 3 módulos e sem prova) e **Redação Oficial (2024)** (Arquivado);
- comentários da aula 1.2 (Carlos, Fernanda, João Pedro e Ana Beatriz) e a resposta do professor, se houver usuários servidores com matrícula. Se não houver, os comentários ficam de fora e isso é registrado.

Quantidades como "212 alunos" e "148 alunos que fizeram a prova" não são inventadas: as telas mostram as contagens reais.

## 6. Frontend

### 6.1 Estrutura (no padrão de `src/app/aluno`)

```
src/app/professor/
  exigir-professor.ts          loader: só o papel PROFESSOR entra; os demais voltam para o início
  componentes/
    LayoutProfessor.tsx        aside.side (logo, seção PROFESSOR, "Meus cursos", rodapé .me, Sair) + main.main
    CabecalhoDaPagina.tsx      .page-head (h1, p, ações)
    Kpi.tsx                    .card.kpi
    CartaoDeModulo.tsx         card em linha com avatar numerado, título, "n aulas · dur", Editar, Excluir, Abrir módulo
    CartaoDeAula.tsx           idem, com avatar "1.1"
    ItemDeMaterial.tsx         .mat (.ext, título, "Arquivo · tamanho" ou "Link externo", Editar, Excluir)
    FormularioDeMaterial.tsx   card "Adicionar material" (Tipo, Título, Descrição, Arquivo ou link), também usado na edição
    DiscussaoDaAula.tsx        caixa de publicação, lista .cm, .replies e ações Responder, Editar e Excluir
    Questao.tsx                .q / .alt / .alt.ok / selo Gabarito, nos modos de leitura e de edição
    RegrasDaProva.tsx          ul.reqs, com li.no para as regras ainda não atendidas
    ModalFormulario.tsx        .ce-modal > .box > h2 + campos + .actions (Cancelar / ação)
    ModalConfirmacao.tsx       .ce-modal com texto .muted e botão danger
  hooks/                       uma consulta (queryOptions) ou mutação por operação, com chaves em hooks/chaves.ts
  modelo/                      funções puras: duração ("1h 30 min", "3 h"), tamanho ("2,4 MB", "180 KB"),
                               extensão (PDF/PPT/DOC/LINK), iniciais, tempo relativo ("há 3 horas", "ontem"),
                               validação das regras da prova
  paginas/                     MeusCursos, ModulosDoCurso, AulasDoModulo, AulaDoProfessor,
                               ProvaDoCurso, NovaProva, EdicaoDaProva (+ testes *.test.tsx)
  api/professor-api.ts         chamadas com chamarApi, uma função por operação
```

### 6.2 Regras de fidelidade ao protótipo

1. Cada página copia a árvore de HTML do `prof-*.html` correspondente, com as mesmas tags, classes e ordem. A única troca é o prefixo `ce-` das classes que colidem com o Bootstrap.
2. Textos, rótulos, placeholders, avisos (`.notice`, `.notice.blue`) e títulos de modal são copiados palavra por palavra. Os números dos avisos vêm dos dados, por exemplo "Módulo 4" e "Aula 1.4" em "Ordem automática".
3. Os modais do protótipo abrem por âncora (`#novo`, `:target`). No React, eles abrem por estado, com o mesmo HTML de `.ce-modal > .box`.
4. Estilos inline do protótipo, como os botões vermelhos `background:var(--vermelho-claro);color:var(--vermelho)` e o grid `1fr 340px`, são mantidos como estão.
5. O vídeo da aula usa o mesmo bloco `.video`, com `.play` e `.ctrl`, que o protótipo.
6. Nada de componente React Bootstrap nessas telas: só o HTML do protótipo dentro de um elemento `.ce`, como nas telas do aluno.
7. Comparação final, lado a lado no navegador, de cada `prof-*.html` com a rota correspondente.

### 6.3 Comportamento de cada tela

- **Meus cursos:** tabela `table.t` com os cursos do professor. O selo de situação usa as cores do protótipo (Publicado em verde, Rascunho em amarelo, Arquivado sem cor). O curso arquivado não tem botão Arquivar e mostra "n alunos · com histórico". Os modais Novo e Editar usam React Hook Form, e o select de situação de Editar inclui Arquivado. O modal Arquivar chama `POST /backend/cursos/{id}/remover`: o backend exclui se não houver histórico e arquiva se houver, como diz o texto do modal.
- **Módulos do curso:** migalhas, o subtítulo "Curso publicado" ou "Curso em rascunho", os 4 KPIs e a lista de módulos em ordem de posição. O botão Excluir abre "Não é possível excluir" se o módulo tiver aulas. Se não tiver, abre uma confirmação e exclui. O card da prova mostra "Cadastrada", "n questões · nota de corte de x%" e "Ver prova", ou "Não criada" e "Criar prova".
- **Aulas do módulo:** a lista de aulas `ATIVA`, o aviso "Sobre exclusão" e os modais. Excluir chama `POST /backend/aulas/{id}/remover`.
- **Aula:** o vídeo, o card de detalhes (link, duração, posição) e as abas Materiais e Comentários, com as contagens. Na aba Materiais, a lista e o formulário: arquivo vai por `POST /backend/materiais/arquivos` e depois pela inclusão; link vai direto pela inclusão. Na aba Comentários, a discussão completa, com as respostas do professor em `.cm.prof`, o selo "Professor" e o selo "editado". Editar e Excluir aparecem só nos comentários do próprio professor. O contador "0 / 1000 caracteres" é atualizado enquanto o professor digita.
- **Prova do curso:** as questões em modo leitura, com o selo "Gabarito" na alternativa correta, o card "Critério de aprovação" e o card "Desempenho" (média em 0 a 10, com vírgula). Sem prova, mostra o estado de `prof-prova-vazia.html`.
- **Nova prova e Edição da prova:** formulário dinâmico (React Hook Form com `useFieldArray`) para questões e alternativas, com "Marcar como correta", "+ Adicionar alternativa", "+ Adicionar questão" e "Remover questão". A lista "Regras da prova" marca `li.no` em tempo real. A validação final continua sendo a do backend, e o erro aparece com `publicar('erro', mensagemErro(erro))`.

### 6.4 Rotas, login e erros

- As rotas entram em `src/app/rotas.tsx`, dentro de `RotaProtegida`, em um bloco `path: 'professor'` com `handle: { semBarra: true }`, `loader: exigirProfessor` e `LayoutProfessor`, igual ao bloco `aluno`. Cada página é carregada com `lazy`.
- `destinoPadrao` passa a mandar o `PROFESSOR` para `/professor/cursos`.
- Consultas com `queryOptions` e `useSuspenseQuery`, e ações com `useMutation` e `invalidateQueries`, conforme a skill `desenvolver-frontend`.

## 7. Etapas de implementação (commits na `main`)

Cada etapa termina com os testes verdes e um commit `tipo: descrição (MIRCIO)`.

1. **Backend: curso e módulo.** Contagens e carga horária em `CursoProjecao` e `ModuloProjecao`, filtro de aulas ativas e testes `CursoAplicacaoRepositorioTest` e `ModuloAplicacaoRepositorioTest`.
2. **Backend: material.** Tamanho e nome do arquivo na projeção, com teste.
3. **Backend: prova.** Filtro `curso`, `DesempenhoProvaProjecao` e a operação `desempenho`, com testes de repositório e de controlador.
4. **Backend: comentário e autenticação.** `autorNome` na discussão e na pesquisa, `nome` e `trilha` na autenticação, com testes.
5. **Backend: dados de demonstração.** `ProfessorDemonstracaoInicializador` e um teste de que ele não duplica dados.
6. **Frontend: base.** `exigir-professor`, `destinoPadrao`, `LayoutProfessor`, componentes comuns, `modelo/` com testes e API.
7. **Frontend: Meus cursos e Módulos do curso.**
8. **Frontend: Aulas do módulo e Aula** (materiais e comentários).
9. **Frontend: Prova** (visualização, estado vazio, criação e edição).
10. **Fechamento.**
    - Rodar `mvn clean install` em `cesaredu` e `npm test` e `npm run build` em `ui-frontend/src/main/react`.
    - Subir o backend e o frontend e comparar cada tela com o protótipo no navegador.
    - Atualizar este plano, os planos de prova e de comentário, o `README.md` (comando de execução do backend) e o registro de uso de IA em `docs/uso-ia`.

## 8. Rastreabilidade

| Regra | Onde é garantida | Onde aparece na tela |
|---|---|---|
| F01-RN01 a RN04 | `CursoServico` | Meus cursos (modais Novo, Editar e Arquivar) |
| F02-RN01 a RN04 | `ModuloServico` | Módulos do curso ("Ordem automática" e "Não é possível excluir") |
| F03-RN01 a RN04 | `AulaServico` | Aulas do módulo e Aula ("Sobre exclusão" e "Excluir aula?") |
| F04-RN01 a RN04 | `MaterialServico` e Strategy | Aula, aba Materiais |
| MIRCIO-F1 RN1 a RN6 | `ProvaServico` e `IteradorDeQuestoes` | Prova, Nova prova e Edição ("Regras da prova" e "Um curso, uma prova") |
| MIRCIO-F2 RN1 a RN6 | `ComentarioServico` e `IteradorDeComentarios` | Aula, aba Comentários |

## 9. Riscos e pontos a confirmar durante a execução

- **Armazenamento do arquivo do material:** onde o arquivo fica decide como o tamanho é lido (seção 5.2).
- **Ligação login–professor–trilha:** se não houver vínculo professor–trilha para o usuário `professor`, o rodapé mostra só "Professor".
- **Comentários de demonstração:** dependem de usuários servidores com matrícula no curso de demonstração.
- **Ações do protótipo sem efeito real:** o protótipo mostra "Editar" em cada material, mas não tem modal de edição. A edição reaproveita o formulário "Adicionar material", preenchido, com o título "Editar material".
- **Trabalho direto na `main`:** como não há branch, cada etapa só é commitada com os testes verdes, para a `main` nunca ficar quebrada.

## 10. O que mudou em relação ao plano

- **Dados de demonstração:** em vez dos serviços de domínio, o `ProfessorDemonstracaoInicializador` usa os construtores dos agregados (que validam os invariantes) e os repositórios de domínio, porque os serviços conferem o usuário autenticado e, na partida da aplicação, não há ninguém autenticado. Ele só roda com a chave `cesaredu.demonstracao.professor.ativa=true`, que está em `ui-backend/src/main/resources/application.properties`. Os testes do `ui-backend` a desligam em `src/test/resources/application.properties`; por isso, quem sobe o backend por `mvn spring-boot:test-run` (classpath de teste) precisa passar `-Dspring-boot.run.arguments=--cesaredu.demonstracao.professor.ativa=true` para ver os cursos de demonstração.
- **Contas de demonstração sem nome:** `professor` e `servidor` são contas em memória, sem cadastro. Elas aparecem pelo login (`professor`) na barra lateral e nos comentários, sem trilha. Contas reais, criadas pelo gestor, mostram o nome e, no caso do professor com vínculo, a trilha.
- **Matrícula de demonstração:** para a discussão da aula ter um participante válido (MIRCIO-F2 RN1), o inicializador matricula o `servidor` em "Atendimento ao Cidadão". O curso "Redação Oficial (2024)" ganha uma matrícula de um servidor fictício e é arquivado, como o domínio faz quando há histórico (GABRIEL-F1 RN4).
- **Consultas das telas:** as telas usam `useQuery` com estados de carregando e erro na própria tela, o mesmo padrão das telas do aluno, em vez de loaders com `ensureQueryData` e `useSuspenseQuery`. As ações usam `useMutation` e invalidam as consultas com o prefixo `['professor']`.
- **Alternativas da prova:** além do que o protótipo mostra, cada alternativa acima do mínimo de duas ganhou o botão "Remover". Sem ele, o professor que clicasse em "+ Adicionar alternativa" sem querer não conseguiria voltar atrás, porque a regra exige texto em todas.
- **Editar material:** o protótipo tem o botão, mas não tem o modal. A edição reaproveita o formulário "Adicionar material" preenchido, com o título "Editar material".
- **Teste de contrato:** `TelasDoProfessorApiTest` chama, com os dados de demonstração, todos os endpoints e parâmetros que `professor-api.ts` usa e confere os campos do JSON. Ele existe porque o servidor não pôde ser subido para essa conferência.
- **Ambiente de testes do frontend:** o `*` no nome da pasta `5* periodo` quebra a resolução de módulos do Vite (`Cannot find module '.../5utils periodo/...'`), inclusive nos testes do aluno que já existiam. Os testes foram rodados em uma cópia do projeto React em `/tmp`, sem o caractere.

## 11. Verificações feitas

- Backend: `ConteudoAplicacaoRepositorioTest` (5), `ProvaAplicacaoRepositorioTest` (11), `PerfilAplicacaoRepositorioTest` (3), `ComentarioAplicacaoRepositorioTest` (10), `ProvaControladorTest` (10), `ProfessorDemonstracaoInicializadorTest` (2) e `TelasDoProfessorApiTest` (6) passando. `ui-backend` completo com 81 testes.
- Frontend: 145 testes (os do professor mais os do aluno), `tsc -b` e `npm run build` sem erros.
- O Cucumber do domínio (199 cenários) não foi tocado e passa quando o Mockito consegue se anexar à JVM; no ambiente da IA ele falhou de forma intermitente por isso, e passou ao rodar de novo.

## 12. Pendências

- Subir o backend e o frontend e comparar cada tela com o `prof-*.html` correspondente no navegador.
- Rodar `mvn clean install` no terminal, fora do ambiente restrito da IA.
- Conferir o botão "Remover" das alternativas da prova com o grupo, por ser um acréscimo ao protótipo.
