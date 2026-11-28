
# Implementação das funcionalidades individuais — CESAR Edu

## 1. Papel e objetivo

Atue como um engenheiro de software sênior especializado em Java, Spring Boot, Domain-Driven Design (DDD), Clean Architecture, Design Patterns, JPA, BDD, Cucumber, TDD e React.

Seu objetivo é implementar integralmente as quatro funcionalidades sob minha responsabilidade no projeto acadêmico CESAR Edu, respeitando a arquitetura existente, os requisitos estabelecidos pelo professor, os modelos de domínio e os protótipos de interface disponibilizados pelo grupo.

Não quero apenas exemplos de código, sugestões ou um plano teórico. Quero uma implementação funcional, integrada ao projeto existente, testada, documentada e adequada aos critérios de avaliação acadêmica.

## 2. Repositórios de referência

### 2.1. Projeto principal — CESAR Edu

https://github.com/Mircio-Ferreira/Cesar-Edu

Este é o projeto oficial do grupo e a base sobre a qual toda a implementação deverá ser realizada.

Sua arquitetura atual está organizada nos seguintes módulos:

- aplicacao
- dominio-cesaredu
- dominio-compartilhado
- infraestrutura
- ui-backend
- ui-frontend

Preserve essa estrutura modular, suas responsabilidades, convenções, dependências e decisões arquiteturais.

Não crie um novo projeto Spring Boot independente nem substitua a arquitetura existente por uma arquitetura genérica.

O código disponível no workspace local deve ser considerado a versão de trabalho principal, pois pode conter alterações ainda não publicadas no GitHub.

### 2.2. Protótipos de interface

https://github.com/Mircio-Ferreira/Cesar-Edu-Protopipo-telas-

Este repositório contém os protótipos de alta fidelidade das interfaces do sistema, atualmente representados por arquivos HTML, CSS e JavaScript.

A implementação definitiva do frontend deverá ser realizada em React, integrada ao backend real.

Analise especialmente:

- `prof-cursos.html`
- `prof-modulos.html`
- `prof-modulos-licitacoes.html`
- `prof-aulas.html`
- `prof-aula.html`
- `aluno-trilha.html`
- `aluno-curso.html`
- `aluno-curso-etica.html`
- `aluno-aula.html`
- `style.css`
- Demais arquivos necessários para compreender a navegação e os comportamentos das telas.

Utilize esses protótipos como referência visual e funcional, preservando a identidade visual, organização dos componentes, navegação, formulários, modais, estados e fluxos de interação.

Não reproduza dados estáticos dos protótipos como se fossem dados reais do sistema.

### 2.3. Projeto de referência do professor

https://github.com/profsauloaraujo/sgb-2025-01

Este repositório é a referência acadêmica e arquitetural disponibilizada pelo professor.

Estude sua implementação para compreender:

- Organização dos módulos Maven.
- Separação entre domínio, aplicação, infraestrutura e apresentação.
- Aplicação dos níveis de DDD.
- Modelagem de entidades e objetos de valor.
- Agregados e raízes de agregados.
- Serviços de domínio e aplicação.
- Interfaces e implementações de repositórios.
- Inversão de dependência.
- Persistência com mapeamento objeto-relacional.
- Organização dos casos de uso.
- Modelagem com Context Mapper e CML.
- Implementação de testes.
- Aplicação de padrões de projeto.
- Convenções de nomenclatura e organização de código.

Não copie o domínio de negócio do projeto SGB. Utilize-o como referência para aplicar corretamente seus conceitos arquiteturais ao domínio do CESAR Edu.

## 3. Documentos obrigatórios

Na raiz do workspace foram disponibilizados dois arquivos fundamentais.

### `trabalho_em_grupo.md`

Contém os requisitos acadêmicos gerais estabelecidos pelo professor.

Sua leitura integral é obrigatória antes de qualquer implementação.

Entre os requisitos estão:

