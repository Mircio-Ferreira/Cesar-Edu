# Cenários de teste — MIRCIO-F1 (RN7 a RN9): realização da prova pelo servidor

**Responsável:** Mircio Ferreira dos Santos Neto
**Funcionalidade:** [MIRCIO-F1](../funcionalidades.md), regras 7 a 9
**Plano:** [plano das telas do servidor](../plano/plano-das-telas-do-servidor.md)
**Situação:** especificados em Gherkin; a automação com Cucumber vem na etapa 5 do plano.

## Onde fica o arquivo executável

`dominio-cesaredu/src/test/resources/features/tentativa-prova.feature`. Este documento reproduz o mesmo conteúdo para consulta. Ao alterar um cenário, altere o `.feature` e copie a mudança para cá.

A regra nova de matrícula por trilha (AMANDA-F2 RN5) tem os cenários no `progresso-aula.feature`, com a marcação `RN5`.

## Rastreabilidade entre regras e cenários

| Regra | Cenários |
|---|---|
| RN7 — realização pelo servidor matriculado | matrícula ativa; matrícula concluída; numeração em sequência; tentativa de outro servidor não afeta a numeração; sem matrícula recusado; matrícula inativa recusada; curso sem prova recusado; professor e gestor recusados (esquema); leitura da prova sem gabarito; leitura sem matrícula recusada |
| RN8 — tentativa completa e correção | nota pela porcentagem de acertos; nota igual ao corte aprova; abaixo do corte reprova; nota zero; arredondamento para baixo; nota de corte vigente no envio; questão sem resposta recusada; respostas a mais recusadas; alternativa inexistente recusada |
| RN9 — revisão pelo próprio servidor | guarda a resposta marcada e a correta; revisão não muda com a edição da prova; o autor consulta; outro servidor não consulta; ninguém altera nem exclui (esquema) |

## Pontos de atenção

- A leitura da prova pelo servidor é uma operação própria, sem gabarito. O cenário da RN6 de `prova.feature` (servidor não busca prova) continua valendo para as operações do professor.
- O professor "troca o enunciado" por uma alteração da prova, que mantém a RN3 (nada muda na prova, só o texto).
- As tentativas anteriores à RN9 (registradas só com a nota) não têm revisão.

## Cenários

