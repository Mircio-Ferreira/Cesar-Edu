# Plano da ERIC-F1 — Dashboard analítico do gestor

**Responsável:** Eric Gonçalves Albuquerque
**Perfil:** Gestor
**Complexidade:** Alta
**Subdomínio:** cesaredu
**Padrão de projeto:** Proxy (`DashboardProtegido`)
**Fonte:** [funcionalidades.md](../funcionalidades.md) e [padrao-projeto.md](../padrao-projeto.md)

## Escopo

Dashboard com filtros interativos e visualizações salvas, auditoria das consultas, progresso mensal da equipe, acompanhamento individual, fila de homologação, alertas de estagnação, métricas de aprovação/reprovação e comparativos entre trilhas.

## Decisões de projeto

- O papel de negócio é `GESTOR`; `ADMINISTRADOR` não autoriza as regras.
- O proxy garante o escopo de trilhas e servidores do gestor responsável antes de delegar as consultas.
- A janela temporal filtra matrículas pela data de matrícula e eventos pela data do evento; registros sem data ficam fora de períodos finitos e entram somente em “Todo o histórico”.
- O modelo não contém prazo de conclusão por curso; a métrica de evasão é apresentada como estimativa de inatividade superior a 15 dias, não como abandono confirmado antes do prazo.
- A configuração atual salva filtros e meta mensal. Ordenação e layout personalizáveis seguem pendentes.
- As projeções e a proteção ficam nas camadas de aplicação e infraestrutura, reaproveitando os agregados existentes; não foi criado um novo agregado de domínio para relatórios.

## Etapas

Cada etapa começa após a anterior estar concluída; manter um commit por etapa.

### 1 — Especificar funcionalidade
- [x] ERIC-F1 e suas dez regras estão especificadas em `docs/cesaredu/eric/funcionalidades.md`.

### 2 — Especificar testes BDD
- [x] Criar feature em português, cobrindo cada regra com cenários positivos e negativos em `docs/cesaredu/eric/features/dashboard-analitico.feature`.
- [x] Atualizar a matriz de cenários em `docs/cesaredu/eric/cenarios-teste-bdd.md`.
- [ ] Implementar StepDefinitions Cucumber para ERIC-F1; a cobertura atual usa testes MockMvc.

### 3 — Projetar software
- [x] Completar `docs/cesaredu/context-map.cml` com as projeções e componentes de dashboard.
- [x] Projetar projeções analíticas, filtros persistidos, auditoria e `DashboardProtegido`.
- [ ] Validar o modelo e confirmar `validated without errors`.

### 4 — Desenvolver domínio
- [ ] Implementar o domínio com D5, programação defensiva e `@NullMarked`.
- [ ] Proteger toda consulta ao escopo das trilhas sob responsabilidade do gestor.
- [ ] Implementar as regras de domínio que forem definidas pelo modelo e cenários.

### 5 — Desenvolver testes
- [ ] Criar StepDefinitions com Cucumber e Mockito; não alterar `CucumberTests`.
- [ ] Executar `mvn test -pl dominio-cesaredu -am`.

### 6 — Projetar banco
- [x] Acrescentar as tabelas necessárias e timestamps analíticos a `docs/cesaredu/projeto.dbml`.

### 7 — Desenvolver infraestrutura
- [x] Implementar persistência e consultas analíticas, cuidando do isolamento por gestor.
- [ ] Criar testes `@DataJpaTest`; os testes de integração estão no módulo `ui-backend`.

### 8 — Desenvolver backend
- [x] Implementar consultas, projeções, serviços de aplicação e API REST.
- [x] Testar endpoints com MockMvc e `springSecurity()`, incluindo isolamento de dados e formato das métricas.
- [ ] Executar `mvn test -pl ui-backend -am`.

### 9 — Desenvolver frontend
- [x] Implementar dashboard React, filtros, visualizações persistidas, tabelas, indicadores e navegação para homologações.
- [x] Integrar estados de carregamento/erro e autorização do gestor.

## Fechamento

- [ ] Verificar os resultados quantitativos das métricas e executar os testes relevantes.
- [x] Atualizar o registro de uso de IA em `docs/uso-ia/eric-goncalves/`.
- [x] Revisar o diff e confirmar que nenhum artefato compilado foi incluído; os `.gitkeep` existentes em `target/` foram preservados.

### Validação desta implementação

- `mvn -pl ui-backend -am -DskipTests clean compile`: passou.
- `npm run build`: passou.
- Testes focados `App.test.tsx` e `Dashboard.test.tsx`: 8 passaram.
- `DashboardControladorTest`: não executou os casos; o contexto falhou ao carregar `AprendizagemConfiguracao` com `NoClassDefFoundError: ITrilhaDeAprendizagemRepositorio`, antes de inicializar os testes do dashboard.
- A validação quantitativa via API permanece pendente até corrigir a inicialização do contexto e executar o teste de integração.
