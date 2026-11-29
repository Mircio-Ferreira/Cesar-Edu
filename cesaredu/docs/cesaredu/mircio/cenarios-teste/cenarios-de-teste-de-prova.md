# Cenários de teste — MIRCIO-F1: Gestão de provas de avaliação do curso

**Responsável:** Mircio Ferreira dos Santos Neto
**Funcionalidade:** [MIRCIO-F1](../funcionalidades.md)
**Plano:** [plano de funcionalidade de prova](../plano/plano-de-funcionalidade-de-prova.md)
**Situação:** automatizados com Cucumber em `dominio-cesaredu/src/test/java/cesar/edu/cesaredu/dominio/cesaredu/prova/ProvaStepDefinitions.java`. Os 35 cenários (contando cada linha dos esquemas) passam.

## Onde fica o arquivo executável

O Cucumber só lê o arquivo `.feature` do módulo de domínio, então a versão que executa fica em:

`dominio-cesaredu/src/test/resources/features/prova.feature`

Este documento reproduz o mesmo conteúdo para consulta. Ao alterar um cenário, altere o `.feature` e copie a mudança para cá.

## Rastreabilidade entre regras e cenários

| Regra | Cenários |
|---|---|
| RN1 — estrutura mínima | incluir prova válida; sem questões; questão com 1 alternativa; questão sem correta; questão com 2 corretas |
| RN2 — nota de corte maior que 50 | notas 0, 40 e 50 recusadas (esquema); nota 51 aceita; nota 101 recusada |
| RN3 — revalidação na edição | alteração válida; sem questões; 1 alternativa; sem correta; nota 50; troca de curso recusada |
| RN4 — efeito não retroativo | tentativa antiga mantém a nota de corte aplicada e continua aprovada; tentativa nova usa a nota de corte nova |
| RN5 — uma prova por curso | segunda prova no mesmo curso recusada; prova em outro curso aceita; alterar a própria prova não conta como duplicidade |
| RN6 — somente o professor responsável | buscar e excluir a própria prova; incluir em curso alheio recusado; outro professor não busca, altera nem exclui; gestor e servidor não incluem, buscam, alteram nem excluem |

## Pontos de atenção

- Não há cenário de exclusão de prova com tentativas. O comportamento (arquivar ou bloquear) é uma decisão em aberto no plano.
- O limite superior de 100 para a nota de corte é decisão do plano, não da especificação original.
- O gestor é apenas negado: a RN6 diz que só o professor responsável mexe na prova.

## Cenários (Gherkin)

