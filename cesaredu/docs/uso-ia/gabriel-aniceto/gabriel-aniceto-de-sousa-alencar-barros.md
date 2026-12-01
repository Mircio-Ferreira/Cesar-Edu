# Uso de IA — Gabriel Aniceto de Sousa Alencar Barros

## Interação 1 — Diagnóstico e planejamento

- Objetivo: analisar o projeto, os requisitos, os protótipos e a referência do professor.
- Solicitação: executar as Fases 0 e 1 de `implementação.md` e recomendar o Context Mapper.
- Decisões: um bounded context `cesaredu`; quatro agregados de Gabriel; Strategy para Material; preservar histórico acima da cópia literal dos protótipos.
- Artefato: `docs/uso-ia/plano_implementacao_gabriel.md`.
- Validações: CML original válido; 11 testes React e build aprovados; build Java inicialmente bloqueado por JDK 23.
- Aprovação humana: o usuário forneceu as funcionalidades do grupo e autorizou continuar.

## Interação 2 — Context Mapper do grupo e implementação

- Objetivo: incorporar `Funcionalidades-Grupo02.md` ao mapa e implementar F001–F004.
- Decisões: manter o contexto único coerente com os módulos; modelar os agregados dos demais membros sem implementar seus casos de uso; usar matrícula/progresso como contratos de permissão e histórico.
- Artefatos: CML completo do grupo, DBML, quatro agregados em Java, aplicação, JPA, REST, React, Gherkin, matriz e documentação de padrões.
- Correções: ajuste de nulabilidade do Java 25; filtragem por responsável/matrícula; integridade referencial; preservação por arquivamento/desativação; upload persistente de arquivos.
- Validações finais: os três arquivos CML foram aprovados pelo Context Mapper CLI 6.12.0; a suíte Maven com Cucumber e contexto Spring/JPA foi aprovada; os 17 cenários de Gabriel passaram, incluindo o gestor; o build React foi aprovado; 161 testes Vitest em 18 arquivos passaram.

## Interação 3 — Organização da entrega e autoria do modelo

- Solicitação: ignorar os quatro Markdown locais, mover o plano para `docs/uso-ia` e comentar no CML a responsabilidade de cada integrante.
- Decisão: manter os documentos locais fora do versionamento, preservar o plano no conjunto de evidências de IA e registrar responsabilidades por agregado.
- Artefatos: `.gitignore`, `docs/uso-ia/plano_implementacao_gabriel.md` e comentários em `docs/cesaredu/projeto.cml`.
- Aprovação humana: solicitação direta do usuário durante a implementação.



# Plano de implementação das funcionalidades de Gabriel

Data do diagnóstico: 28/11/2026.

Este documento materializa somente as Fases 0 e 1 de `implementação.md`. Nenhum código funcional ou modelo CML foi alterado nesta etapa. A Fase 2 depende de aprovação explícita deste plano e das decisões abertas na seção 19.

## 1. Fontes analisadas

