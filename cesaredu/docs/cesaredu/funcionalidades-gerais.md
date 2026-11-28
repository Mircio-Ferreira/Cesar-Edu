# Funcionalidades gerais — CESAR EDU

Plataforma de Formação Contínua para Servidores Públicos (CESAR EDU / Conecta Recife).

**Instituição:** C.E.S.A.R School — Ciência da Computação (Turma A)
**Disciplina:** Projetos 5 / Engenharia de Requisitos de Software
**Equipe (Grupo 02):** Amanda Luz Chaves, Eric Gonçalves Albuquerque, Gabriel Aniceto de Sousa Alencar Barros, Mircio Ferreira dos Santos Neto

> Fonte: `docs/Funcionalidades-Grupo02.md`. Este arquivo é o resumo do grupo. O detalhamento de cada funcionalidade fica na pasta de cada integrante.

## Índice geral

| ID | Funcionalidade | Membro | Perfil | Complexidade |
|----|----------------|--------|--------|--------------|
| ERIC-F1 | Dashboard analítico de métricas, indicadores e filtros interativos do gestor | Eric | Gestor | Alta |
| ERIC-F2 | Cadastro de contas e vinculação fixo-irrevogável de professores da trilha | Eric | Gestor | Fácil |
| ERIC-F3 | Gestão e homologação de solicitações de acesso interdisciplinar a outras trilhas | Eric | Gestor | Fácil |
| AMANDA-F1 | Solicitação de acesso a outras trilhas de aprendizagem pelo aluno | Amanda | Aluno | Fácil |
| AMANDA-F2 | Progresso e consumo de aulas do curso pelo aluno | Amanda | Aluno | Média |
| AMANDA-F3 | Avaliação e feedback do curso pelo aluno | Amanda | Aluno | Fácil |
| GABRIEL-F1 | Gerenciamento de Cursos | Gabriel | Professor / Servidor | Fácil |
| GABRIEL-F2 | Gerenciamento de Módulos | Gabriel | Professor / Servidor | Fácil |
| GABRIEL-F3 | Gerenciamento de Aulas | Gabriel | Professor / Servidor | Fácil |
| GABRIEL-F4 | Gerenciamento de Materiais de Estudo | Gabriel | Professor / Servidor | Fácil |
| MIRCIO-F1 | Gestão de provas de avaliação do curso | Mircio | Professor | Média |
| MIRCIO-F2 | Gestão de comentários, dúvidas e respostas na aula | Mircio | Aluno / Professor | Fácil |
| MIRCIO-F3 | Gestão de avisos e notificações do gestor para alunos da trilha | Mircio | Gestor | Fácil |

> No repositório, as funcionalidades do Gabriel estão detalhadas em `funcionalidades/F001` a `F004`, com os critérios de aceite F01-RN01 a F04-RN04.

## Documentação por integrante

Cada pasta tem três arquivos: `funcionalidades.md` (descrição, entidades e regras de negócio), `padrao-projeto.md` e `cenarios-teste-bdd.md`.

| Integrante | Perfil | Funcionalidades | Padrões de projeto | Cenários BDD |
|---|---|---|---|---|
| Amanda Luz Chaves | Aluno | [funcionalidades](amanda/funcionalidades.md) | [padrão de projeto](amanda/padrao-projeto.md) | [cenários BDD](amanda/cenarios-teste-bdd.md) |
| Eric Gonçalves Albuquerque | Gestor | [funcionalidades](eric/funcionalidades.md) | [padrão de projeto](eric/padrao-projeto.md) | [cenários BDD](eric/cenarios-teste-bdd.md) |
| Gabriel Aniceto de Sousa Alencar Barros | Professor / Servidor | [funcionalidades](gabriel/funcionalidades.md) | [padrão de projeto](gabriel/padrao-projeto.md) | [cenários BDD](gabriel/cenarios-teste-bdd.md) |
| Mircio Ferreira dos Santos Neto | Professor, Aluno e Gestor | [funcionalidades](mircio/funcionalidades.md) | [padrão de projeto](mircio/padrao-projeto.md) | [cenários BDD](mircio/cenarios-teste-bdd.md) |

Outros documentos desta pasta:

- [Mapa de história do usuário](mapa-historia-do-usario.md)
- `context-map.cml` e `projeto.dbml`: modelos de projeto de software e de banco de dados.

## Situação dos artefatos

| Integrante | Código | Cenários BDD | Padrões de projeto |
|---|---|---|---|
| Gabriel | implementado | automatizados com Cucumber (16 cenários) | implementados: Strategy e Template Method, entre outros |
| Amanda | não encontrado no repositório | pendente | definido: Observer |
| Eric | não encontrado no repositório | pendente | definido: Proxy |
| Mircio | não encontrado no repositório | pendente | definido: Iterator |
