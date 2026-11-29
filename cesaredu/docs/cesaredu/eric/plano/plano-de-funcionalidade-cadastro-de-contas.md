# Plano da ERIC-F2 — Cadastro de contas da trilha

**Responsável:** Eric Gonçalves Albuquerque
**Perfil:** Gestor
**Complexidade:** Fácil
**Subdomínio:** cesaredu
**Padrão de projeto:** Proxy (`VinculoProfessorTrilhaProtegido`)
**Fonte:** [funcionalidades.md](../funcionalidades.md) e [padrao-projeto.md](../padrao-projeto.md)

## Escopo

O gestor cadastra professores com vínculo permanente à sua trilha e servidores com matrícula ativa na trilha. Ambos recebem conta com credencial provisória, troca obrigatória no primeiro acesso e CPF/e-mail únicos entre todos os perfis. O gestor pode desativar a matrícula, sem reativá-la, transferi-la ou excluí-la; ela não substitui o fluxo da ERIC-F3.

## Decisões confirmadas

- O papel de negócio é `GESTOR`; `ADMINISTRADOR` não será usado para autorizar regras.
- O cadastro só pode ser feito por gestor ativo e na trilha sob sua responsabilidade.
- O cadastro de servidor cria uma matrícula ativa; somente o gestor responsável pode desativá-la, sem reativação, transferência ou exclusão; ela permanece sujeita ao fluxo de acesso interdisciplinar da ERIC-F3.
- O vínculo professor–trilha é permanente: inclusão permitida, alteração e exclusão bloqueadas pelo proxy.
- CPF e e-mail são únicos globalmente, sem distinção por perfil.
- A credencial provisória será devolvida uma única vez na resposta do cadastro e armazenada somente como hash; perda exige fluxo separado de redefinição.
- A conta de demonstração GESTOR será persistida como `gestor@cesaredu.local` / `gestor`; as contas de demonstração existentes permanecem disponíveis.
- Contas persistidas autenticam pelo e-mail e usam o identificador numérico como identidade interna; quem estiver com troca obrigatória pendente só acessa autenticação e troca de credencial.

## Etapas

Cada etapa começa após a anterior estar concluída; manter um commit por etapa.

### 1 — Especificar funcionalidade
- [x] Especificar ERIC-F2 em `docs/cesaredu/eric/funcionalidades.md`, incluindo cadastro de professor e servidor.

### 2 — Especificar testes BDD
- [x] Criar `professor.feature` e `matricula-trilha.feature`, com `# language: pt`.
- [x] Cobrir cada regra de negócio com cenários positivos e negativos, inclusive as contas de servidor e sua matrícula.
- [x] Atualizar a matriz de cenários em `docs/cesaredu/eric/cenarios-teste-bdd.md`.

### 3 — Projetar software
- [x] Completar `docs/cesaredu/context-map.cml` com credencial codificada e primeiro acesso em Usuario, repositórios para unicidade global e escopo do gestor, e serviços/repositórios de Professor, TrilhaDeAprendizagem e MatriculaTrilha.
- [x] Declarar a interface de repositório do vínculo que será protegida pelo proxy; o proxy é detalhe de implementação da infraestrutura.
- [x] Validar `docs/cesaredu/context-map.cml` com Context Mapper 6.12.0: `has been validated without errors`.

### 4 — Desenvolver domínio
- [x] Implementar Usuario, TrilhaDeAprendizagem, Professor e MatriculaTrilha, seus identificadores, serviços e SPIs com D5, programação defensiva e `@NullMarked`.
- [x] Restringir inclusão e consulta ao gestor da trilha nos serviços, sem usar ADMINISTRADOR; atualização/exclusão do vínculo docente são negadas pelo serviço.
- [x] Validar unicidade global de CPF/e-mail, credencial codificada com troca pendente e troca da credencial pelo próprio usuário.
- [x] Criar matrícula ativa para o servidor cadastrado.
- [x] Permitir somente a desativação da matrícula pelo gestor responsável, preservando-a e impedindo reativação, transferência ou exclusão.
- [x] Implementar o proxy de infraestrutura que também bloqueia alteração/exclusão do vínculo por acesso direto ao repositório (etapa 7).
- [x] Validar com `mvn -q compile` usando Java 25.

### 5 — Desenvolver testes
- [x] Criar `ProfessorStepDefinitions` e `MatriculaTrilhaStepDefinitions`, com repositórios mockados via Mockito.
- [x] Automatizar os cenários de ambas as features; não alterar `CucumberTests`.
- [x] Executar `mvn test -pl dominio-cesaredu -am`: 77 cenários/testes, todos passaram, inclusive desativação e operações proibidas.

### 6 — Projetar banco
- [x] Acrescentar `USU_USUARIO`, `TDA_TRILHA_APRENDIZAGEM`, `VPT_VINCULO_PROFESSOR_TRILHA` e `MTR_MATRICULA_TRILHA`, com chaves e campos alinhados aos agregados.
- [x] Garantir CPF/e-mail globalmente únicos e um único vínculo docente por usuário; manter índice de consulta da matrícula sem restringir registros inativos.
- [x] Validar o arquivo com `dbml2sql` (PostgreSQL): compilação aprovada, 16 tabelas geradas.

### 7 — Desenvolver infraestrutura
- [x] Implementar entidades JPA e repositórios Spring Data para Usuario, TrilhaDeAprendizagem, Professor e MatriculaTrilha, com conversão de identificadores.
- [x] Implementar `VinculoProfessorTrilhaProtegido`, que encaminha inclusão/leitura e rejeita alteração/exclusão direta.
- [x] Criar testes `@DataJpaTest` para mapeamento, chaves estrangeiras, unicidade de CPF/e-mail e de vínculo, matrícula ativa/desativada e proteção do vínculo.
- [x] Executar `mvn test -pl infraestrutura -am`: 14 testes novos e a suíte existente passaram.

### 8 — Desenvolver backend
- [x] Implementar serviço de aplicação, endpoints REST, Swagger e autenticação/autorização de GESTOR, preservando as demonstrações atuais.
- [x] Retornar a credencial provisória uma única vez, persistir somente o hash e exigir sua troca antes de liberar os endpoints.
- [x] Testar cadastro de professor/servidor, persistência, autorização, troca obrigatória da credencial e endpoints com `@SpringBootTest`, MockMvc e `springSecurity()`.
- [x] Executar `mvn test -pl ui-backend -am`: testes BDD, infraestrutura e backend passaram.

### 9 — Desenvolver frontend
- [x] Implementar rotas e telas de cadastro de professor e servidor, além da desativação de matrícula.
- [x] Exibir a credencial provisória uma única vez e restringir as operações da trilha ao gestor.
- [x] Exigir a troca da credencial antes de liberar a navegação e testar os fluxos React.

## Fechamento

- [ ] Executar os testes relevantes e verificar o build.
- [ ] Atualizar o registro de uso de IA em `docs/uso-ia/eric-goncalves/`.
- [ ] Revisar o diff e confirmar que artefatos `target/` não foram incluídos.