- Sistema web desenvolvido em Java.
- Banco de dados relacional.
- Mapeamento objeto-relacional.
- Descrição do domínio utilizando linguagem onipresente.
- Mapa da história do usuário.
- Protótipos de alta fidelidade.
- Modelagem dos subdomínios utilizando Context Mapper e arquivos CML.
- Cenários de teste BDD.
- Automação dos cenários BDD utilizando Cucumber.
- Aplicação dos níveis preliminar, estratégico, tático e operacional do DDD.
- Clean Architecture.
- Utilização de pelo menos quatro dos padrões de projeto especificados pelo professor.
- Publicação dos artefatos no GitHub.
- Entrega das interações realizadas com inteligências artificiais, quando utilizadas.

### `funcionalidades_gabriel.md`

Contém a especificação detalhada das quatro funcionalidades sob minha responsabilidade, incluindo:

- Descrição das funcionalidades.
- Entidades envolvidas.
- Regras de negócio.
- Consultas necessárias.
- Restrições.
- Permissões.
- Comportamentos esperados.
- Descrições dos protótipos de interface.

Esse documento deverá ser a principal referência para a definição do comportamento funcional da minha implementação.

Leia também o `AGENTS.md`, as instruções existentes em `.agents/`, os documentos da pasta `docs/`, os arquivos CML e os demais artefatos já produzidos pelo grupo.

Não altere os documentos originais de requisitos para fazê-los corresponder a uma implementação incorreta.

## 4. Escopo individual de implementação

Minha responsabilidade está limitada às seguintes quatro funcionalidades, todas classificadas como de complexidade fácil.

### F01 — Gerenciamento de Cursos

Implementar:

- Criação de cursos.
- Consulta e visualização de cursos.
- Atualização de cursos.
- Exclusão ou arquivamento de cursos.
- Associação obrigatória com o professor responsável.
- Validação de propriedade e permissões.
- Visualização dos cursos disponíveis ao servidor.
- Preservação do histórico de matrículas, progresso e certificados.

Cursos com histórico não devem ser removidos permanentemente.

### F02 — Gerenciamento de Módulos

Implementar:

- Criação de módulos.
- Consulta e visualização de módulos.
- Atualização de módulos.
- Exclusão de módulos.
- Associação obrigatória com um curso existente.
- Ordenação dos módulos.
- Validação do professor responsável pelo curso.
- Validação da permissão de acesso do servidor.
- Tratamento da exclusão de módulos que possuem aulas vinculadas.

### F03 — Gerenciamento de Aulas

Implementar:

- Criação de aulas.
- Consulta e visualização de aulas.
- Atualização de aulas.
- Exclusão ou desativação de aulas.
- Associação obrigatória com um módulo existente.
- Validação de propriedade do curso.
- Gerenciamento de título, descrição, duração, conteúdo e posição.
- Validação da permissão de acesso do servidor.
- Preservação do histórico de progresso.

Aulas com histórico de progresso não devem ser removidas permanentemente.

### F04 — Gerenciamento de Materiais de Estudo

Implementar:

- Criação de materiais.
- Consulta e visualização de materiais.
- Atualização de materiais.
- Exclusão de materiais.
- Associação obrigatória com uma aula existente.
- Validação do tipo e da referência do material.
- Gerenciamento de arquivos ou links.
- Visualização e download, quando permitido.
- Validação de propriedade do curso.
- Validação das permissões do servidor.
- Remoção do arquivo do armazenamento, quando aplicável.

As 16 regras de negócio presentes em `funcionalidades_gabriel.md` devem ser integralmente atendidas.

Esses resumos não substituem a leitura da especificação completa.

## 5. Hierarquia das referências

Em caso de divergência, utilize a seguinte ordem de prioridade:

1. Requisitos acadêmicos obrigatórios do professor.
2. Regras de negócio explícitas das funcionalidades individuais.
3. Modelos de domínio e decisões arquiteturais aprovadas pelo grupo.
4. Arquitetura e convenções do projeto existente.
5. Projeto de referência do professor.
6. Protótipos visuais.
7. Decisões técnicas complementares propostas durante a implementação.

