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
- As regras de cálculo, persistência de filtros, auditoria e agregação serão projetadas a partir das entidades já descritas na especificação e do contexto map.

## Etapas

Cada etapa começa após a anterior estar concluída; manter um commit por etapa.

### 1 — Especificar funcionalidade
- [x] ERIC-F1 e suas dez regras estão especificadas em `docs/cesaredu/eric/funcionalidades.md`.

### 2 — Especificar testes BDD
- [ ] Criar feature(s) em português, cobrindo cada regra com cenários positivos e negativos.
- [ ] Atualizar a matriz de cenários em `docs/cesaredu/eric/cenarios-teste-bdd.md`.

### 3 — Projetar software
- [ ] Completar `docs/cesaredu/context-map.cml` com modelos, serviços, repositórios e objetos de valor necessários.
- [ ] Projetar projeções analíticas, filtros persistidos, auditoria e `DashboardProtegido`.
- [ ] Validar o modelo e confirmar `validated without errors`.

### 4 — Desenvolver domínio
- [ ] Implementar o domínio com D5, programação defensiva e `@NullMarked`.
- [ ] Proteger toda consulta ao escopo das trilhas sob responsabilidade do gestor.
- [ ] Implementar as regras de domínio que forem definidas pelo modelo e cenários.

### 5 — Desenvolver testes
- [ ] Criar StepDefinitions com Cucumber e Mockito; não alterar `CucumberTests`.
- [ ] Executar `mvn test -pl dominio-cesaredu -am`.

### 6 — Projetar banco
- [ ] Acrescentar as tabelas necessárias ao arquivo compartilhado `docs/cesaredu/projeto.dbml`.

### 7 — Desenvolver infraestrutura
- [ ] Implementar persistência e consultas analíticas JPA, cuidando de paginação e isolamento por gestor.
- [ ] Criar testes `@DataJpaTest` e executar `mvn test -pl infraestrutura -am`.

### 8 — Desenvolver backend
- [ ] Implementar consultas, projeções, serviços de aplicação, API REST e Swagger.
- [ ] Testar endpoints com MockMvc e `springSecurity()`, incluindo isolamento de dados e formato das métricas.
- [ ] Executar `mvn test -pl ui-backend -am`.

### 9 — Desenvolver frontend
- [ ] Implementar dashboard React, filtros, visualizações persistidas, tabelas, indicadores e navegação para homologações.
- [ ] Integrar estados de carregamento/erro e autorizações do gestor.

## Fechamento

- [ ] Verificar os resultados quantitativos das métricas e executar os testes relevantes.
- [ ] Atualizar o registro de uso de IA em `docs/uso-ia/eric-goncalves/`.
- [ ] Revisar o diff e confirmar que artefatos `target/` não foram incluídos.