```gherkin
# language: pt
Funcionalidade: Realizar a prova do curso
  Para saber se fui aprovado no curso e rever o que errei
  Como servidor matriculado no curso
  Quero responder a prova do curso, ver minha nota e revisar cada questão,
  sem ter acesso ao gabarito antes de enviar

  Contexto:
    Dado que o curso "10" tem a prova com nota de corte 60 e 5 questões, todas com a alternativa 1 correta
    E que sou o servidor "servidor1" com matrícula ativa no curso "10"

  # RN7 - realização pelo servidor matriculado

  Cenário: RN7 - Realizar a prova com matrícula ativa
    Quando eu envio a prova do curso "10" marcando as alternativas "1,1,1,1,1"
    Então a tentativa é registrada com o número 1

  Cenário: RN7 - Realizar a prova com matrícula concluída
    Dado que minha matrícula no curso "10" está concluída
    Quando eu envio a prova do curso "10" marcando as alternativas "1,1,1,1,1"
    Então a tentativa é registrada com o número 1

  Cenário: RN7 - Realizar a prova várias vezes numera as tentativas em sequência
    Quando eu envio a prova do curso "10" marcando as alternativas "2,2,2,2,2"
    E eu envio a prova do curso "10" marcando as alternativas "1,1,1,1,1"
    Então a tentativa é registrada com o número 2
    E o curso "10" passa a ter 2 tentativas minhas

  Cenário: RN7 - Tentativa de outro servidor não altera a numeração das minhas
    Dado que o servidor "servidor2" tem matrícula ativa no curso "10" e já fez 3 tentativas
    Quando eu envio a prova do curso "10" marcando as alternativas "1,1,1,1,1"
    Então a tentativa é registrada com o número 1

  Cenário: RN7 - Não é possível realizar a prova sem matrícula no curso
    Dado que sou o servidor "servidor3" sem matrícula no curso "10"
    Quando eu tento enviar a prova do curso "10" marcando as alternativas "1,1,1,1,1"
    Então a operação é rejeitada porque a prova exige matrícula do servidor no curso

  Cenário: RN7 - Não é possível realizar a prova com matrícula inativa
    Dado que minha matrícula no curso "10" está inativa
    Quando eu tento enviar a prova do curso "10" marcando as alternativas "1,1,1,1,1"
    Então a operação é rejeitada porque a prova exige matrícula do servidor no curso

  Cenário: RN7 - Não é possível realizar a prova de um curso sem prova
    Dado que o curso "20" não tem prova e eu tenho matrícula ativa nele
    Quando eu tento enviar a prova do curso "20" marcando as alternativas "1"
    Então a operação é rejeitada porque o curso não possui prova

  Esquema do Cenário: RN7 - Professor e gestor não realizam a prova
    Dado que sou o usuário "<usuario>" com o perfil "<perfil>"
    Quando eu tento enviar a prova do curso "10" marcando as alternativas "1,1,1,1,1"
    Então a operação é rejeitada porque somente o servidor realiza a prova

    Exemplos:
      | usuario    | perfil    |
      | professor1 | professor |
      | gestor1    | gestor    |

  Cenário: RN7 - Servidor matriculado lê a prova sem o gabarito
    Quando eu abro a prova do curso "10" para responder
    Então a prova mostra 5 questões com 2 alternativas cada
    E a prova mostra que a próxima tentativa é a 1

  Cenário: RN7 - Servidor sem matrícula não lê a prova
    Dado que sou o servidor "servidor3" sem matrícula no curso "10"
    Quando eu tento abrir a prova do curso "10" para responder
    Então a operação é rejeitada porque a prova exige matrícula do servidor no curso

  # RN8 - tentativa completa e correção pelo sistema

  Cenário: RN8 - Nota é a porcentagem de acertos e aprova acima da nota de corte
    Quando eu envio a prova do curso "10" marcando as alternativas "1,1,1,1,2"
    Então a tentativa tem nota 80 e nota de corte aplicada 60
    E a tentativa é aprovada

  Cenário: RN8 - Nota igual à nota de corte aprova
    Quando eu envio a prova do curso "10" marcando as alternativas "1,1,1,2,2"
    Então a tentativa tem nota 60 e nota de corte aplicada 60
    E a tentativa é aprovada

  Cenário: RN8 - Nota abaixo da nota de corte reprova
    Quando eu envio a prova do curso "10" marcando as alternativas "1,1,2,2,2"
    Então a tentativa tem nota 40 e nota de corte aplicada 60
    E a tentativa é reprovada

  Cenário: RN8 - Prova sem nenhum acerto tem nota zero
    Quando eu envio a prova do curso "10" marcando as alternativas "2,2,2,2,2"
    Então a tentativa tem nota 0 e nota de corte aplicada 60
    E a tentativa é reprovada

  Cenário: RN8 - Nota é arredondada para baixo
    Dado que o curso "30" tem a prova com nota de corte 60 e 3 questões, todas com a alternativa 1 correta
    E que tenho matrícula ativa no curso "30"
    Quando eu envio a prova do curso "30" marcando as alternativas "1,2,2"
    Então a tentativa tem nota 33 e nota de corte aplicada 60

  Cenário: RN8 - A correção usa a nota de corte vigente no envio
    Dado que o professor altera a nota de corte da prova do curso "10" para 90
    Quando eu envio a prova do curso "10" marcando as alternativas "1,1,1,1,2"
    Então a tentativa tem nota 80 e nota de corte aplicada 90
    E a tentativa é reprovada

  Cenário: RN8 - Não é possível enviar com questão sem resposta
    Quando eu tento enviar a prova do curso "10" marcando as alternativas "1,1,1,1"
    Então a operação é rejeitada porque todas as questões devem ser respondidas
    E o curso "10" passa a ter 0 tentativas minhas

  Cenário: RN8 - Não é possível enviar mais respostas do que questões
    Quando eu tento enviar a prova do curso "10" marcando as alternativas "1,1,1,1,1,1"
    Então a operação é rejeitada porque todas as questões devem ser respondidas

  Cenário: RN8 - Não é possível marcar uma alternativa que não existe
    Quando eu tento enviar a prova do curso "10" marcando as alternativas "1,1,1,1,3"
    Então a operação é rejeitada porque a alternativa marcada não existe

  # RN9 - revisão da tentativa pelo próprio servidor

  Cenário: RN9 - A tentativa guarda a resposta marcada e a correta de cada questão
    Quando eu envio a prova do curso "10" marcando as alternativas "1,2,1,1,1"
    Então a revisão da tentativa 1 mostra que a questão 1 foi acertada
    E a revisão da tentativa 1 mostra que a questão 2 foi errada, com resposta marcada "Alternativa 2" e correta "Alternativa 1"

  Cenário: RN9 - A revisão não muda quando o professor edita a prova depois
    Quando eu envio a prova do curso "10" marcando as alternativas "1,2,1,1,1"
    E o professor troca o enunciado da questão 2 do curso "10" para "Enunciado novo"
    Então a revisão da tentativa 1 mostra o enunciado "Enunciado da questão 2" na questão 2

  Cenário: RN9 - O servidor revê a própria tentativa
    Quando eu envio a prova do curso "10" marcando as alternativas "1,1,1,1,1"
    Então posso consultar a tentativa 1 do curso "10"

  Cenário: RN9 - O servidor não revê a tentativa de outro servidor
    Dado que o servidor "servidor2" tem matrícula ativa no curso "10" e já fez 1 tentativas
    Quando eu tento consultar a tentativa de "servidor2" no curso "10"
    Então a operação é rejeitada porque somente o autor consulta a tentativa

  Esquema do Cenário: RN9 - Ninguém altera nem exclui uma tentativa
    Dado que eu já fiz 1 tentativas no curso "10"
    Quando eu tento <operacao> a tentativa 1
    Então a operação é rejeitada porque somente o autor consulta a tentativa

    Exemplos:
      | operacao |
      | alterar  |
      | excluir  |
```