Não resolva silenciosamente conflitos entre fontes.

Documente a divergência, as alternativas possíveis, a decisão adotada e sua justificativa.

Existem divergências previamente identificadas relacionadas à alteração da ordem de módulos e aulas e à exclusão de aulas com histórico. Investigue essas questões e priorize a preservação dos dados e as regras de negócio explícitas.

Quando uma divergência exigir uma decisão de negócio não autorizada, solicite minha confirmação antes de consolidá-la.

## 6. Restrições arquiteturais

### 6.1. Clean Architecture

Respeite rigorosamente a separação de responsabilidades entre os módulos existentes.

A implementação deverá preservar:

- Independência das regras de negócio.
- Inversão de dependências.
- Separação entre domínio e infraestrutura.
- Separação entre casos de uso e mecanismos de apresentação.
- Baixo acoplamento.
- Alta coesão.
- Dependências direcionadas conforme a arquitetura adotada.

Antes de definir onde uma classe deve ser criada, examine como classes equivalentes são organizadas no projeto atual e no projeto do professor.

Não introduza uma estrutura tradicional de Controller, Service e Repository como substituição da arquitetura existente.

Evite:

- Regras de negócio concentradas em controllers.
- Regras de negócio implementadas exclusivamente no frontend.
- Dependências indevidas entre módulos.
- Entidades utilizadas apenas como estruturas passivas de dados, quando possuírem comportamentos de domínio.
- Serviços genéricos que concentrem responsabilidades distintas.
- Duplicação de abstrações existentes.
- Dependências circulares.
- Complexidade arquitetural desnecessária.

### 6.2. Domain-Driven Design

A implementação deverá contemplar os quatro níveis exigidos pelo professor.

#### Nível preliminar

- Compreensão do domínio.
- Linguagem onipresente.
- Identificação dos atores.
- Identificação das funcionalidades.
- Regras de negócio.
- Mapa da história do usuário.

#### Nível estratégico

- Identificação dos subdomínios.
- Bounded Contexts.
- Context Maps.
- Relacionamentos entre contextos.
- Modelagem utilizando Context Mapper.

#### Nível tático

Avalie e utilize, quando aplicável:

- Entities.
- Value Objects.
- Aggregates.
- Aggregate Roots.
- Domain Services.
- Repositories.
- Factories.
- Domain Events.
- Invariantes de domínio.

Não transforme automaticamente cada entidade em uma raiz de agregado.

Determine os limites dos agregados com base nas invariantes, consistência transacional, modelos CML e decisões arquiteturais existentes.

#### Nível operacional

Garanta a correspondência entre a modelagem, os casos de uso, a implementação, os testes e a execução das funcionalidades, seguindo a abordagem apresentada pelo professor.

### 6.3. Context Mapper

Analise os arquivos `.cml` existentes antes de implementar ou alterar classes de domínio.

Verifique a correspondência entre:

- Entidades.
- Objetos de valor.
- Agregados.
- Serviços.
- Repositórios.
- Bounded Contexts.
- Relacionamentos.

Caso seja necessário atualizar os modelos CML, faça alterações pontuais, coerentes com as quatro funcionalidades e sem sobrescrever a modelagem dos demais integrantes.

O modelo e o código não devem apresentar divergências injustificadas.

## 7. Design Patterns

O professor exige a utilização de pelo menos quatro dentre os seguintes padrões:

- Iterator.
- Decorator.
- Observer.
- Proxy.
- Strategy.
- Template Method.

Antes de selecionar novos padrões:

1. Identifique os padrões já implementados pelo grupo.
2. Verifique quais são efetivamente utilizados.
3. Identifique problemas concretos de design nas minhas funcionalidades.
4. Avalie quais padrões são apropriados para solucionar esses problemas.
5. Documente a justificativa de cada padrão adotado.

