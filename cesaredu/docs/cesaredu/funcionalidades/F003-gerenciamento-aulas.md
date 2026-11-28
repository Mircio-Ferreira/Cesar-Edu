# F003 — Gerenciamento de aulas

Responsável: Gabriel Aniceto de Sousa Alencar Barros.

## Critérios de aceite

- F03-RN01: aula pertence a módulo existente de curso gerenciado pelo professor; nasce `ATIVA`.
- F03-RN02: aulas são consultadas por módulo e posição, herdando a autorização do curso.
- F03-RN03: título, descrição, duração, URL de conteúdo e posição podem ser alterados; módulo pai é imutável.
- F03-RN04: aula sem progresso é excluída; com progresso é preservada como `DESATIVADA`.

Agregado: `Aula`. Endpoint: `/backend/aulas`. Cenários: `features/aula.feature`.
