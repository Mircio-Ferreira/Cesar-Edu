# Matriz de rastreabilidade — funcionalidades de Gabriel

Implementação comum: serviços em `dominio-cesaredu`, projeções/casos de uso em `aplicacao`, adaptadores JPA em `infraestrutura`, controladores em `ui-backend` e tela `Conteudo.tsx`. Cada linha foi exercitada por um cenário Cucumber; por isso o estado é `VALIDADO`.

| ID | Regra | Agregado/caso de uso | Persistência | Endpoint | Tela | Cenário/teste | Estado |
|---|---|---|---|---|---|---|---|
| F01-RN01 | Criar curso com responsável | Curso/incluir | CursoRepositorio | POST `/backend/cursos/incluir` | Formulário Curso | curso.feature RN01 | VALIDADO |
| F01-RN02 | Consultar conforme perfil e acesso | Curso/pesquisar-buscar | CursoAplicacaoRepositorio | GET `/backend/cursos/pesquisa` | Painel Cursos | curso.feature RN02 | VALIDADO |
| F01-RN03 | Alterar como responsável ou gestor | Curso/alterar | CursoRepositorio | POST `/backend/cursos/{id}/alterar` | Editar Curso | curso.feature RN03 + cenário do gestor | VALIDADO |
| F01-RN04 | Excluir ou arquivar | Curso/remover | CursoRepositorio + MatriculaCursoJpa | POST `/backend/cursos/{id}/remover` | Excluir Curso | curso.feature RN04 | VALIDADO |
| F02-RN01 | Criar em curso próprio | Modulo/incluir | ModuloRepositorio | POST `/backend/modulos/incluir` | Formulário Módulo | modulo.feature RN01 | VALIDADO |
| F02-RN02 | Consultar por curso e posição | Modulo/pesquisar-buscar | ModuloAplicacaoRepositorio | GET `/backend/modulos/pesquisa` | Painel Módulos | modulo.feature RN02 | VALIDADO |
| F02-RN03 | Alterar dados e posição | Modulo/alterar | ModuloRepositorio | POST `/backend/modulos/{id}/alterar` | Editar Módulo | modulo.feature RN03 | VALIDADO |
| F02-RN04 | Bloquear exclusão com aulas | Modulo/excluir | ModuloRepositorio | POST `/backend/modulos/{id}/excluir` | Excluir Módulo | modulo.feature RN04 | VALIDADO |
| F03-RN01 | Criar em módulo válido | Aula/incluir | AulaRepositorio | POST `/backend/aulas/incluir` | Formulário Aula | aula.feature RN01 | VALIDADO |
| F03-RN02 | Consultar por módulo e permissão | Aula/pesquisar-buscar | AulaAplicacaoRepositorio | GET `/backend/aulas/pesquisa` | Painel Aulas | aula.feature RN02 | VALIDADO |
| F03-RN03 | Alterar dados e posição | Aula/alterar | AulaRepositorio | POST `/backend/aulas/{id}/alterar` | Editar Aula | aula.feature RN03 | VALIDADO |
| F03-RN04 | Excluir ou desativar por progresso | Aula/remover | AulaRepositorio + ProgressoAulaJpa | POST `/backend/aulas/{id}/remover` | Excluir Aula | aula.feature RN04 | VALIDADO |
| F04-RN01 | Criar com tipo/referência válida | Material/incluir | MaterialRepositorio | POST `/backend/materiais/incluir` | Formulário Material | material.feature RN01 | VALIDADO |
| F04-RN02 | Consultar material autorizado | Material/pesquisar-buscar | MaterialAplicacaoRepositorio | GET `/backend/materiais/pesquisa` | Painel Materiais | material.feature RN02 | VALIDADO |
| F04-RN03 | Alterar material próprio | Material/alterar | MaterialRepositorio | POST `/backend/materiais/{id}/alterar` | Editar Material | material.feature RN03 | VALIDADO |
| F04-RN04 | Excluir material próprio | Material/excluir | MaterialRepositorio | POST `/backend/materiais/{id}/excluir` | Excluir Material | material.feature RN04 | VALIDADO |
