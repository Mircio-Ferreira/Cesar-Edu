# CESAR EDU — Funcionalidades de Gabriel

Fonte: `Funcionalidades-Gabriel (1).pdf` (20 páginas).

Este documento preserva as quatro funcionalidades, as 16 regras de negócio e suas consultas. Os protótipos são descritos em texto para leitura por agentes de IA; exemplos visuais não constituem requisitos adicionais.

**Decisão complementar do projeto:** o perfil `GESTOR` substitui o antigo perfil administrativo e pode gerenciar cursos, módulos, aulas e materiais de qualquer professor. O professor continua limitado aos cursos pelos quais é responsável.

## Funcionalidade 1 (Fácil) — Gerenciamento de Cursos

**Descrição:** Permite ao professor realizar o CRUD completo dos cursos pelos quais é responsável e permite ao servidor consultar e visualizar os cursos disponíveis para seu acesso.

**Entidades envolvidas:** Professor, Servidor, Curso

### Regras de negócio

#### RN 1 — Criação de curso

- **Descrição:** O professor pode criar um curso informando os campos obrigatórios. Todo curso deve possuir um professor responsável.
- **Consultas:** Validar professor; inserir curso; buscar curso criado.
- **Complexidade:** Fácil

#### RN 2 — Consulta e visualização de cursos

- **Descrição:** O professor pode consultar os próprios cursos e o servidor pode acessar e visualizar os cursos publicados aos quais possui permissão, incluindo suas informações principais e estrutura disponível.
- **Consultas:** Buscar curso por ID; listar cursos por professor; listar cursos publicados; verificar permissão do servidor para visualizar o curso.
- **Complexidade:** Fácil

#### RN 3 — Atualização de curso

- **Descrição:** Apenas o professor responsável poderá editar informações, status e demais dados do curso.
- **Consultas:** Buscar curso; verificar professor responsável; atualizar registro.
- **Complexidade:** Fácil

#### RN 4 — Exclusão ou arquivamento de curso

- **Descrição:** Curso sem histórico poderá ser excluído. Caso possua matrículas, progresso ou certificados vinculados, deverá ser arquivado em vez de removido permanentemente.
- **Consultas:** Buscar curso; verificar relacionamentos; excluir ou atualizar status para ARQUIVADO.
- **Complexidade:** Fácil

### Protótipos da interface com o usuário (descrição visual)

- Página 2 — visão do servidor: tela Trilhas, mural de avisos, progresso da trilha e cards dos cursos com professor, avaliação, situação e progresso.
- Página 3 — visão do professor: Meus cursos, tabela com curso, situação, alunos e ações Abrir curso, Editar e Arquivar; botão Novo curso. Situações ilustradas: Publicado, Rascunho e Arquivado.
- Páginas 4–5 — modais Novo curso e Editar curso: título, descrição, situação, Cancelar e Criar curso/Salvar. O formulário de criação indica que todo curso tem um professor responsável.
- Página 6 — modal Arquivar curso?: informa que cursos com matrículas, progresso ou certificados são arquivados para preservar o histórico; ações Cancelar e Arquivar curso.

## Funcionalidade 2 (Fácil) — Gerenciamento de Módulos

**Descrição:** Permite ao professor realizar o CRUD completo dos módulos que estruturam seus cursos e permite ao servidor visualizar os módulos dos cursos aos quais possui acesso.

**Entidades envolvidas:** Professor, Servidor, Curso, Módulo

### Regras de negócio

#### RN 1 — Criação de módulo

- **Descrição:** O professor pode criar módulos somente dentro de cursos pelos quais é responsável. Todo módulo deve possuir um curso associado.
- **Consultas:** Buscar curso; validar professor responsável; inserir módulo.
- **Complexidade:** Fácil

#### RN 2 — Consulta e visualização de módulos

- **Descrição:** O professor pode consultar e organizar os módulos do curso. O servidor pode acessar e visualizar os módulos do curso ao qual possui permissão, respeitando a ordem definida pelo professor.
- **Consultas:** Buscar módulo por ID; listar módulos por curso e ordem; verificar acesso do servidor ao curso antes de exibir os módulos.
- **Complexidade:** Fácil

#### RN 3 — Atualização de módulo

- **Descrição:** O professor poderá editar título, descrição e posição do módulo dentro do curso.
- **Consultas:** Buscar módulo; validar curso e professor; atualizar módulo.
- **Complexidade:** Fácil

#### RN 4 — Exclusão de módulo

- **Descrição:** Um módulo sem conteúdos relacionados poderá ser excluído diretamente. Caso possua aulas, o sistema deverá impedir a exclusão ou exigir tratamento dos registros relacionados.
- **Consultas:** Buscar módulo; verificar aulas vinculadas; excluir quando permitido.
- **Complexidade:** Fácil

### Protótipos da interface com o usuário (descrição visual)

- Página 8 — visão do servidor: detalhes do curso, progresso, ações Avaliar curso e Continuar de onde parou, módulos e aulas em ordem, situação de conclusão e ação Rever.
- Página 9 — visão do professor: detalhes do curso, indicadores de módulos, aulas, carga horária e alunos matriculados; lista ordenada de módulos com Editar, Excluir e Abrir módulo; botão Novo módulo. Há também uma seção de prova do curso.
- Página 10 — modal Novo módulo: título, descrição e aviso de ordem automática (próxima posição; o protótipo diz que a ordem não pode ser alterada depois da criação); Cancelar e Criar módulo.
- Página 11 — modal Editar módulo: título, descrição, Cancelar e Salvar.
- Página 12 — modal Não é possível excluir: informa que o módulo possui aulas e que elas devem ser retiradas antes da exclusão; botão Entendi.