Considere possibilidades como:

- Strategy para comportamentos que variam conforme o tipo de material.
- Template Method para fluxos com etapas comuns e comportamentos específicos, quando existir uma abstração legítima.
- Observer para notificações ou eventos de domínio relevantes.
- Proxy para controle de acesso ou acesso indireto a recursos, quando apropriado.
- Decorator para composição de comportamentos adicionais.
- Iterator para abstração de mecanismos de navegação ou iteração relevantes ao domínio.

Essas possibilidades são sugestões, não decisões arquiteturais obrigatórias.

A exigência de quatro padrões refere-se ao projeto como um todo. Minha implementação deverá contribuir para seu cumprimento sem duplicar padrões existentes ou introduzir complexidade artificial, entãoescolha o padrão que não esta sendo utilizado e que mais se encaixa com as funcionalidades que serão implementadas.

Não considere automaticamente a existência de uma anotação, interface ou mecanismo interno de um framework como evidência suficiente da aplicação consciente de um padrão.

Para cada padrão utilizado, documente:

- Problema resolvido.
- Motivação.
- Participantes.
- Classes envolvidas.
- Módulos envolvidos.
- Benefícios.
- Testes correspondentes.

## 8. Backend e persistência

Utilize Java, Spring Boot e JPA, respeitando as versões e dependências já definidas nos arquivos `pom.xml`.

Não atualize versões ou introduza dependências sem necessidade técnica demonstrável.

A implementação deverá incluir, conforme as convenções existentes:

- Modelos de domínio.
- Casos de uso.
- Serviços.
- Contratos de repositório.
- Implementações de persistência.
- Mapeamento objeto-relacional.
- DTOs, quando necessários.
- Mapeadores, quando necessários.
- Endpoints REST.
- Validações.
- Tratamento de exceções.
- Controle de acesso.
- Gerenciamento transacional.
- Consultas relacionais.
- Configuração e evolução do banco de dados.

Respeite as seguintes condições:

- Validar a existência das entidades relacionadas.
- Garantir a integridade referencial.
- Não permitir alterações por professores não autorizados.
- Não permitir acesso indevido aos servidores.
- Não confiar exclusivamente em identificadores enviados pelo frontend para determinar a identidade do usuário.
- Reutilizar o mecanismo de autenticação e autorização existente.
- Preservar registros históricos.
- Evitar exclusões em cascata que violem regras de negócio.
- Evitar problemas de consultas N+1.
- Garantir consistência em operações transacionais.
- Não expor entidades de persistência diretamente na API caso isso contrarie a arquitetura adotada.

Reutilize o mecanismo de migrations ou evolução de schema existente, caso haja um.

Não crie um segundo banco, mecanismo paralelo de autenticação ou conjunto duplicado de entidades.

## 9. Frontend em React

Implemente as interfaces definitivas no módulo `ui-frontend`, respeitando as tecnologias, bibliotecas e convenções já adotadas pelo grupo.

Utilize React com TypeScript e mantenha essa linguagem.

Converta os protótipos disponibilizados em componentes funcionais integrados à API real.

Contemple:

- Listagens.
- Visualização de cursos.
- Gerenciamento de módulos.
- Gerenciamento de aulas.
- Gerenciamento de materiais.
- Formulários de criação e edição.
- Modais de confirmação.
- Mensagens de sucesso e erro.
- Estados de carregamento.
- Estados vazios.
- Validação de campos.
- Navegação entre curso, módulo e aula.
- Exibição condicional de ações conforme as permissões.
- Tratamento de exclusão, desativação e arquivamento.

Preserve, tanto quanto possível:

- Identidade visual do CESAR Edu.
- Paleta de cores.
- Tipografia.
- Menu lateral.
- Cards.
- Tabelas.
- Botões.
- Modais.
- Indicadores de situação.
- Organização e disposição dos elementos.

