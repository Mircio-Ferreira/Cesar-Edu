# Cenários de teste — AMANDA-F2: Progresso e consumo de aulas do curso

**Responsável:** Amanda Luz Chaves
**Funcionalidade:** [AMANDA-F2](../funcionalidades.md)
**Plano:** [plano de implementação](../plano/plano-de-implementacao-amanda.md)
**Situação:** cenários especificados. A automação com Cucumber (step definitions) ainda não foi feita.

## Onde fica o arquivo executável

O Cucumber só lê o arquivo `.feature` do módulo de domínio, então a versão que executa fica em:

`dominio-cesaredu/src/test/resources/features/progresso-aula.feature`

Este documento reproduz o mesmo conteúdo para consulta. Ao alterar um cenário, altere o `.feature` e copie a mudança para cá.

## Rastreabilidade entre regras e cenários

| Regra | Cenários |
|---|---|
| RN1 — matrícula ativa | com matrícula acessa; sem matrícula, matrícula inativa e registro de progresso sem matrícula recusados |
| RN2 — percentual | 25%; 75%; 100% conclui a matrícula; progresso de outro aluno não conta |
| RN3 — log e streak | primeiro log e sequência 1; segunda aula no mesmo dia; dia seguinte; pular um dia |

## Pontos de atenção

- Pular um dia reinicia a sequência em 1. A RN3 diz apenas "dias consecutivos".
- Não há cenário para concluir novamente uma aula já concluída, porque a especificação não diz o que acontece.
- O percentual é a fração de aulas concluídas sobre o total de aulas do curso.

## Cenários (Gherkin)

```gherkin
# language: pt
Funcionalidade: Acompanhar o progresso e o consumo de aulas do curso
  Para acompanhar minha evolução nos estudos
  Como aluno
  Quero concluir aulas de um curso em que estou matriculado,
  com atualização do percentual do curso e dos dias consecutivos de estudo

  Contexto:
    Dado que existe o curso "Licitações" com 4 aulas
    E que sou o aluno "aluno1"

  # RN1 - obrigatoriedade de matrícula ativa

  Cenário: RN1 - Aluno com matrícula ativa acessa uma aula
    Dado que possuo matrícula ativa no curso "Licitações"
    Quando eu acesso a primeira aula do curso "Licitações"
    Então o acesso é concedido

  Cenário: RN1 - Aluno sem matrícula não acessa uma aula
    Dado que não possuo matrícula no curso "Licitações"
    Quando eu tento acessar a primeira aula do curso "Licitações"
    Então a operação é rejeitada porque é necessária matrícula ativa no curso

  Cenário: RN1 - Aluno com matrícula inativa não acessa uma aula
    Dado que possuo matrícula inativa no curso "Licitações"
    Quando eu tento acessar a primeira aula do curso "Licitações"
    Então a operação é rejeitada porque é necessária matrícula ativa no curso

  Cenário: RN1 - Aluno sem matrícula ativa não registra progresso
    Dado que não possuo matrícula no curso "Licitações"
    Quando eu tento concluir a primeira aula do curso "Licitações"
    Então a operação é rejeitada porque é necessária matrícula ativa no curso
    E nenhum progresso é registrado

  # RN2 - atualização do progresso e recálculo do percentual

  Cenário: RN2 - Concluir uma aula atualiza o percentual do curso
    Dado que possuo matrícula ativa no curso "Licitações"
    Quando eu concluo a primeira aula do curso "Licitações"
    Então a aula fica com a situação "concluída"
    E o percentual de conclusão do curso é 25
    E a matrícula continua ativa

  Cenário: RN2 - Concluir mais uma aula recalcula o percentual
    Dado que possuo matrícula ativa no curso "Licitações"
    E que já concluí 2 aulas do curso "Licitações"
    Quando eu concluo a terceira aula do curso "Licitações"
    Então o percentual de conclusão do curso é 75
    E a matrícula continua ativa

  Cenário: RN2 - Concluir a última aula conclui a matrícula
    Dado que possuo matrícula ativa no curso "Licitações"
    E que já concluí 3 aulas do curso "Licitações"
    Quando eu concluo a quarta aula do curso "Licitações"
    Então o percentual de conclusão do curso é 100
    E a matrícula passa a "concluída"

  Cenário: RN2 - Aluno não registra progresso na aula de outro aluno
    Dado que possuo matrícula ativa no curso "Licitações"
    E que o aluno "aluno2" concluiu a primeira aula do curso "Licitações"
    Então o percentual de conclusão do curso para mim é 0

  # RN3 - log diário de estudo e contagem de dias consecutivos (streak)

  Cenário: RN3 - Primeira aula concluída do dia registra o log e inicia a sequência
    Dado que possuo matrícula ativa no curso "Licitações"
    E que não tenho log de estudo registrado
    Quando eu concluo a primeira aula do curso "Licitações" em "10/03/2026"
    Então existe um log de estudo em "10/03/2026"
    E a sequência de dias consecutivos é 1

  Cenário: RN3 - Segunda aula concluída no mesmo dia não duplica o log nem a sequência
    Dado que possuo matrícula ativa no curso "Licitações"
    E que concluí a primeira aula do curso "Licitações" em "10/03/2026"
    Quando eu concluo a segunda aula do curso "Licitações" em "10/03/2026"
    Então existe apenas um log de estudo em "10/03/2026"
    E a sequência de dias consecutivos é 1

  Cenário: RN3 - Estudar no dia seguinte incrementa a sequência
    Dado que possuo matrícula ativa no curso "Licitações"
    E que concluí a primeira aula do curso "Licitações" em "10/03/2026"
    Quando eu concluo a segunda aula do curso "Licitações" em "11/03/2026"
    Então existe um log de estudo em "11/03/2026"
    E a sequência de dias consecutivos é 2

  Cenário: RN3 - Pular um dia reinicia a sequência
    Dado que possuo matrícula ativa no curso "Licitações"
    E que concluí a primeira aula do curso "Licitações" em "10/03/2026"
    Quando eu concluo a segunda aula do curso "Licitações" em "12/03/2026"
    Então existe um log de estudo em "12/03/2026"
    E a sequência de dias consecutivos é 1
```