## Funcionalidade 3 (Fácil) — Gerenciamento de Aulas

**Descrição:** Permite ao professor realizar o CRUD completo das aulas pertencentes aos módulos dos seus cursos e permite ao servidor acessar e visualizar as aulas liberadas.

**Entidades envolvidas:** Professor, Servidor, Curso, Módulo, Aula

### Regras de negócio

#### RN 1 — Criação de aula

- **Descrição:** Toda aula deve pertencer a um módulo existente, e o professor deve ser responsável pelo curso ao qual o módulo pertence.
- **Consultas:** Buscar módulo; buscar curso; validar professor; inserir aula.
- **Complexidade:** Fácil

#### RN 2 — Consulta e visualização de aulas

- **Descrição:** O professor pode consultar as aulas do módulo. O servidor pode acessar e visualizar as aulas dos cursos aos quais possui acesso, seguindo a organização e ordem definidas no módulo.
- **Consultas:** Buscar aula por ID; listar aulas por módulo e posição; verificar acesso do servidor ao curso antes de disponibilizar a aula.
- **Complexidade:** Fácil

#### RN 3 — Atualização de aula

- **Descrição:** O professor responsável poderá alterar título, descrição, duração, conteúdo e posição da aula.
- **Consultas:** Buscar aula; validar propriedade do curso; atualizar registro.
- **Complexidade:** Fácil

#### RN 4 — Exclusão de aula

- **Descrição:** Aula sem histórico de progresso poderá ser excluída. Caso existam registros de servidores que já realizaram a aula, deve-se preservar o histórico e utilizar exclusão lógica ou desativação.
- **Consultas:** Buscar aula; verificar progresso vinculado; excluir ou desativar.
- **Complexidade:** Fácil

### Protótipos da interface com o usuário (descrição visual)

- Página 14 — visão do professor: detalhes do módulo, lista numerada de aulas com duração e ações Editar, Excluir e Abrir aula; botões Módulos e Nova aula. Aviso de que a exclusão também remove materiais e comentários e é irreversível.
- Página 15 — modal Nova aula: título, descrição, duração em minutos, conteúdo (link do vídeo), aviso de ordem automática (próxima posição e não alterável depois da criação), Cancelar e Criar aula.
- Página 16 — modal Editar aula: título, descrição, duração em minutos, link do vídeo, Cancelar e Salvar.
- Página 17 — modal Excluir aula?: alerta sobre remoção definitiva de aula, materiais e comentários; Cancelar e Excluir aula.

## Funcionalidade 4 (Fácil) — Gerenciamento de Materiais de Estudo

**Descrição:** Permite ao professor realizar o CRUD completo de materiais associados às aulas e permite ao servidor acessar e visualizar os materiais dos cursos liberados para ele.

**Entidades envolvidas:** Professor, Servidor, Curso, Módulo, Aula, Material

### Regras de negócio

#### RN 1 — Criação de material

- **Descrição:** O professor poderá adicionar materiais somente às aulas pertencentes aos seus cursos. O material deve possuir tipo e referência válida.
- **Consultas:** Buscar aula; validar professor responsável; inserir material.
- **Complexidade:** Fácil

#### RN 2 — Consulta e visualização de materiais

- **Descrição:** O professor pode consultar os materiais cadastrados em suas aulas. O servidor pode acessar e visualizar ou baixar, quando permitido, os materiais vinculados às aulas dos cursos aos quais possui acesso.
- **Consultas:** Buscar material por ID; listar materiais por aula; verificar matrícula ou permissão do servidor antes de disponibilizar o material.
- **Complexidade:** Fácil

#### RN 3 — Atualização de material

- **Descrição:** O professor poderá alterar título, descrição, tipo, arquivo ou link do material, desde que seja responsável pelo curso.
- **Consultas:** Buscar material; verificar aula, curso e professor; atualizar registro.
- **Complexidade:** Fácil

#### RN 4 — Exclusão de material

- **Descrição:** O professor poderá remover materiais de suas aulas. Após a exclusão, o conteúdo não poderá mais ser disponibilizado aos servidores.
- **Consultas:** Buscar material; validar professor responsável; excluir registro e, quando necessário, remover arquivo do armazenamento.
- **Complexidade:** Fácil

### Protótipos da interface com o usuário (descrição visual)

- Página 19 — visão do professor: lista Materiais da aula com tipo, nome, tamanho ou indicação de link externo; ações Editar e Excluir. Formulário Adicionar material com tipo (exemplo: Arquivo PDF, DOC, PPT), título, descrição, arquivo ou link e botão Adicionar material. A tela também contém seção de comentários e dúvidas.
- Página 20 — detalhes da aula com vídeo, duração, posição, ações Editar aula e Excluir aula, abas Materiais e Comentários. Modal Excluir material?: informa que o conteúdo deixará de ser disponibilizado aos servidores; Cancelar e Excluir.

## Pontos de atenção para a IA (observações adicionais, não requisitos do PDF)

- As regras RN 3 de módulos e aulas permitem alterar posição, mas os protótipos de criação indicam ordem automática e não alterável após criação. A divergência precisa ser esclarecida antes da implementação.
- A RN 4 de aulas exige preservar o histórico quando há progresso; os protótipos de exclusão apresentam remoção definitiva. Não assumir que a remoção definitiva é permitida em todos os casos.
- Provas, avaliações, comentários, trilhas e avisos aparecem nos protótipos como contexto visual; não são funcionalidades adicionais especificadas neste documento.
- O PDF não define endpoints, esquema físico do banco, formato de IDs ou implementação de autorização. Não inventar esses contratos como se fossem requisitos originais.
