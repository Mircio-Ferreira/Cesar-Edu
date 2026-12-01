# Funcionalidades — Gabriel Aniceto de Sousa Alencar Barros

**Perfil:** Gestor / Professor / Servidor
**Fonte:** `docs/Funcionalidades-Grupo02.md`

## GABRIEL-F1 — Gerenciamento de Cursos (Fácil)

**Descrição:** O gestor administra todos os cursos; o professor realiza o CRUD dos cursos pelos quais é responsável; o servidor consulta e visualiza os cursos disponíveis para seu acesso.

**Entidades:** Professor, Servidor, Curso

**Regras de negócio**

- **RN 1 — Criação de curso** *(Fácil)*: gestor ou professor criam o curso informando os campos obrigatórios; todo curso deve ter um professor responsável e o professor só pode atribuir o curso a si.
- **RN 2 — Consulta e visualização de cursos** *(Fácil)*: o professor consulta os próprios cursos; o servidor visualiza os cursos publicados aos quais tem permissão, com informações principais e estrutura.
- **RN 3 — Atualização de curso** *(Fácil)*: o gestor ou o professor responsável editam informações, status e demais dados.
- **RN 4 — Exclusão ou arquivamento de curso** *(Fácil)*: curso sem histórico pode ser excluído; com matrículas, progresso ou certificados deve ser arquivado.

## GABRIEL-F2 — Gerenciamento de Módulos (Fácil)

**Descrição:** O gestor administra todos os módulos; o professor realiza o CRUD dos módulos dos seus cursos; o servidor visualiza os módulos dos cursos aos quais tem acesso.

**Entidades:** Professor, Servidor, Curso, Módulo

**Regras de negócio**

- **RN 1 — Criação de módulo** *(Fácil)*: o gestor cria em qualquer curso e o professor somente em cursos pelos quais é responsável; todo módulo tem um curso associado.
- **RN 2 — Consulta e visualização de módulos** *(Fácil)*: o professor consulta e organiza; o servidor visualiza os módulos de cursos com permissão, respeitando a ordem definida.
- **RN 3 — Atualização de módulo** *(Fácil)*: o gestor ou o professor responsável editam título, descrição e posição do módulo no curso.
- **RN 4 — Exclusão de módulo** *(Fácil)*: módulo sem conteúdo pode ser excluído; com aulas, o sistema impede a exclusão ou exige tratamento dos registros relacionados.

## GABRIEL-F3 — Gerenciamento de Aulas (Fácil)

**Descrição:** O gestor administra todas as aulas; o professor realiza o CRUD das aulas dos módulos dos seus cursos; o servidor acessa e visualiza as aulas liberadas.

**Entidades:** Professor, Servidor, Curso, Módulo, Aula

**Regras de negócio**

- **RN 1 — Criação de aula** *(Fácil)*: toda aula pertence a um módulo existente; o gestor pode criá-la em qualquer curso e o professor deve ser responsável pelo curso do módulo.
- **RN 2 — Consulta e visualização de aulas** *(Fácil)*: o professor consulta as aulas do módulo; o servidor visualiza as aulas de cursos com acesso, seguindo a ordem do módulo.
- **RN 3 — Atualização de aula** *(Fácil)*: o gestor ou o professor responsável alteram título, descrição, duração, conteúdo e posição.
- **RN 4 — Exclusão de aula** *(Fácil)*: aula sem histórico de progresso pode ser excluída; havendo registros de servidores, preserva o histórico com exclusão lógica ou desativação.

## GABRIEL-F4 — Gerenciamento de Materiais de Estudo (Fácil)

**Descrição:** O gestor administra todos os materiais; o professor realiza o CRUD dos materiais associados às aulas dos seus cursos; o servidor acessa e visualiza os materiais dos cursos liberados para ele.

**Entidades:** Professor, Servidor, Curso, Módulo, Aula, Material

**Regras de negócio**

- **RN 1 — Criação de material** *(Fácil)*: o gestor cria em qualquer aula e o professor somente em aulas dos seus cursos; o material deve ter tipo e referência válida.
- **RN 2 — Consulta e visualização de materiais** *(Fácil)*: o professor consulta os materiais das suas aulas; o servidor visualiza ou baixa (quando permitido) os materiais dos cursos com acesso.
- **RN 3 — Atualização de material** *(Fácil)*: o gestor ou o professor responsável alteram título, descrição, tipo, arquivo ou link.
- **RN 4 — Exclusão de material** *(Fácil)*: o professor remove materiais das suas aulas; após a exclusão o conteúdo não é mais disponibilizado aos servidores.

*Protótipos de UI: o PDF do Gabriel inclui telas (Trilhas do servidor, Meus cursos, modais de novo/editar curso, arquivar curso, módulos, aulas, materiais e comentários).*

## Critérios de aceite implementados

Resumo dos critérios de aceite do código (agregados, endpoints e cenários Cucumber).

### F001 — Gerenciamento de cursos

- F01-RN01: gestor ou professor criam curso com título, descrição, situação e professor responsável; o professor só pode atribuir o curso a si.
- F01-RN02: professor consulta os próprios cursos; servidor consulta somente curso publicado para o qual possui matrícula ativa.
- F01-RN03: gestor ou professor responsável alteram o curso; o responsável não pode ser trocado.
- F01-RN04: remoção física ocorre sem histórico; com matrícula, progresso ou certificado, o curso muda para `ARQUIVADO`.

Agregado: `Curso`. Endpoint: `/backend/cursos`. Cenários: `features/curso.feature`.

### F002 — Gerenciamento de módulos

- F02-RN01: módulo pertence obrigatoriamente a um curso acessível ao gestor ou gerenciado pelo professor autenticado.
- F02-RN02: módulos são consultados por curso e posição; servidor herda a permissão do curso.
- F02-RN03: título, descrição e posição podem ser alterados; curso pai é imutável e posição não se repete.
- F02-RN04: módulo sem aula pode ser excluído; módulo com aula tem a exclusão bloqueada.

Agregado: `Modulo`. Endpoint: `/backend/modulos`. Cenários: `features/modulo.feature`.

### F003 — Gerenciamento de aulas

- F03-RN01: aula pertence a módulo existente de curso acessível ao gestor ou gerenciado pelo professor; nasce `ATIVA`.
- F03-RN02: aulas são consultadas por módulo e posição, herdando a autorização do curso.
- F03-RN03: título, descrição, duração, URL de conteúdo e posição podem ser alterados; módulo pai é imutável.
- F03-RN04: aula sem progresso é excluída; com progresso é preservada como `DESATIVADA`.

Agregado: `Aula`. Endpoint: `/backend/aulas`. Cenários: `features/aula.feature`.

### F004 — Gerenciamento de materiais

- F04-RN01: material pertence a aula acessível ao gestor ou gerenciada pelo professor; tipo e referência devem ser válidos.
- F04-RN02: consulta é feita por aula e herda a autorização completa da cadeia aula → módulo → curso.
- F04-RN03: gestor ou professor responsável alteram dados e referência; aula pai é imutável.
- F04-RN04: gestor ou professor responsável excluem o material, que deixa de ser disponibilizado.

Agregado: `Material`. Endpoint: `/backend/materiais`. Cenários: `features/material.feature`.
