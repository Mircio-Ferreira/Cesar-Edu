# Plano da ERIC-F3 — Homologação de solicitações de acesso

**Responsável:** Eric Gonçalves Albuquerque
**Perfil:** Gestor
**Complexidade:** Fácil
**Subdomínio:** cesaredu
**Padrão de projeto:** Proxy (`SolicitacaoAcessoProtegida`)
**Fonte:** [funcionalidades.md](../funcionalidades.md) e [padrao-projeto.md](../padrao-projeto.md)

## Escopo

O gestor consulta solicitações pendentes destinadas às suas trilhas e aprova ou rejeita cada uma. A aprovação cria matrícula ativa; a rejeição exige parecer com no mínimo 10 caracteres. Decisões são irreversíveis e solicitações duplicadas são bloqueadas quando há pedido pendente ou matrícula ativa.

## Decisões de projeto

- Usar o papel `GESTOR`; não autorizar regras de negócio com `ADMINISTRADOR`.
- A autorização e o escopo da decisão ficam garantidos pelo proxy, que só delega após verificar gestor, trilha e situação pendente.
- Reutilizar os rascunhos existentes de `SolicitacaoAcessoTrilha` e `MatriculaTrilha` no context map, completando-os antes da implementação.

## Etapas

Cada etapa começa após a anterior estar concluída; manter um commit por etapa.

### 1 — Especificar funcionalidade
- [x] ERIC-F3 e suas quatro regras estão especificadas em `docs/cesaredu/eric/funcionalidades.md`.

### 2 — Especificar testes BDD
- [x] Criar `dominio-cesaredu/src/test/resources/features/solicitacao-acesso-trilha.feature` com `# language: pt`.
- [x] Cobrir cada regra com cenários positivos e negativos, incluindo isolamento por gestor, parecer mínimo, matrícula automática, decisão irreversível e duplicidade.
- [x] Atualizar a matriz de cenários em `docs/cesaredu/eric/cenarios-teste-bdd.md`.

### 3 — Projetar software
- [x] Completar `docs/cesaredu/context-map.cml` com o repositório, serviço, identificador e situação da solicitação, preservando a matrícula existente.
- [x] Modelar consulta por gestor, pedido de acesso, aprovação, rejeição e matrícula automática; definir o proxy como fronteira de proteção do repositório.
- [x] Validar o modelo com Context Mapper 6.12.0: `has been validated without errors`.

### 4 — Desenvolver domínio
- [x] Implementar agregado, identificador, situação, serviço e SPI com D5, programação defensiva e `@NullMarked`.
- [x] Validar parecer mínimo, estado pendente, decisão definitiva, duplicidade e criação da matrícula ativa.
- [x] Rejeitar com `NaoAutorizadoExcecao` consultas/decisões de gestores sem responsabilidade pela trilha; a proteção no proxy JPA fica para a etapa 7.
- [x] Validar com `mvn -q compile` usando Java 25.

### 5 — Desenvolver testes
- [x] Criar `SolicitacaoAcessoTrilhaStepDefinitions` com Cucumber e Mockito; não alterar `CucumberTests`.
- [x] Executar `mvn test -pl dominio-cesaredu -am`: 88 cenários passaram, incluindo a ERIC-F3 e os cenários anteriores.

### 6 — Projetar banco
- [x] Acrescentar `SAT_SOLICITACAO_ACESSO_TRILHA` com referências a servidor e trilha, justificativa, situação, parecer e índices de fila/duplicidade.
- [x] Validar `docs/cesaredu/projeto.dbml` com `dbml2sql` para PostgreSQL: compilação aprovada, 17 tabelas.

### 7 — Desenvolver infraestrutura
- [x] Implementar entidade JPA, consultas de pendências e duplicidade, repositório e proxy de acesso/decisão irreversível.
- [x] Adicionar testes `@DataJpaTest` para persistência, consultas, escopo do gestor e imutabilidade da decisão.
- [x] Executar `mvn test -pl infraestrutura -am`: suíte aprovada, incluindo 4 testes da ERIC-F3 e 88 cenários de domínio.

### 8 — Desenvolver backend
- [x] Implementar projeção e serviço de aplicação, endpoints REST para solicitar, consultar fila, aprovar e rejeitar, documentação Swagger e autorização no recurso de autenticação.
- [x] Testar com MockMvc e `springSecurity()`: solicitação e duplicidade, fila isolada por gestor, aprovação com matrícula ativa, parecer mínimo, autenticação e OpenAPI.
- [x] Executar `mvn test -pl ui-backend`: 14 testes passaram, incluindo os 5 testes da ERIC-F3.
- [ ] Reexecutar `mvn test -pl ui-backend -am` após resolver 37 `UndefinedStepException` em `CucumberTests` no módulo de domínio, antes de considerar a suíte de todo o reactor verde.

### 9 — Desenvolver frontend
- [ ] Implementar rota e interface de homologação, estados, justificativa e navegação da fila.
- [ ] Restringir a interface às autorizações do gestor.

## Fechamento

- [ ] Executar os testes relevantes e verificar o build.
- [ ] Atualizar o registro de uso de IA em `docs/uso-ia/eric-goncalves/`.
- [ ] Revisar o diff e confirmar que artefatos `target/` não foram incluídos.