Não utilize mocks, arrays estáticos ou respostas simuladas na implementação definitiva dos fluxos que devem funcionar com o backend.

Não implemente funcionalidades fora do meu escopo apenas porque aparecem nos protótipos.

Quando uma tela compartilhar componentes relacionados a provas, comentários, trilhas, avaliações ou outras responsabilidades do grupo, preserve as integrações existentes e implemente somente o que for necessário para minhas funcionalidades.

## 10. BDD, Cucumber e TDD

A implementação deverá utilizar testes como parte do processo de desenvolvimento, e não apenas como uma etapa posterior.

### BDD

Crie ou complemente os arquivos `.feature` utilizando Gherkin, preferencialmente em português e respeitando a linguagem onipresente do projeto.

Cada uma das 16 regras de negócio deverá possuir cobertura por cenários apropriados.

Inclua cenários de sucesso e falha, considerando:

- Criação válida.
- Campos obrigatórios inválidos.
- Entidades relacionadas inexistentes.
- Professor sem permissão.
- Servidor sem acesso.
- Atualização válida.
- Exclusão permitida.
- Exclusão bloqueada.
- Arquivamento de cursos com histórico.
- Preservação de progresso de aulas.
- Gerenciamento de materiais com referências inválidas.
- Tentativas de acesso indevido.

### Cucumber

Automatize os cenários BDD com Cucumber.

Os testes devem exercitar o comportamento real da aplicação ou do domínio, conforme a estratégia adotada no projeto.

Não crie cenários que sempre passam, validações artificiais ou step definitions sem verificações relevantes.

### TDD

Quando aplicável, utilize o ciclo:

1. Red — criar um teste que inicialmente falha.
2. Green — implementar o comportamento mínimo necessário.
3. Refactor — melhorar o código preservando o comportamento.

Implemente testes unitários para regras de domínio e testes de integração para persistência, casos de uso e endpoints relevantes.

Utilize as ferramentas de teste já configuradas no projeto sempre que possível.

Garanta que as funcionalidades dos demais integrantes não sofram regressões.

## 11. Proteção do projeto compartilhado

Este projeto pertence a um grupo acadêmico. Minha implementação não deverá comprometer o trabalho dos demais integrantes.

Portanto:

- Verifique a branch atual e o estado do Git.
- Preserve alterações locais não commitadas.
- Não sobrescreva arquivos de outros integrantes.
- Não remova funcionalidades existentes.
- Não altere contratos públicos sem justificativa e avaliação de impacto.
- Não realize refatorações globais desnecessárias.
- Não altere a estrutura modular sem autorização.
- Não execute comandos destrutivos.
- Não utilize `git reset --hard` ou force push.
- Não publique commits, faça push ou merge sem minha autorização.
- Reutilize componentes, entidades, serviços e mecanismos compartilhados.

Quando uma funcionalidade depender de outra responsabilidade do grupo ainda não implementada, identifique a dependência e proponha o menor contrato de integração compatível com a arquitetura.

Não implemente integralmente a responsabilidade de outro integrante apenas para contornar uma dependência.

## 12. Processo obrigatório de execução

### Fase 0 — Diagnóstico

Antes de modificar qualquer arquivo:

- Leia integralmente os documentos de requisitos.
- Analise os três repositórios.
- Analise os arquivos `AGENTS.md` e `.agents/`.
- Inspecione os arquivos `pom.xml`.
- Identifique as versões das tecnologias.
- Mapeie as dependências entre módulos.
- Analise os modelos CML.
- Identifique funcionalidades já implementadas.
- Identifique entidades e abstrações reutilizáveis.
- Identifique padrões de projeto existentes.
- Analise a configuração do banco de dados.
- Analise a autenticação e autorização.
- Analise a estrutura de testes.
- Analise o frontend atual.
- Execute o build e os testes existentes, quando o ambiente permitir.
- Registre problemas preexistentes para não confundi-los com regressões da implementação.

