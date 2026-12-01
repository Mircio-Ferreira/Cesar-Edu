# Padrões de projeto — Mircio Ferreira dos Santos Neto

**Padrão adotado:** Iterator, para as três funcionalidades.
**Situação:** implementado nas três funcionalidades (`IteradorDeQuestoes`, `IteradorDeComentarios` e `IteradorDeAvisos`, em `dominio-cesaredu`).
**Funcionalidades:** MIRCIO-F1 (provas), MIRCIO-F2 (comentários e respostas) e MIRCIO-F3 (avisos do gestor).

## Iterator — percurso de coleções sem expor a estrutura

- Problema: as três funcionalidades percorrem coleções. A prova tem questões, e cada questão tem alternativas. Os comentários formam uma discussão, com um comentário pai e suas respostas (um único nível). O feed tem os avisos da trilha. Se cada serviço percorresse essas estruturas por conta própria, ele ficaria preso à forma como elas são guardadas.
- Participantes sugeridos:
  - Coleções: `Prova` (com `Questao`), `Discussao` (o comentário pai com as respostas) e `FeedDeAvisos`.
  - Iterador: a interface `Iterator` do Java, implementada por `IteradorDeQuestoes`, `IteradorDeComentarios` e `IteradorDeAvisos`.
  - Cliente: o código que usa um `for` sobre a coleção sem conhecer sua estrutura interna. Hoje são o próprio agregado (`Prova.gabarito()` e `Questao.indiceDaAlternativaCorreta()`), o serviço de comentário (exclusão em cascata), e os controladores de comentário (`GET {id}/discussao`) e de aviso (`GET feed`), que percorrem o que o serviço de domínio devolveu.
- Módulos previstos: `dominio-cesaredu` (os agregados expõem `Iterable`).
- Benefício: validação, exibição e exclusão usam o mesmo percurso, e trocar a estrutura interna não afeta os serviços.

## Uso em cada funcionalidade

| Funcionalidade | Iterador | O que percorre | Regras atendidas |
|---|---|---|---|
| MIRCIO-F1 | `IteradorDeQuestoes` | questões e suas alternativas | o gabarito da prova e a posição da alternativa correta. As regras RN01 e RN03 (mínimos de questões e alternativas, uma correta) ficam nos construtores de `Prova` e `Questao`; a correção da tentativa (RN08) percorre as questões por posição |
| MIRCIO-F2 | `IteradorDeComentarios` | o comentário pai e suas respostas (`Discussao`), por ordem de data | RN05 (exclusão em cascata) e o endpoint `GET {id}/discussao`. A tela de comentários monta a lista pela pesquisa, não por este endpoint |
| MIRCIO-F3 | `IteradorDeAvisos` | os avisos da trilha (`FeedDeAvisos`), do mais recente ao mais antigo | RN03 (`AvisoServico.feed` só monta o feed para o gestor responsável e para alunos com vínculo ativo) e a exibição do feed em ordem, com a sinalização de "editado" (RN04). O `AvisoControlador` percorre o feed para montar a resposta |

As regras de autoria e de conteúdo (F1 RN02, RN04 e RN06, F2 RN01, RN02, RN04 e RN06, F3 RN01, RN02, RN04 e RN05) ficam nos serviços de domínio e não dependem do Iterator.

## Por que não outros padrões

Strategy e Template Method já são usados pelo Gabriel. O Observer serviria para os avisos (F3), mas não para as provas nem para os comentários, e a Amanda já o usa. Proxy e Decorator não resolvem um problema concreto de percurso de coleções.
