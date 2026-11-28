# F004 — Gerenciamento de materiais

Responsável: Gabriel Aniceto de Sousa Alencar Barros.

## Critérios de aceite

- F04-RN01: material pertence a aula gerenciada pelo professor; tipo e referência devem ser válidos.
- F04-RN02: consulta é feita por aula e herda a autorização completa da cadeia aula → módulo → curso.
- F04-RN03: professor responsável altera dados e referência; aula pai é imutável.
- F04-RN04: professor responsável exclui o material, que deixa de ser disponibilizado.

Agregado: `Material`. Endpoint: `/backend/materiais`. Cenários: `features/material.feature`.
