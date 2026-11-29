# Padrões de projeto — Mircio Ferreira dos Santos Neto

**Padrão adotado:** Iterator, para as três funcionalidades.
**Situação:** definido no projeto, ainda não implementado. Os nomes de classes são sugestões.
**Funcionalidades:** MIRCIO-F1 (provas), MIRCIO-F2 (comentários e respostas) e MIRCIO-F3 (avisos do gestor).

## Iterator — percurso de coleções sem expor a estrutura

- Problema: as três funcionalidades percorrem coleções. A prova tem questões, e cada questão tem alternativas. Os comentários formam uma discussão, com um comentário pai e suas respostas (um único nível). O feed tem os avisos da trilha. Se cada serviço percorresse essas estruturas por conta própria, ele ficaria preso à forma como elas são guardadas.
- Participantes sugeridos:
  - Agregados (coleções): `Prova`, `Comentario` e `FeedDeAvisos`.
  - Iterador: a interface `Iterator` do Java, implementada por `IteradorDeQuestoes`, `IteradorDeComentarios` e `IteradorDeAvisos`.
  - Cliente: os serviços de domínio, que usam um `for` sobre o agregado sem conhecer sua estrutura interna.
- Módulos previstos: `dominio-cesaredu` (os agregados expõem `Iterable`).
- Benefício: validação, exibição e exclusão usam o mesmo percurso, e trocar a estrutura interna não afeta os serviços.

## Uso em cada funcionalidade

| Funcionalidade | Iterador | O que percorre | Regras atendidas |
|---|---|---|---|
| MIRCIO-F1 | `IteradorDeQuestoes` | questões e suas alternativas | RN01 e RN03 (mínimo de 1 questão, 2 alternativas por questão e exatamente 1 correta, na criação e na edição) |
| MIRCIO-F2 | `IteradorDeComentarios` | o comentário pai e suas respostas, por ordem de data | RN05 (exclusão em cascata) e a exibição ordenada da discussão, com o destaque do professor (RN03) |
| MIRCIO-F3 | `IteradorDeAvisos` | os avisos da trilha (`FeedDeAvisos`), do mais recente ao mais antigo | RN03 (o feed só é montado para o gestor responsável e para alunos com vínculo ativo) e a exibição do feed em ordem, com a sinalização de "editado" (RN04) |

As regras de autoria e de conteúdo (F1 RN02, RN04 e RN06, F2 RN01, RN02, RN04 e RN06, F3 RN01, RN02, RN04 e RN05) ficam nos serviços de domínio e não dependem do Iterator.

## Por que não outros padrões

Strategy e Template Method já são usados pelo Gabriel. O Observer serviria para os avisos (F3), mas não para as provas nem para os comentários, e a Amanda já o usa. Proxy e Decorator não resolvem um problema concreto de percurso de coleções.