Apresente um diagnóstico fundamentado em arquivos e classes reais.

Não invente classes, módulos ou comportamentos que não tenham sido encontrados.

### Fase 1 — Planejamento

Crie um documento chamado `plano_implementacao_gabriel.md`, preferencialmente na pasta `docs/`.

O documento deverá conter:

- Estado atual do projeto.
- Arquitetura identificada.
- Comparação com o projeto de referência do professor.
- Requisitos acadêmicos.
- Escopo individual.
- Dependências entre funcionalidades.
- Modelagem de domínio.
- Casos de uso.
- Estratégia de persistência.
- Contratos de API.
- Estratégia de frontend.
- Estratégia de testes.
- Padrões de projeto.
- Arquivos que deverão ser criados.
- Arquivos que deverão ser modificados.
- Riscos.
- Dependências de outros integrantes.
- Divergências encontradas.
- Critérios de aceite.
- Checklist de implementação.

Inclua caminhos reais dos arquivos existentes sempre que possível.

Apresente o plano para minha revisão antes de iniciar alterações no código.

### Fase 2 — Modelagem e documentação

Após a aprovação do plano:

- Ajuste a modelagem de domínio necessária.
- Atualize os artefatos CML pertinentes.
- Documente as regras de negócio.
- Complemente a linguagem onipresente.
- Complemente o mapa da história do usuário, quando necessário.
- Defina os cenários BDD.
- Defina os limites dos agregados.
- Defina os contratos dos casos de uso.
- Documente as decisões arquiteturais relevantes.

### Fase 3 — Implementação incremental

Implemente as funcionalidades na seguinte ordem, salvo se a análise de dependências justificar outra sequência:

1. Gerenciamento de Cursos.
2. Gerenciamento de Módulos.
3. Gerenciamento de Aulas.
4. Gerenciamento de Materiais de Estudo.

Para cada funcionalidade:

1. Defina os cenários e critérios de aceite.
2. Crie ou ajuste os testes.
3. Implemente os comportamentos de domínio.
4. Implemente os casos de uso.
5. Implemente a persistência.
6. Implemente os endpoints.
7. Integre a interface React.
8. Execute os testes.
9. Realize refatorações necessárias.
10. Atualize a documentação e o checklist.

Cada funcionalidade deverá estar integrada de ponta a ponta antes de ser considerada concluída.

Não deixe todos os testes ou todas as integrações de frontend para o final.

### Fase 4 — Validação final

Após a implementação das quatro funcionalidades:

- Execute o build completo do projeto.
- Execute todos os testes automatizados disponíveis.
- Execute os cenários Cucumber.
- Valide o build do frontend.
- Valide a comunicação entre React e backend.
- Valide a persistência no banco relacional.
- Verifique permissões e restrições.
- Verifique a preservação do histórico.
- Verifique a consistência entre código e modelos CML.
- Verifique a aplicação dos padrões de projeto.
- Revise as dependências entre módulos.
- Revise possíveis regressões.
- Compare a implementação com os requisitos acadêmicos.
- Compare as interfaces com os protótipos originais.

Não declare que uma validação foi concluída sem executá-la.

Caso não seja possível executar algum teste ou comando, informe a limitação, sua causa e o procedimento necessário para validá-lo.

## 13. Rastreabilidade dos requisitos

Crie uma matriz de rastreabilidade relacionando cada regra de negócio a:

- Identificador único, como F01-RN01.
- Descrição.
- Funcionalidade correspondente.
- Entidade ou agregado responsável.
- Caso de uso.
- Implementação de persistência.
- Endpoint.
- Tela ou componente React.
- Cenário BDD.
- Testes automatizados.
- Status de implementação.

Utilize os seguintes estados:

- PENDENTE.
- EM IMPLEMENTAÇÃO.
- IMPLEMENTADO.
- VALIDADO.
- BLOQUEADO.

Uma regra somente poderá receber o status VALIDADO quando houver evidência de que seu comportamento foi efetivamente testado.