```gherkin
# language: pt
Funcionalidade: Gerenciar provas de avaliação do curso
  Para avaliar o aprendizado dos servidores em um curso
  Como professor responsável pelo curso
  Quero incluir, buscar, alterar e excluir a prova do curso,
  respeitando a estrutura das questões, a nota de corte, a unicidade por curso e a autoria

  Contexto:
    Dado que existe o curso de identificador "10" cujo professor responsável é "professor1"
    E que o curso "10" não possui prova

  # RN1 - estrutura mínima de questões e alternativas

  Cenário: RN1 - Incluir uma prova válida
    Dado que sou o professor "professor1"
    Quando eu incluo para o curso "10" uma prova com nota de corte 70 e 2 questões válidas
    Então a prova é incluída com sucesso
    E o curso "10" passa a possuir uma prova com nota de corte 70

  Cenário: RN1 - Não é possível incluir uma prova sem questões
    Dado que sou o professor "professor1"
    Quando eu tento incluir para o curso "10" uma prova com nota de corte 70 e sem questões
    Então a operação é rejeitada porque a prova deve possuir ao menos uma questão

  Cenário: RN1 - Não é possível incluir uma prova com questão de uma única alternativa
    Dado que sou o professor "professor1"
    Quando eu tento incluir para o curso "10" uma prova com nota de corte 70 e uma questão com 1 alternativa
    Então a operação é rejeitada porque cada questão deve possuir ao menos 2 alternativas

  Cenário: RN1 - Não é possível incluir uma prova com questão sem alternativa correta
    Dado que sou o professor "professor1"
    Quando eu tento incluir para o curso "10" uma prova com nota de corte 70 e uma questão com 3 alternativas e nenhuma correta
    Então a operação é rejeitada porque cada questão deve possuir exatamente uma alternativa correta

  Cenário: RN1 - Não é possível incluir uma prova com questão de duas alternativas corretas
    Dado que sou o professor "professor1"
    Quando eu tento incluir para o curso "10" uma prova com nota de corte 70 e uma questão com 3 alternativas e 2 corretas
    Então a operação é rejeitada porque cada questão deve possuir exatamente uma alternativa correta

  # RN2 - nota de corte maior que 50%

  Esquema do Cenário: RN2 - Não é possível incluir uma prova com nota de corte igual ou inferior a 50
    Dado que sou o professor "professor1"
    Quando eu tento incluir para o curso "10" uma prova com nota de corte <nota> e 1 questão válida
    Então a operação é rejeitada porque a nota de corte deve ser superior a 50

    Exemplos:
      | nota |
      | 0    |
      | 40   |
      | 50   |

  Cenário: RN2 - Incluir uma prova com nota de corte imediatamente acima de 50
    Dado que sou o professor "professor1"
    Quando eu incluo para o curso "10" uma prova com nota de corte 51 e 1 questão válida
    Então a prova é incluída com sucesso

  Cenário: RN2 - Não é possível incluir uma prova com nota de corte superior a 100
    Dado que sou o professor "professor1"
    Quando eu tento incluir para o curso "10" uma prova com nota de corte 101 e 1 questão válida
    Então a operação é rejeitada porque a nota de corte deve ser no máximo 100

  # RN3 - validação contínua na edição

  Cenário: RN3 - Alterar uma prova mantendo as regras de criação
    Dado que sou o professor "professor1"
    E que o curso "10" possui a prova "1" com nota de corte 70 e 2 questões válidas
    Quando eu altero a prova "1" para nota de corte 80 e 3 questões válidas
    Então a prova é alterada com sucesso
    E a prova "1" passa a ter nota de corte 80 e 3 questões

  Cenário: RN3 - Não é possível alterar uma prova deixando-a sem questões
    Dado que sou o professor "professor1"
    E que o curso "10" possui a prova "1" com nota de corte 70 e 2 questões válidas
    Quando eu tento alterar a prova "1" para nota de corte 70 e sem questões
    Então a operação é rejeitada porque a prova deve possuir ao menos uma questão
    E a prova "1" continua com nota de corte 70 e 2 questões

  Cenário: RN3 - Não é possível alterar uma prova deixando uma questão com uma única alternativa
    Dado que sou o professor "professor1"
    E que o curso "10" possui a prova "1" com nota de corte 70 e 2 questões válidas
    Quando eu tento alterar a prova "1" para nota de corte 70 e uma questão com 1 alternativa
    Então a operação é rejeitada porque cada questão deve possuir ao menos 2 alternativas

  Cenário: RN3 - Não é possível alterar uma prova deixando uma questão sem alternativa correta
    Dado que sou o professor "professor1"
    E que o curso "10" possui a prova "1" com nota de corte 70 e 2 questões válidas
    Quando eu tento alterar a prova "1" para nota de corte 70 e uma questão com 3 alternativas e nenhuma correta
    Então a operação é rejeitada porque cada questão deve possuir exatamente uma alternativa correta

  Cenário: RN3 - Não é possível alterar uma prova para nota de corte igual ou inferior a 50
    Dado que sou o professor "professor1"
    E que o curso "10" possui a prova "1" com nota de corte 70 e 2 questões válidas
    Quando eu tento alterar a prova "1" para nota de corte 50 e 2 questões válidas
    Então a operação é rejeitada porque a nota de corte deve ser superior a 50
    E a prova "1" continua com nota de corte 70 e 2 questões

  Cenário: RN3 - Não é possível alterar o curso ao qual a prova pertence
    Dado que sou o professor "professor1"
    E que o curso "10" possui a prova "1" com nota de corte 70 e 2 questões válidas
    E que existe o curso de identificador "20" cujo professor responsável é "professor1"
    Quando eu tento alterar a prova "1" para o curso "20"
    Então a operação é rejeitada porque o curso da prova não pode ser alterado

  # RN4 - efeito não retroativo da nota de corte

  Cenário: RN4 - Alterar a nota de corte não modifica a nota de corte aplicada às tentativas anteriores
    Dado que sou o professor "professor1"
    E que o curso "10" possui a prova "1" com nota de corte 60 e 2 questões válidas
    E que existe a tentativa "1" da prova "1" com nota 65 e nota de corte aplicada 60
    Quando eu altero a prova "1" para nota de corte 80 e 2 questões válidas
    Então a prova é alterada com sucesso
    E a tentativa "1" continua com nota de corte aplicada 60
    E a tentativa "1" continua aprovada

  Cenário: RN4 - A nota de corte nova vale para as tentativas futuras
    Dado que sou o professor "professor1"
    E que o curso "10" possui a prova "1" com nota de corte 60 e 2 questões válidas
    Quando eu altero a prova "1" para nota de corte 80 e 2 questões válidas
    E é registrada uma nova tentativa da prova "1" com nota 70
    Então a nova tentativa registra nota de corte aplicada 80
    E a nova tentativa é reprovada

  # RN5 - unicidade de prova por curso

  Cenário: RN5 - Não é possível incluir uma segunda prova para o mesmo curso
    Dado que sou o professor "professor1"
    E que o curso "10" possui a prova "1" com nota de corte 70 e 2 questões válidas
    Quando eu tento incluir para o curso "10" uma prova com nota de corte 75 e 1 questão válida
    Então a operação é rejeitada porque o curso "10" já possui prova

  Cenário: RN5 - É possível incluir prova em outro curso do mesmo professor
    Dado que sou o professor "professor1"
    E que o curso "10" possui a prova "1" com nota de corte 70 e 2 questões válidas
    E que existe o curso de identificador "20" cujo professor responsável é "professor1"
    E que o curso "20" não possui prova
    Quando eu incluo para o curso "20" uma prova com nota de corte 75 e 1 questão válida
    Então a prova é incluída com sucesso

  Cenário: RN5 - Alterar a própria prova não é considerado duplicidade
    Dado que sou o professor "professor1"
    E que o curso "10" possui a prova "1" com nota de corte 70 e 2 questões válidas
    Quando eu altero a prova "1" para nota de corte 75 e 2 questões válidas
    Então a prova é alterada com sucesso

  # RN6 - autoria restrita ao professor responsável pelo curso

  Cenário: RN6 - Buscar a própria prova
    Dado que sou o professor "professor1"
    E que o curso "10" possui a prova "1" com nota de corte 70 e 2 questões válidas
    Quando eu busco a prova "1"
    Então a prova é encontrada com nota de corte 70

  Cenário: RN6 - Excluir a própria prova
    Dado que sou o professor "professor1"
    E que o curso "10" possui a prova "1" com nota de corte 70 e 2 questões válidas
    Quando eu excluo a prova "1"
    Então a prova é excluída com sucesso
    E o curso "10" passa a não possuir prova

  Cenário: RN6 - Não é possível incluir prova em curso de outro professor
    Dado que sou o professor "professor2"
    Quando eu tento incluir para o curso "10" uma prova com nota de corte 70 e 1 questão válida
    Então a operação é rejeitada por falta de autorização

  Esquema do Cenário: RN6 - Outro professor não busca, altera nem exclui a prova
    Dado que sou o professor "professor2"
    E que o curso "10" possui a prova "1" com nota de corte 70 e 2 questões válidas
    Quando eu tento <operação> a prova "1"
    Então a operação é rejeitada por falta de autorização
    E a prova "1" continua com nota de corte 70 e 2 questões

    Exemplos:
      | operação |
      | buscar   |
      | alterar  |
      | excluir  |

  Esquema do Cenário: RN6 - Gestor e servidor não incluem, buscam, alteram nem excluem prova
    Dado que sou um <perfil>
    E que o curso "10" possui a prova "1" com nota de corte 70 e 2 questões válidas
    Quando eu tento <operação> a prova "1"
    Então a operação é rejeitada por falta de autorização

    Exemplos:
      | perfil   | operação |
      | gestor   | buscar   |
      | gestor   | alterar  |
      | gestor   | excluir  |
      | servidor | buscar   |
      | servidor | alterar  |
      | servidor | excluir  |

  Esquema do Cenário: RN6 - Gestor e servidor não incluem prova
    Dado que sou um <perfil>
    Quando eu tento incluir para o curso "10" uma prova com nota de corte 70 e 1 questão válida
    Então a operação é rejeitada por falta de autorização

    Exemplos:
      | perfil   |
      | gestor   |
      | servidor |
```
