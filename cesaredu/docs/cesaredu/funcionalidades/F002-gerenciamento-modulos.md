# F002 — Gerenciamento de módulos

Responsável: Gabriel Aniceto de Sousa Alencar Barros.

## Critérios de aceite

- F02-RN01: módulo pertence obrigatoriamente a um curso gerenciado pelo professor autenticado.
- F02-RN02: módulos são consultados por curso e posição; servidor herda a permissão do curso.
- F02-RN03: título, descrição e posição podem ser alterados; curso pai é imutável e posição não se repete.
- F02-RN04: módulo sem aula pode ser excluído; módulo com aula tem a exclusão bloqueada.

Agregado: `Modulo`. Endpoint: `/backend/modulos`. Cenários: `features/modulo.feature`.