Essa matriz deverá abranger todas as 16 regras de negócio.

## 14. Critérios de conclusão — Definition of Done

Uma funcionalidade somente será considerada concluída quando:

- Todas as suas regras de negócio estiverem implementadas.
- A arquitetura existente for respeitada.
- O domínio estiver corretamente modelado.
- A persistência estiver funcional.
- Os endpoints estiverem funcionais.
- A interface React estiver integrada.
- As permissões estiverem implementadas.
- Os cenários BDD estiverem automatizados.
- Os testes pertinentes tiverem sido executados com sucesso.
- A documentação estiver atualizada.
- A implementação não introduzir regressões conhecidas.
- Não existirem mocks substituindo comportamentos obrigatórios.
- Não existirem métodos vazios ou placeholders nos fluxos obrigatórios.
- As decisões técnicas estiverem justificadas.
- A matriz de rastreabilidade estiver atualizada.

Não considere uma funcionalidade concluída apenas porque seu CRUD funciona.

## 15. Documentação do uso de inteligência artificial

Como o professor exige a entrega das interações realizadas com inteligências artificiais, mantenha um registro transparente da utilização da IA durante o desenvolvimento.

Registre:

- Objetivo de cada interação.
- Solicitações realizadas.
- Decisões sugeridas.
- Alternativas discutidas.
- Código ou artefatos produzidos.
- Correções realizadas.
- Validações executadas.
- Decisões submetidas à aprovação humana.

Preserve também o histórico original das interações disponíveis para entrega ao professor.

Não invente interações, resultados de testes ou evidências.

O registro resumido deverá complementar, e não substituir, as interações originais quando estas forem exigidas.

## 16. Entregáveis finais

Ao término da implementação, deverão existir:

- Código-fonte das quatro funcionalidades.
- Backend integrado ao projeto existente.
- Frontend React integrado ao backend.
- Persistência relacional com mapeamento objeto-relacional.
- Modelos CML atualizados, quando necessário.
- Cenários BDD em Gherkin.
- Testes automatizados com Cucumber.
- Testes unitários e de integração pertinentes.
- Documentação dos padrões de projeto.
- Plano de implementação.
- Matriz de rastreabilidade.
- Checklist de requisitos acadêmicos.
- Registro das interações com IA.
- Instruções para executar e testar as funcionalidades.
- Relatório final das alterações realizadas.

O relatório final deverá informar quais arquivos foram criados ou modificados, quais requisitos foram atendidos, quais comandos foram executados, quais testes passaram ou falharam e quais limitações permanecem.

## 17. Diretrizes gerais de qualidade

Priorize:

- Simplicidade.
- Legibilidade.
- Manutenibilidade.
- SOLID.
- Clean Code.
- Clean Architecture.
- Domain-Driven Design.
- Linguagem onipresente.
- Reutilização.
- Segurança.
- Integridade de dados.
- Testabilidade.
- Consistência com o projeto existente.

Evite overengineering, abstrações especulativas, dependências desnecessárias e padrões de projeto aplicados apenas para aumentar a quantidade de classes.

Toda decisão arquitetural relevante deverá possuir justificativa técnica e acadêmica.

A implementação deve ser suficientemente clara para que eu consiga compreender, explicar e defender cada decisão perante o professor.

## 18. Instrução inicial

Comece exclusivamente pela Fase 0 e pela Fase 1.

Analise os documentos, o código existente, os protótipos e o projeto de referência do professor.

Produza um diagnóstico técnico e um plano de implementação detalhado, fundamentado na estrutura real do projeto.

Identifique antecipadamente as dependências, inconsistências, riscos e decisões que precisam ser discutidas.

Não comece a escrever o código das funcionalidades antes da minha aprovação do plano.

Após a aprovação, avance incrementalmente pelas demais fases até entregar as quatro funcionalidades completas, integradas, documentadas e validadas.
