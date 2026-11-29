# Cenários de teste — AMANDA-F1: Solicitação de acesso a outras trilhas de aprendizagem

**Responsável:** Amanda Luz Chaves
**Funcionalidade:** [AMANDA-F1](../funcionalidades.md)
**Plano:** [plano de implementação](../plano/plano-de-implementacao-amanda.md)
**Situação:** cenários especificados. A automação com Cucumber (step definitions) ainda não foi feita.

## Onde fica o arquivo executável

O Cucumber só lê o arquivo `.feature` do módulo de domínio, então a versão que executa fica em:

`dominio-cesaredu/src/test/resources/features/solicitacao-trilha.feature`

Este documento reproduz o mesmo conteúdo para consulta. Ao alterar um cenário, altere o `.feature` e copie a mudança para cá.

## Rastreabilidade entre regras e cenários

| Regra | Cenários |
|---|---|
| RN1 — unicidade | solicitar sem anterior; pendente recusa; vínculo ativo recusa; pendente em outra trilha permite; recusada anteriormente permite |
| RN2 — justificativa | tamanhos 0, 9 e 501 recusados (esquema); 10 e 500 aceitos (esquema); só espaços; espaços nas extremidades não contam |
| RN3 — notificação | gestor da secretaria notificado; gestor de outra secretaria não; solicitação rejeitada não notifica |

## Pontos de atenção

- Solicitação recusada anteriormente não impede nova solicitação. A RN1 só bloqueia solicitação pendente ou vínculo ativo.
- Os espaços nas extremidades da justificativa não contam como caracteres válidos.

## Cenários (Gherkin)

```gherkin
# language: pt
Funcionalidade: Solicitar acesso a outras trilhas de aprendizagem
  Para estudar conteúdos de outras secretarias
  Como aluno
  Quero solicitar acesso a uma trilha justificando o pedido,
  respeitando a unicidade da solicitação, a justificativa válida e a notificação ao gestor

  Contexto:
    Dado que existe a trilha "Gestão Pública" da secretaria "Planejamento"
    E que o gestor "gestor1" é responsável pela secretaria "Planejamento"
    E que sou o aluno "aluno1"
    E que não possuo solicitação nem vínculo com a trilha "Gestão Pública"

  # RN1 - unicidade de solicitação pendente ou aprovada

  Cenário: RN1 - Solicitar acesso a uma trilha sem solicitação anterior
    Quando eu solicito acesso à trilha "Gestão Pública" com a justificativa "Preciso aprender gestão de contratos"
    Então a solicitação é registrada com sucesso
    E a solicitação fica com a situação "pendente"

  Cenário: RN1 - Não é possível solicitar acesso havendo solicitação pendente
    Dado que já tenho uma solicitação pendente para a trilha "Gestão Pública"
    Quando eu tento solicitar acesso à trilha "Gestão Pública" com a justificativa "Preciso aprender gestão de contratos"
    Então a operação é rejeitada porque já existe solicitação pendente para a trilha

  Cenário: RN1 - Não é possível solicitar acesso havendo vínculo ativo na trilha
    Dado que possuo vínculo ativo com a trilha "Gestão Pública"
    Quando eu tento solicitar acesso à trilha "Gestão Pública" com a justificativa "Preciso aprender gestão de contratos"
    Então a operação é rejeitada porque já existe vínculo ativo com a trilha

  Cenário: RN1 - Solicitação pendente em outra trilha não impede a nova solicitação
    Dado que existe a trilha "Orçamento" da secretaria "Planejamento"
    E que já tenho uma solicitação pendente para a trilha "Orçamento"
    Quando eu solicito acesso à trilha "Gestão Pública" com a justificativa "Preciso aprender gestão de contratos"
    Então a solicitação é registrada com sucesso

  Cenário: RN1 - Solicitação recusada anteriormente não impede nova solicitação
    Dado que tive uma solicitação recusada para a trilha "Gestão Pública"
    Quando eu solicito acesso à trilha "Gestão Pública" com a justificativa "Preciso aprender gestão de contratos"
    Então a solicitação é registrada com sucesso

  # RN2 - justificativa obrigatória com 10 a 500 caracteres válidos

  Esquema do Cenário: RN2 - Justificativas com tamanho inválido são recusadas
    Quando eu tento solicitar acesso à trilha "Gestão Pública" com uma justificativa de <tamanho> caracteres válidos
    Então a operação é rejeitada porque a justificativa deve ter entre 10 e 500 caracteres

    Exemplos:
      | tamanho |
      | 0       |
      | 9       |
      | 501     |

  Esquema do Cenário: RN2 - Justificativas com tamanho nos limites são aceitas
    Quando eu solicito acesso à trilha "Gestão Pública" com uma justificativa de <tamanho> caracteres válidos
    Então a solicitação é registrada com sucesso

    Exemplos:
      | tamanho |
      | 10      |
      | 500     |

  Cenário: RN2 - Não é possível enviar justificativa somente com espaços
    Quando eu tento solicitar acesso à trilha "Gestão Pública" com a justificativa "              "
    Então a operação é rejeitada porque a justificativa deve ter entre 10 e 500 caracteres

  Cenário: RN2 - Espaços nas extremidades não contam como caracteres válidos
    Quando eu tento solicitar acesso à trilha "Gestão Pública" com a justificativa "   curto   "
    Então a operação é rejeitada porque a justificativa deve ter entre 10 e 500 caracteres

  # RN3 - notificação automática ao gestor da trilha

  Cenário: RN3 - Gestor da secretaria da trilha é notificado ao registrar a solicitação
    Quando eu solicito acesso à trilha "Gestão Pública" com a justificativa "Preciso aprender gestão de contratos"
    Então o gestor "gestor1" recebe uma notificação sobre a solicitação do aluno "aluno1" para a trilha "Gestão Pública"

  Cenário: RN3 - Gestor de outra secretaria não é notificado
    Dado que o gestor "gestor2" é responsável pela secretaria "Saúde"
    Quando eu solicito acesso à trilha "Gestão Pública" com a justificativa "Preciso aprender gestão de contratos"
    Então o gestor "gestor2" não recebe notificação

  Cenário: RN3 - Nenhuma notificação é emitida quando a solicitação é rejeitada
    Quando eu tento solicitar acesso à trilha "Gestão Pública" com a justificativa "curta"
    Então a operação é rejeitada porque a justificativa deve ter entre 10 e 500 caracteres
    E o gestor "gestor1" não recebe notificação
```
