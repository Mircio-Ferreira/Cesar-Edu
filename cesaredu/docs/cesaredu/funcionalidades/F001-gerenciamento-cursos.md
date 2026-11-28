# F001 — Gerenciamento de cursos

Responsável: Gabriel Aniceto de Sousa Alencar Barros.

## Critérios de aceite

- F01-RN01: professor ou administrador cria curso com título, descrição, situação e professor responsável; um professor comum só pode atribuir o curso a si.
- F01-RN02: professor consulta os próprios cursos; servidor consulta somente curso publicado para o qual possui matrícula ativa.
- F01-RN03: somente professor responsável ou administrador altera o curso; o responsável não pode ser trocado.
- F01-RN04: remoção física ocorre sem histórico; com matrícula, progresso ou certificado, o curso muda para `ARQUIVADO`.

Agregado: `Curso`. Endpoint: `/backend/cursos`. Cenários: `features/curso.feature`.
