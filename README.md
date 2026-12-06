# CESAR EDU

**Plataforma de Formação Contínua para Servidores Públicos** (CESAR EDU / Conecta Recife).

Projeto desenvolvido em conjunto para a disciplina de **Requisitos de Software e Projetos 5** da **CESAR School**.

> Site do projeto: https://sites.google.com/cesar.school/cesaredu/in%C3%ADcio

## Equipe (Grupo 02)

- Amanda Luz Chaves
- Eric Gonçalves Albuquerque
- Gabriel Aniceto de Sousa Alencar Barros
- Mircio Ferreira dos Santos Neto

## Funcionalidades

| ID         | Funcionalidade                                                               | Perfil               | Complexidade |
| ---------- | ---------------------------------------------------------------------------- | -------------------- | ------------ |
| ERIC-F1    | Dashboard analítico de métricas, indicadores e filtros interativos         | Gestor               | Alta         |
| ERIC-F2    | Cadastro de contas e vinculação fixo-irrevogável de professores da trilha | Gestor               | Fácil       |
| ERIC-F3    | Gestão e homologação de solicitações de acesso interdisciplinar         | Gestor               | Fácil       |
| AMANDA-F1  | Solicitação de acesso a outras trilhas de aprendizagem                     | Aluno                | Fácil       |
| AMANDA-F2  | Progresso e consumo de aulas do curso                                        | Aluno                | Média       |
| AMANDA-F3  | Avaliação e feedback do curso                                              | Aluno                | Fácil       |
| GABRIEL-F1 | Gerenciamento de Cursos                                                      | Professor / Servidor | Fácil       |
| GABRIEL-F2 | Gerenciamento de Módulos                                                    | Professor / Servidor | Fácil       |
| GABRIEL-F3 | Gerenciamento de Aulas                                                       | Professor / Servidor | Fácil       |
| GABRIEL-F4 | Gerenciamento de Materiais de Estudo                                         | Professor / Servidor | Fácil       |
| MIRCIO-F1  | Gestão de provas de avaliação do curso                                    | Professor            | Média       |
| MIRCIO-F2  | Gestão de comentários, dúvidas e respostas na aula                        | Aluno / Professor    | Fácil       |
| MIRCIO-F3  | Gestão de avisos e notificações do gestor para alunos da trilha           | Gestor               | Fácil       |

O resumo geral está em [`cesaredu/docs/cesaredu/funcionalidades-gerais.md`](cesaredu/docs/cesaredu/funcionalidades-gerais.md).

## Engenharia de software

MDE, DDD (evitando modelo de domínio anêmico), CQRS, arquitetura limpa, SPI, BDD, programação defensiva, ORM e BFF.

## Tecnologias

- **Backend:** Java 25, Spring Boot 4.1.1, Maven
- **Frontend:** React 19.3.0, React Router 8.5.0, TanStack Query 5.104.0, React Hook Form 7.90.0, React Bootstrap 2.10.10, Bootstrap 5.3.8
- **Testes:** Cucumber 7.34.8, Mockito 5.23.0
- **Modelagem:** Context Mapper 6.12.0, DBML 10.1.1
- **Outros:** JSpecify 1.0, D5 1.0.0-SNAPSHOT

## Estrutura do repositório

```
Cesar-Edu/
└── cesaredu/                  # projeto Maven (cesar.edu:cesaredu-pai)
    ├── dominio-compartilhado/ # conceitos comuns a todos os subdomínios
    ├── dominio-cesaredu/      # entidades, objetos de valor, serviços e SPIs do subdomínio
    ├── aplicacao/             # serviços de aplicação e projeções
    ├── infraestrutura/        # implementações das SPIs
    ├── ui-backend/            # controladores REST (BFF)
    ├── ui-frontend/           # aplicação React
    └── docs/                  # documentação e modelos
```

## Documentação