- Requisitos acadêmicos: `../trabalho_em_grupo.md`.
- Requisitos das 16 regras de negócio: `../funcionalidades_gabriel.md`.
- Processo obrigatório: `../implementação.md`.
- Convenções do projeto: `AGENTS.md` e todas as skills referenciadas pelo fluxo de trabalho em `.agents/skills/`.
- Projeto local CESAR Edu, commit `f4579ab52299278016af30430c6ebeff21dc671e`, branch `main`, alinhado a `origin/main` no início do diagnóstico.
- Protótipos: [https://github.com/Mircio-Ferreira/Cesar-Edu-Protopipo-telas-](https://github.com/Mircio-Ferreira/Cesar-Edu-Protopipo-telas-), commit analisado `03db28ae7dc8f9e82563076cb25b6b48eba8d28d`.
- Referência do professor: [https://github.com/profsauloaraujo/sgb-2025-01](https://github.com/profsauloaraujo/sgb-2025-01), commit analisado `d8e1c63fd4eae6a1a125729a386b9205d120b736`.

## 2. Estado atual do projeto

### 2.1. Git e proteção do trabalho compartilhado

- A branch local é `main` e seu `HEAD` coincide com `origin/main`.
- Não havia alteração rastreada, staged ou commit local divergente.
- Os três documentos fornecidos na pasta pai (`implementação.md`, `trabalho_em_grupo.md` e `funcionalidades_gabriel.md`) aparecem como arquivos não rastreados em relação ao repositório `cesaredu`; devem ser preservados.
- O presente plano é a única alteração rastreável criada nesta etapa.
- Não foi feito commit, push, merge, reset ou operação destrutiva.

### 2.2. Implementação existente

- `dominio-compartilhado` contém `Autorizacao` com os papéis `GESTOR`, `PROFESSOR`, `SERVIDOR` e `USUARIO`.
- `dominio-cesaredu` ainda não possui classes de produção nem arquivos `.feature`; possui somente a suíte `CucumberTests`, configurada com `failIfNoTests = false`.
- `aplicacao` está vazio.
- `infraestrutura` não possui adaptadores ou entidades JPA; contém apenas `InfraestruturaTesteAplicacao` para futuros testes.
- `ui-backend` possui o bootstrap Spring Boot e autenticação em memória com os usuários de desenvolvimento `gestor/gestor` e `u/u`.
- `ui-frontend` possui autenticação, CSRF, reautenticação, notificações, tratamento de erro, rota protegida, login e página inicial. Não há telas de curso, módulo, aula ou material.
- Não foram encontrados migrations, scripts SQL, entidades JPA, propriedades de datasource ou esquema relacional da aplicação. O D5 traz H2 e JPA transitivamente, mas ainda não existe modelo persistente do CESAR Edu.
- Não foi encontrada implementação consciente de Iterator, Decorator, Observer, Proxy, Strategy ou Template Method no código do projeto. Os pontos de extensão do framework D5 não devem ser contabilizados automaticamente como padrão implementado pelo grupo.

### 2.3. Modelos atuais

- `docs/compartilhado/projeto.cml` declara o domínio, o subdomínio principal `cesaredu` como `CORE_DOMAIN`, o bounded context `compartilhado` e a enumeração `Autorizacao`.
- `docs/cesaredu/projeto.cml` declara um único bounded context `cesaredu`, downstream do contexto `compartilhado`, mas o módulo ainda está vazio.
- `docs/projeto.cml` apenas importa os dois modelos.
- `docs/projeto.dbml` é somente um comentário; `docs/cesaredu/projeto.dbml` ainda não existe.
- Os três arquivos CML existentes foram validados com Context Mapper CLI 6.12.0 e apresentaram a mensagem `has been validated without errors`.

### 2.4. Baseline de build e testes

- Frontend: `npm.cmd test` passou com 3 arquivos e 11 testes; `npm.cmd run build` passou.
- A instalação das dependências alertou que Node 22.16.0 é inferior ao mínimo declarado por pacotes resolvidos, incluindo React Router 8.5.3 e jsdom 30.1.3. O projeto deve usar Node 22.22.2 ou superior compatível antes da validação final.
- Backend: o Maven 3.9.16 embutido no IntelliJ foi localizado, mas `mvn test` falhou antes dos testes porque o ambiente usa JDK 23.0.2 e o parent D5 compila com `release 25`.
- Consequência: não há evidência de regressão Java nesta etapa; o baseline está bloqueado pelo ambiente, não por erro encontrado no código atual.

## 3. Arquitetura identificada

O projeto usa uma Clean Architecture modular apoiada pelo framework D5:

1. `dominio-compartilhado`: conceitos compartilhados que não pertencem a um subdomínio específico.
2. `dominio-cesaredu`: agregados, entidades, objetos de valor, serviços de domínio e portas de repositório.
3. `aplicacao`: consultas CQRS, projeções, serviços de aplicação e portas de leitura/orquestração.
4. `infraestrutura`: adaptadores JPA, consultas JPQL e implementações das portas.
5. `ui-backend`: controladores REST/BFF, autenticação, serialização e tratamento HTTP.
6. `ui-frontend`: aplicação React/TypeScript, loaders, TanStack Query, mutations e React Hook Form.

As dependências observadas são direcionadas para dentro:

`ui-backend -> aplicacao -> dominio-cesaredu -> dominio-compartilhado`

`ui-backend (runtime) -> infraestrutura -> aplicacao`

O frontend se comunica apenas por `/backend`. Operações POST são transacionais pelo mecanismo do D5; chamadas React devem usar `chamarApi` para preservar sessão, CSRF e reautenticação.

## 4. Comparação com o projeto de referência do professor

O SGB confirma as práticas acadêmicas que devem ser mantidas:

- módulos Maven separados por domínios, aplicação, infraestrutura e apresentação;
- entidades e objetos de valor com comportamento e validação, em vez de modelo anêmico;
- repositórios como portas do domínio;
- consultas/projeções na aplicação, separadas do modelo de escrita;
- adaptadores JPA na infraestrutura;
- controladores REST na borda;
- BDD/Cucumber no módulo de domínio;
- CML com bounded contexts, agregados, objetos de valor, serviços e eventos;
- persistência relacional e evolução explícita do esquema;
- Observer implementado por eventos de domínio e barramento no SGB.

Diferenças que impedem cópia direta:

- O SGB possui três subdomínios (`Acervo`, `Administracao` e `Analise`) ligados por `Shared-Kernel`; o CESAR Edu foi gerado com um único subdomínio core e um contexto compartilhado técnico.
- O SGB usa Spring Boot 3.5.7 e arquitetura manual; o CESAR Edu usa Spring Boot 4.1.1, Java 25 e abstrações D5.
- O SGB oferece Angular/Vaadin; o CESAR Edu usa React 19.
- O CESAR Edu já possui CQRS, autenticação de sessão/CSRF e convenções próprias de URL do D5, que prevalecem sobre os nomes usados no SGB.

Portanto, serão reaplicados os princípios, não os nomes, versões ou domínio de biblioteca.

## 5. Requisitos acadêmicos aplicáveis

- Java, aplicação web e banco relacional com ORM.
- Linguagem onipresente e documentação do domínio.
- Context Mapper/CML no nível estratégico.
- entidades, objetos de valor, agregados, serviços e repositórios no nível tático.
- correspondência operacional entre CML, código, persistência, API, telas e testes.
- BDD em português e automação com Cucumber.
- Clean Architecture.
- pelo menos quatro padrões dentre os exigidos no projeto como um todo, sem uso artificial.
- frontend web funcional.
- registro das interações com IA.

## 6. Escopo individual

- F001 — Gerenciamento de cursos: CRUD, propriedade, publicação, consulta do professor e do servidor, e remoção física ou arquivamento conforme histórico.
- F002 — Gerenciamento de módulos: CRUD subordinado a curso, ordenação, propriedade e bloqueio de exclusão com aulas.
- F003 — Gerenciamento de aulas: CRUD subordinado a módulo/curso, duração, conteúdo, posição e remoção física ou desativação conforme progresso.
- F004 — Gerenciamento de materiais: CRUD subordinado a aula, arquivo/link, validação por tipo, acesso/download e remoção do conteúdo armazenado.

Provas, comentários, avaliações, trilhas, avisos, matrículas, progresso e certificados aparecem nas telas, mas não serão implementados integralmente neste escopo. Somente serão definidos os contratos mínimos necessários para consultar permissão e histórico.

## 7. Análise dos protótipos

### 7.1. Identidade visual a preservar

- paleta: creme `#F3F0E7`, navy `#13222F`, laranja `#EE7440`, branco, verde, amarelo e vermelho semânticos;
- tipografia Inter/system UI;
- menu lateral com persona, usuário e saída;
- cards brancos, bordas suaves, tabelas, badges de situação, breadcrumbs e modais;
- ações primárias navy/laranja e ações destrutivas vermelhas;
- layout responsivo já previsto em `style.css`.

### 7.2. Fluxo do professor

1. `prof-cursos.html`: tabela de cursos, situação, quantidade de alunos, criar, abrir, editar e arquivar.
2. `prof-modulos.html` e `prof-modulos-licitacoes.html`: resumo do curso, indicadores e módulos ordenados; criar, editar, excluir e abrir módulo.
3. `prof-aulas.html`: aulas numeradas pela posição; criar, editar, excluir e abrir aula.
4. `prof-aula.html`: vídeo/detalhes, edição/exclusão da aula e gestão dos materiais.

### 7.3. Fluxo do servidor

1. `aluno-trilha.html`: cursos publicados com professor, situação e progresso.
2. `aluno-curso.html` e `aluno-curso-etica.html`: estrutura ordenada de módulos e aulas e ações de acesso.
3. `aluno-aula.html`: conteúdo da aula e download/acesso aos materiais.

Os protótipos contêm dados estáticos e links de demonstração. A implementação React usará somente dados do backend. Elementos de outras responsabilidades serão omitidos, preservados como ponto de extensão ou exibidos apenas quando houver contrato real.

## 8. Context Mapper recomendado

### 8.1. Decisão estratégica

Manter um único bounded context `cesaredu` para estas quatro funcionalidades.

Justificativas:

- `AGENTS.md` e `projetar-contextos-delimitados` estabelecem um contexto por subdomínio; hoje há somente o subdomínio core `cesaredu`.
- Curso, Módulo, Aula e Material compartilham linguagem, regras de propriedade e navegação.
- As telas apresentam um fluxo hierárquico único, sem fronteira linguística ou organizacional que justifique novos bounded contexts.
- Professor e Servidor são personas e papéis de autorização; não são bounded contexts.
- Dividir cada CRUD em um contexto criaria dependências e consistência distribuída sem benefício.

O relacionamento `cesaredu Downstream-Upstream compartilhado` permanece. Não será criado novo módulo Maven nem novo subdomínio.

### 8.2. Agregados

Cada agregado terá uma única entidade raiz, conforme as skills locais:

| Agregado | Identidade                           | Estado principal                                                   | Referência externa                 |
| -------- | ------------------------------------ | ------------------------------------------------------------------ | ----------------------------------- |
| Curso    | `CursoIdentificador` artificial    | título, descrição, situação e professor responsável          | identidade autenticada do professor |
| Modulo   | `ModuloIdentificador` artificial   | título, descrição e posição                                   | `CursoIdentificador`              |
| Aula     | `AulaIdentificador` artificial     | título, descrição, duração, conteúdo, posição e situação | `ModuloIdentificador`             |
| Material | `MaterialIdentificador` artificial | título, descrição, tipo, referência e metadados                | `AulaIdentificador`               |

As associações serão unidirecionais do filho para o pai e feitas por identificador:

`Modulo -> CursoIdentificador`

`Aula -> ModuloIdentificador`

`Material -> AulaIdentificador`

Curso não manterá coleções internas de módulos; Módulo não manterá coleções de aulas. Listagens ordenadas pertencem ao lado de leitura CQRS. Isso mantém agregados pequenos e evita atualização concorrente de uma árvore inteira.

### 8.3. Objetos de valor e enumerações previstos

- `CursoIdentificador`, `ModuloIdentificador`, `AulaIdentificador` e `MaterialIdentificador`.
- `ProfessorIdentificador`, derivado da identidade autenticada, nunca aceito como autoridade apenas porque veio do frontend.
- `SituacaoCurso`: `RASCUNHO`, `PUBLICADO`, `ARQUIVADO`.
- `SituacaoAula`: `ATIVA`, `DESATIVADA`.
- `DuracaoAula`, positiva e expressa em minutos.
- `ConteudoAula`, com validação da referência de vídeo/conteúdo.
- `TipoMaterial`: inicialmente `ARQUIVO`, `LINK_EXTERNO` e `VIDEO_COMPLEMENTAR`, sujeito à decisão da seção 19.
- `ReferenciaMaterial`, validada pela estratégia correspondente ao tipo.

Campos meramente obrigatórios e com limite de tamanho continuarão como `String`, em vez de receber objetos de valor artificiais.

### 8.4. Esboço do CML futuro

O conteúdo abaixo é orientação da Fase 2, não uma alteração já aplicada:

```cml
BoundedContext cesaredu implements cesaredu {
    Module cesaredu {
        Aggregate Curso { /* Entity, VOs, Service e Repository */ }
        Aggregate Modulo { /* referencia CursoIdentificador */ }
        Aggregate Aula { /* referencia ModuloIdentificador */ }
        Aggregate Material { /* referencia AulaIdentificador */ }
    }
}
```

O CML detalhado deverá declarar métodos de serviço para as ações, repositórios dentro das entidades (exigência do Context Mapper) e as consultas de existência necessárias às invariantes. O código colocará cada interface de repositório em arquivo próprio, conforme o D5.

## 9. Dependências e ordem de implementação

Ordem recomendada:

1. Curso: raiz da hierarquia e fonte de propriedade/autorização.
2. Módulo: depende da existência e propriedade de Curso.
3. Aula: depende de Módulo e, transitivamente, Curso.
4. Material: depende de Aula, Módulo e Curso e exige conteúdo binário/link.

Dependências externas ao escopo:

- identidade/papel de Professor e Servidor;
- permissão/matrícula do servidor no curso;
- existência de matrícula, progresso e certificado do curso;
- existência de progresso por aula.

Essas dependências ainda não possuem classes, tabelas ou contratos no repositório. A solução recomendada é definir portas mínimas, em linguagem de negócio, e integrá-las aos responsáveis pelos respectivos agregados, sem implementar os domínios alheios.

## 10. Casos de uso

### 10.1. Curso

- criar curso para o professor autenticado;
- pesquisar cursos do professor autenticado;
- visualizar curso próprio;
- pesquisar cursos publicados acessíveis ao servidor autenticado;
- visualizar estrutura de curso acessível;
- alterar dados/situação por responsável ou gestor;
- remover curso, excluindo sem histórico ou arquivando com histórico.

### 10.2. Módulo

- criar módulo na próxima posição do curso;
- pesquisar/visualizar módulos ordenados;
- alterar dados e posição, reordenando de forma consistente;
- excluir somente quando não houver aulas.

### 10.3. Aula

- criar aula na próxima posição do módulo;
- pesquisar/visualizar aulas ordenadas;
- alterar título, descrição, duração, conteúdo e posição;
- remover aula, excluindo sem progresso ou desativando com progresso.

### 10.4. Material

- incluir link válido;
- incluir arquivo e seus metadados;
- pesquisar/visualizar materiais de uma aula;
- baixar/abrir conteúdo após autorização;
- alterar metadados, tipo e referência/conteúdo;
- excluir o material e seu conteúdo armazenado.

## 11. Autenticação e autorização

- Reutilizar `ISegurancaServico`, sessão, CSRF e `SegurancaConfiguracao` existentes.
- Manter `GESTOR` e `USUARIO` e acrescentar os papéis explícitos `PROFESSOR` e `SERVIDOR` em CML e Java.
- Substituir/expandir apenas os usuários de desenvolvimento para permitir testes dos dois perfis; autenticação em memória não será apresentada como solução de produção.
- Na criação, o professor responsável será obtido do usuário autenticado.
- Em alteração/exclusão, o domínio comparará o responsável persistido com o usuário autenticado; gestor será exceção explícita.
- Para Módulo, Aula e Material, a propriedade será validada percorrendo os identificadores até Curso por repositórios, nunca por professor enviado pelo cliente.
- Consultas de servidor exigirão curso publicado e uma porta real de permissão/matrícula.
- `AutenticacaoRecurso` exporá autorizações dos quatro agregados para o frontend condicionar menu e ações.

## 12. Estratégia de persistência

### 12.1. Modelo relacional inicial

Criar `docs/cesaredu/projeto.dbml` com, no mínimo:

- `CUR_CURSO`: PK `CUR_ID`, título, descrição, situação e professor responsável.
- `MOD_MODULO`: PK `MOD_ID`, FK `CUR_ID`, título, descrição e posição; unicidade de `(CUR_ID, MOD_POSICAO)`.
- `AUL_AULA`: PK `AUL_ID`, FK `MOD_ID`, título, descrição, duração, conteúdo, posição e situação; unicidade de `(MOD_ID, AUL_POSICAO)`.
- `MAT_MATERIAL`: PK `MAT_ID`, FK `AUL_ID`, título, descrição, tipo, referência e metadados.
- eventual `MCO_MATERIAL_CONTEUDO`: PK/FK para Material, conteúdo binário e metadados técnicos, caso seja aprovada a persistência de arquivos no banco.

As chaves artificiais serão `Long` autoincrementadas no JPA e `String` nos identificadores do domínio, conforme a convenção D5.

### 12.2. Decisão de armazenamento recomendada

Para o escopo acadêmico, recomenda-se persistir o arquivo em coluna BLOB separada (`MCO_MATERIAL_CONTEUDO`) e manter no agregado apenas referência e metadados. Benefícios:

- mesma transação do material;
- remoção comprovável e consistente;
- nenhum segundo serviço, bucket ou diretório compartilhado;
- testes de integração reproduzíveis com H2;
- nenhuma dependência nova.

A limitação é o custo para arquivos grandes. É necessário aprovar um limite técnico de upload e confirmar se o grupo exige armazenamento externo. Se houver armazenamento externo já planejado, será criada uma SPI e um adaptador correspondente, com compensação em caso de falha.

### 12.3. Evolução de esquema

O projeto atual não possui mecanismo de migration. Antes de adicionar Flyway, deve-se confirmar se o D5 espera geração de schema por JPA neste trabalho. A recomendação é:

1. manter `projeto.dbml` como fonte do desenho;
2. mapear explicitamente nomes e restrições em JPA;
3. adicionar migration somente se o grupo adotar esse mecanismo globalmente, evitando uma estratégia paralela criada por uma única funcionalidade.

## 13. Contratos de API propostos

Usar o prefixo D5 `/backend/cesaredu/{agregado}` e as operações padrão:

- `GET /pesquisa`;
- `GET /inclusao` e `POST /incluir`;
- `GET /{id}/alteracao` e `POST /{id}/alterar`;
- `GET /{id}/exclusao` e `POST /{id}/excluir`, quando a exclusão padrão expressar corretamente a regra.

Operações adicionais necessárias:

- `GET /backend/cesaredu/curso/{id}/visualizacao` — cabeçalho e estrutura autorizada do curso.
- `POST /backend/cesaredu/curso/{id}/remover` — decide exclusão física ou arquivamento.
- `GET /backend/cesaredu/modulo/{id}/visualizacao` — módulo e aulas autorizadas.
- `POST /backend/cesaredu/aula/{id}/remover` — decide exclusão física ou desativação.
- `GET /backend/cesaredu/aula/{id}/visualizacao` — aula e materiais autorizados.
- `POST /backend/cesaredu/material/incluir-arquivo` — inclusão multipart de arquivo.
- `POST /backend/cesaredu/material/{id}/substituir-arquivo` — troca multipart do conteúdo.
- `GET /backend/cesaredu/material/{id}/conteudo` — visualização/download autorizado.

Filtros de pesquisa incluirão os identificadores do pai, situação e ordenação por posição. As respostas de tela serão projeções/recursos próprios; entidades JPA nunca serão expostas.

O contrato final será documentado com exemplos após a modelagem CML e antes do frontend.

## 14. Estratégia de frontend

### 14.1. Estrutura

- Criar um layout CESAR Edu com menu lateral e tokens CSS derivados do protótipo, sem copiar dados estáticos.
- Manter `App`, `RotaProtegida`, notificações e reautenticação existentes.
- Usar `queryOptions`, loaders e `useSuspenseQuery` para dados iniciais.
- Usar `useMutation`, invalidar as consultas afetadas e publicar mensagens de sucesso/erro.
- Usar React Hook Form em todos os formulários.
- Estender `chamarApi` de forma compatível para `FormData`, sem definir manualmente `Content-Type`, e cobrir a mudança com testes.
- Exibir ações conforme as autorizações retornadas pelo backend.

### 14.2. Rotas sugeridas

- `/cesaredu/curso/pesquisa` — “Meus cursos” para professor ou cursos disponíveis para servidor.
- `/cesaredu/curso/:cursoId/visualizacao` — curso e módulos.
- `/cesaredu/modulo/:moduloId/visualizacao` — módulo e aulas.
- `/cesaredu/aula/:aulaId/visualizacao` — aula e materiais.

Inclusão, alteração e remoção podem ser modais sobre essas rotas, preservando o comportamento visual, desde que cada modal carregue dados reais e trate URL/navegação de forma acessível.

### 14.3. Componentes principais

- `LayoutCesaredu`, `MenuLateral`, `CabecalhoPagina`, `Breadcrumbs`.
- `ListaCursos`, `FormularioCurso`, `ModalRemocaoCurso`, `BadgeSituacaoCurso`.
- `ListaModulos`, `FormularioModulo`, `ModalExclusaoModulo`.
- `ListaAulas`, `FormularioAula`, `ModalRemocaoAula`.
- `ListaMateriais`, `FormularioMaterial`, `ModalExclusaoMaterial`.
- estados `Carregando`, vazio e erro por rota.

Telas de provas, comentários, avaliações, trilhas e avisos não serão implementadas neste escopo.

## 15. Estratégia de testes

### 15.1. BDD/Cucumber

Criar quatro features em português:

- `curso.feature`;
- `modulo.feature`;
- `aula.feature`;
- `material.feature`.

Cada RN terá ao menos um cenário e as regras críticas terão sucesso e falha. As step definitions usarão serviços reais de domínio e mocks apenas para SPIs, conforme a skill `desenvolver-testes`.

### 15.2. Domínio

- validações de obrigatoriedade, duração, posição, situação e referência;
- propriedade do professor e bypass do gestor;
- relacionamento pai inexistente;
- reordenação consistente;
- exclusão bloqueada ou conversão em arquivamento/desativação;
- Strategy de referência de material.

### 15.3. Infraestrutura

- um `@DataJpaTest` por repositório de domínio e de aplicação;
- FKs, unicidade por posição, conversão de identificadores e consultas autorizadas;
- arquivo/link, conteúdo e exclusão do armazenamento;
- consultas sem N+1 para as projeções das telas.

### 15.4. Backend e segurança

- endpoints de professor responsável, outro professor, gestor, servidor permitido e servidor negado;
- CSRF/sessão e códigos 400/401/403/404/409 conforme o manipulador D5;
- payloads de projeção e operações adicionais.

### 15.5. Frontend

- loaders, estado vazio e falha;
- formulários válidos/inválidos;
- criar, editar, remover/arquivar/desativar;
- upload/download;
- ações ocultas sem autorização;
- navegação Curso -> Módulo -> Aula;
- regressão dos 11 testes existentes.

## 16. Padrão de projeto recomendado

Adotar conscientemente **Strategy** para validar e manipular referências de Material:

- problema: arquivo, link externo e vídeo possuem validações e operações diferentes;
- contexto: F004;
- participantes previstos: `EstrategiaReferenciaMaterial`, `EstrategiaArquivoMaterial`, `EstrategiaLinkMaterial` e, se aprovado, `EstrategiaVideoMaterial`;
- cliente: `MaterialServico` ou serviço de aplicação de conteúdo;
- benefício: evita condicionais espalhadas no domínio, backend e persistência e permite acrescentar tipos sem alterar as estratégias existentes;
- testes: cenários de referência válida/inválida e testes unitários de cada estratégia.

Não será declarado Observer apenas porque existe no SGB, nem Template Method apenas porque o D5 possui hooks. O projeto CESAR Edu atualmente não implementa nenhum dos seis padrões de forma consciente. Strategy contribuirá com um padrão; os outros três devem ser selecionados pelo grupo em problemas reais das demais funcionalidades.

## 17. Arquivos previstos

### 17.1. Criar

- `docs/cesaredu/funcionalidades/F001.md` a `F004.md`.
- `docs/cesaredu/projeto.dbml`.
- `docs/matriz_rastreabilidade_gabriel.md`.
- `docs/padroes/strategy-material.md`.
- `docs/registro_ia_gabriel.md`.
- `dominio-cesaredu/src/test/resources/features/{curso,modulo,aula,material}.feature`.
- Pacotes `dominio-cesaredu/src/main/java/cesar/edu/cesaredu/dominio/cesaredu/{curso,modulo,aula,material}` com entidade, identificador, enumerações/VOs, serviço, autorizações, `package-info.java` e subpacote `spi`.
- Step definitions correspondentes em `dominio-cesaredu/src/test/java/...`.
- Pacotes equivalentes de projeção/consulta/serviço em `aplicacao`.
- Entidades JPA, interfaces Spring Data e adaptadores em `infraestrutura`.
- Testes de repositório em `infraestrutura/src/test/java/...`.
- Controladores em `ui-backend/src/main/java/.../ui/backend/cesaredu/{curso,modulo,aula,material}`.
- Testes de segurança/integração REST em `ui-backend/src/test/java/...`.
- Pastas React `src/app/curso`, `modulo`, `aula`, `material` e `componentes`, com testes próximos aos componentes.
- CSS/tokens do layout CESAR Edu em arquivo próprio do frontend.

### 17.2. Modificar

- `docs/compartilhado/projeto.cml` — somente papéis aprovados.
- `docs/cesaredu/projeto.cml` — quatro agregados e contratos.
- `docs/projeto.dbml` — complemento/importação conforme a convenção que o grupo definir.
- `dominio-compartilhado/.../Autorizacao.java` — papéis, preservando compatibilidade.
- `ui-backend/.../seguranca/SegurancaConfiguracao.java` — usuários/papéis de desenvolvimento.
- `ui-backend/.../seguranca/AutenticacaoRecurso.java` e `AutenticacaoControlador.java` — autorizações de menu.
- `ui-frontend/.../src/app/App.tsx` e `rotas.tsx` — layout, menu e rotas.
- `ui-frontend/.../src/d5/api.ts` e `api.test.ts` — multipart compatível com CSRF.

Os `pom.xml` só serão alterados se uma necessidade técnica for demonstrada e aprovada. A proposta de BLOB não exige dependência nova.

## 18. Riscos e mitigação

| Risco                                                  | Impacto                                 | Mitigação                                                      |
| ------------------------------------------------------ | --------------------------------------- | ---------------------------------------------------------------- |
| JDK 25 ausente                                         | backend não compila nem testa          | instalar/configurar JDK 25 antes da Fase 2                       |
| Node abaixo do engine de pacotes                       | resultado não reproduzível            | usar Node >= 22.22.2 compatível                                 |
| permissão e histórico sem contratos                  | RN de acesso e preservação bloqueadas | coordenar portas mínimas com os responsáveis                   |
| autenticação atual só conhece GESTOR/USUARIO | propriedade não representável         | acrescentar papéis sem remover os atuais                        |
| divergência de ordem                                  | comportamento contraditório            | decisão D01 abaixo e testes explícitos                         |
| divergência de exclusão de aula                      | perda de progresso                      | decisão D02, priorizando RN explícita                          |
| upload sem limite definido                             | memória/BD e segurança                | aprovar limite e tipos MIME permitidos                           |
| BLOB grande                                            | desempenho                              | limite técnico; migrar para SPI externa se requisito justificar |
| alterações concorrentes de posição                 | posições duplicadas                   | unique constraint e reordenação transacional                   |
| consultas hierárquicas                                | N+1                                     | projeções JPQL específicas e testes de integração           |
| arquivos de outros integrantes                         | conflito de merge                       | alterações pontuais e nenhuma refatoração global             |

## 19. Divergências e decisões para aprovação

### D01 — Ordem de módulos e aulas

- Regras RN3 permitem alterar posição.
- Protótipos dizem que a posição é automática e não pode ser alterada.
- Recomendação: posição inicial automática; edição/reordenação posterior permitida somente ao professor responsável, com atualização transacional das posições afetadas. As telas ganharão controle de posição/reordenação sem descaracterizar o protótipo.

### D02 — Exclusão de aula com progresso

- RN4 exige preservar histórico e desativar logicamente.
- Protótipo anuncia exclusão definitiva de aula, materiais e comentários.
- Recomendação: sem progresso, exclusão física com tratamento explícito dos materiais; com progresso, desativação e preservação. O modal exibirá a consequência real devolvida pelo backend.

### D03 — Curso sem/com histórico

- Recomendação: ação única “Remover curso”; o serviço exclui fisicamente quando não há histórico e arquiva quando há matrícula, progresso ou certificado. A UI informa o resultado antes da confirmação.

### D04 — Material de estudo

- Recomendação: `ARQUIVO`, `LINK_EXTERNO` e `VIDEO_COMPLEMENTAR`, Strategy por tipo, BLOB transacional para arquivos e limite de upload a ser definido.

### D05 — Permissão e histórico de outros integrantes

- Recomendação: criar somente portas (`IAcessoCursoConsulta`, `IHistoricoCursoConsulta` e `IHistoricoAulaConsulta`, nomes finais na Fase 2) e coordenar adaptadores com os responsáveis por matrícula/progresso/certificado. Não assumir que todo curso publicado é acessível e não criar mocks em produção.
- Esta decisão precisa de informação do grupo para que as 16 regras possam chegar a `VALIDADO`.

### D06 — Papéis

- Recomendação: adicionar `PROFESSOR` e `SERVIDOR`; manter `GESTOR` e temporariamente `USUARIO` até confirmar que nenhum integrante depende dele.

### D07 — Context Map

- Recomendação: aprovar o único bounded context `cesaredu` com quatro agregados. Não criar contextos “Professor” e “Servidor” com base apenas em telas/personas.

## 20. Matriz preliminar de rastreabilidade

Todos os itens permanecem `PENDENTE`, porque a Fase 2 ainda não foi autorizada.

| ID       | Regra                                        | Agregado | Caso de uso/endpoint principal         | Tela                      | Cenário           | Status   |
| -------- | -------------------------------------------- | -------- | -------------------------------------- | ------------------------- | ------------------ | -------- |
| F01-RN01 | criar curso com professor                    | Curso    | `POST curso/incluir`                 | Meus cursos/Novo          | criar curso        | PENDENTE |
| F01-RN02 | consultar curso próprio/publicado permitido | Curso    | `GET curso/pesquisa`, visualização | Meus cursos/Trilhas/Curso | consultar curso    | PENDENTE |
| F01-RN03 | alterar por responsável/gestor              | Curso    | `POST curso/{id}/alterar`            | Editar curso              | alterar curso      | PENDENTE |
| F01-RN04 | excluir ou arquivar por histórico           | Curso    | `POST curso/{id}/remover`            | Remover/Arquivar          | remover curso      | PENDENTE |
| F02-RN01 | criar módulo em curso próprio              | Modulo   | `POST modulo/incluir`                | Novo módulo              | criar módulo      | PENDENTE |
| F02-RN02 | listar ordenado e autorizado                 | Modulo   | `GET modulo/pesquisa`                | Curso/Módulos            | consultar módulos | PENDENTE |
| F02-RN03 | alterar dados e posição                    | Modulo   | `POST modulo/{id}/alterar`           | Editar módulo            | reordenar módulo  | PENDENTE |
| F02-RN04 | bloquear exclusão com aulas                 | Modulo   | `POST modulo/{id}/excluir`           | Excluir módulo           | excluir módulo    | PENDENTE |
| F03-RN01 | criar aula em módulo de curso próprio      | Aula     | `POST aula/incluir`                  | Nova aula                 | criar aula         | PENDENTE |
| F03-RN02 | listar ordenada e autorizada                 | Aula     | `GET aula/pesquisa`, visualização  | Módulo/Aula              | consultar aulas    | PENDENTE |
| F03-RN03 | alterar dados e posição                    | Aula     | `POST aula/{id}/alterar`             | Editar aula               | alterar aula       | PENDENTE |
| F03-RN04 | excluir ou desativar por progresso           | Aula     | `POST aula/{id}/remover`             | Remover aula              | remover aula       | PENDENTE |
| F04-RN01 | criar material válido em aula própria      | Material | `POST material/incluir*`             | Adicionar material        | criar material     | PENDENTE |
| F04-RN02 | consultar/baixar quando permitido            | Material | `GET material/pesquisa`, conteúdo   | Aula/Materiais            | acessar material   | PENDENTE |
| F04-RN03 | alterar por responsável                     | Material | `POST material/{id}/alterar*`        | Editar material           | alterar material   | PENDENTE |
| F04-RN04 | excluir registro e conteúdo                 | Material | `POST material/{id}/excluir`         | Excluir material          | excluir material   | PENDENTE |

## 21. Critérios de aceite

Uma funcionalidade só avançará para `VALIDADO` quando:

- CML, DBML, domínio, JPA, consulta, API e React estiverem coerentes;
- cenários de sucesso e falha da RN passarem no Cucumber;
- testes unitários, `@DataJpaTest`, backend e frontend pertinentes passarem;
- professor não responsável e servidor sem permissão forem rejeitados;
- curso/aula com histórico forem preservados;
- ordenação não produzir lacunas ou duplicidade;
- material inválido for rejeitado e material excluído não puder ser acessado;
- não houver mock, array estático ou placeholder em produção;
- build completo executar em JDK 25 e frontend em versão compatível de Node;
- documentação e matriz de rastreabilidade estiverem atualizadas.

## 22. Checklist incremental

### Preparação

- [ ] Aprovar este plano e D01–D07.
- [ ] Configurar JDK 25.
- [ ] Configurar Node compatível.
- [ ] Obter contratos/fontes de permissão e histórico do grupo.

### Fase 2

- [ ] Especificar F001–F004 nos documentos do subdomínio.
- [ ] Escrever cenários BDD antes do código.
- [ ] Detalhar e validar todos os CML separadamente.
- [ ] Projetar e revisar DBML.
- [ ] Documentar Strategy e decisões arquiteturais.

### Fase 3 — por funcionalidade

- [ ] Curso ponta a ponta.
- [ ] Módulo ponta a ponta.
- [ ] Aula ponta a ponta.
- [ ] Material ponta a ponta.
- [ ] Atualizar matriz e registro de IA a cada incremento.

### Fase 4

- [ ] `mvn test` completo.
- [ ] Cucumber completo.
- [ ] testes e build React.
- [ ] validação CML.
- [ ] validação de persistência e segurança.
- [ ] revisão visual contra os protótipos.
- [ ] relatório final com arquivos, comandos, resultados e limitações.

## 23. Comandos executados na Fase 0

```text
git status --short --branch
git log -5 --oneline --decorate
java -version
mvn test (Maven 3.9.16 do IntelliJ; falhou por JDK 23 versus release 25)
npm.cmd install --no-package-lock --ignore-scripts
npm.cmd test (11 testes aprovados)
npm.cmd run build (aprovado)
mvn -q exec:java -f .agents/skills/validar-modelo/scripts/pom.xml -Dexec.args="validate --input ..."
```

Os dois repositórios externos foram clonados somente em pasta temporária para leitura. Nenhum artefato deles foi copiado para o projeto.