- `docs/cesaredu/<integrante>/funcionalidades.md`: descrição, entidades e regras de negócio.
- `docs/cesaredu/<integrante>/padrao-projeto.md`: padrões de projeto.
- `docs/cesaredu/<integrante>/cenarios-teste-bdd.md`: cenários de teste BDD.
- `docs/cesaredu/context-map.cml`: modelo de projeto de software (Context Mapper).
- `docs/cesaredu/projeto.dbml`: modelo do banco de dados relacional (DBML).
- `docs/cesaredu/mapa-historia-do-usario.md`: mapa de histórias de usuário.
- `docs/uso-ia/`: registro do uso de IA por integrante.
- `docs/prototipo-telas`: protótipo de alta fidelidade (submódulo Git).

## Como clonar

O protótipo de telas é um submódulo Git:

```bash
git clone --recurse-submodules <url-do-repositorio>
# ou, se já clonou:
git submodule update --init --recursive
```

## Pré-requisitos

- JDK 25
- Maven 3.9 ou superior
- Node.js 22 e npm

## Comandos básicos

### Compilação

```bash
# Na pasta cesaredu: compila todos os módulos
mvn clean install

# Compilar sem rodar os testes
mvn clean install -DskipTests

# Build de produção do frontend (em cesaredu/ui-frontend/src/main/react)
npm run build
```

### Executar

```bash
# Backend (na pasta cesaredu): instala os módulos uma vez e sobe só o ui-backend
mvn clean install -DskipTests
mvn -pl ui-backend spring-boot:run

# Frontend (em cesaredu/ui-frontend/src/main/react)
npm install
npm run start
```

O banco H2 é criado automaticamente pelo Spring/JPA. Ao subir com `spring-boot:run`, o backend cria seis trilhas (`atendimento`, `processos`, `licitacoes`, `redacao`, `pessoas` e `tecnologia`) e, para cada uma, um gestor, um professor e um servidor, só quando `gestor-atendimento` ainda não existe; a chave `cesaredu.demonstracao.servidores.ativa=false` desliga isso. Também publica dois avisos do gestor em cada trilha. Cada trilha também ganha um curso completo do professor dela (dois módulos, quatro aulas com vídeo, materiais e uma prova de três questões). Para criar mais conteúdo, entre como o professor da trilha.

A aplicação só tem as contas das trilhas; as contas fixas `a`, `professor`, `servidor` e `u` existem apenas nos testes do `ui-backend` (chave `cesaredu.contas-fixas.ativa`). O usuário é o perfil, um hífen e o nome da trilha, e a senha é igual ao usuário:

| Perfil              | Usuário                  | Senha                     |
| ------------------- | ------------------------- | ------------------------- |
| Gestor da trilha    | `gestor-atendimento`    | `gestor-atendimento`    |
| Professor da trilha | `professor-atendimento` | `professor-atendimento` |
| Servidor da trilha  | `servidor-atendimento`  | `servidor-atendimento`  |

Troque o final do usuário pelo nome da trilha para entrar nas outras cinco. A lista completa está em [CONTAS-DE-SERVIDORES.md](CONTAS-DE-SERVIDORES.md). O gestor publica, edita e exclui os avisos da trilha em `/gestor/avisos`, e os servidores da trilha leem o feed em Avisos. Um servidor só vê e só se matricula nos cursos dos professores da trilha em que tem matrícula ativa; para ver outra trilha, ele pede acesso e o gestor aprova.

### Testes

```bash
# Backend (na pasta cesaredu)
mvn test                       # todos os módulos
mvn -pl ui-backend -am test    # backend e módulos dos quais depende

# Frontend (em cesaredu/ui-frontend/src/main/react)
npm test                       # executa uma vez
npm run test:watch             # modo observação
```

### Validação dos modelos

```bash
# Em cada pasta que contém context-map.cml
cm validate -i context-map.cml
```

## Contexto acadêmico

Projeto em grupo da disciplina **Requisitos de Software e Projetos 5**, do curso de Ciência da Computação da **CESAR School**. O escopo é um sistema web que armazena dados em um banco relacional, com funcionalidades completas (não apenas de leitura).
