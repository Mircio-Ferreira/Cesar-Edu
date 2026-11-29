# Cenários de teste — AMANDA-F1: Solicitação de acesso a outras trilhas de aprendizagem

**Responsável:** Amanda Luz Chaves
**Funcionalidade:** [AMANDA-F1](../funcionalidades.md)
**Plano:** [plano de implementação](../plano/plano-de-implementacao-amanda.md)
**Situação:** cenários automatizados com Cucumber em `SolicitacaoTrilhaStepDefinitions`, sobre o domínio da ERIC-F3.

## Onde fica o arquivo executável

O Cucumber só lê o arquivo `.feature` do módulo de domínio, então a versão que executa fica em:

`dominio-cesaredu/src/test/resources/features/solicitacao-trilha.feature`

Este documento reproduz o mesmo conteúdo para consulta. Ao alterar um cenário, altere o `.feature` e copie a mudança para cá.

## Rastreabilidade entre regras e cenários

| Regra | Cenários |
|---|---|
| RN1 — unicidade | pendente em outra trilha permite; rejeitada anteriormente permite. O bloqueio de pedido pendente e de matrícula ativa na mesma trilha é testado em `solicitacao-acesso-trilha.feature` (RN4 da ERIC-F3) |
| RN2 — justificativa | tamanhos 0, 9 e 501 recusados (esquema); 10 e 500 aceitos (esquema); só espaços; espaços nas extremidades não contam |
| RN3 — notificação | gestor da trilha notificado; gestor de outra trilha não; pedido recusado por justificativa inválida não notifica; pedido recusado por duplicidade não notifica |

## Pontos de atenção

- O modelo do Eric não tem "secretaria": a trilha tem um gestor, e é ele quem recebe a notificação. Por isso a especificação e os cenários falam em "gestor da trilha".
- A solicitação já rejeitada não impede um novo pedido, porque o serviço do Eric só bloqueia pedido pendente e matrícula ativa. O cenário confere esse comportamento.
- O contexto de teste é próprio (`ContextoSolicitacaoTrilha`), e não o `CadastroTrilhaCenario` do Eric: cada classe de passos dele cria o seu contexto, então os passos dele não enxergam o meu estado, e o contexto dele monta o serviço sem o publicador de eventos. O meu monta o serviço com o publicador e o `NotificadorDeGestor` reais, e por isso a RN3 é testada de ponta a ponta. As frases de contexto são distintas das dele, para os passos não colidirem.
- Não há cenário de trilha inexistente nem de usuário que não é servidor, porque esses casos já estão cobertos pelo serviço do Eric.

## Cenários (Gherkin)

```gherkin
# language: pt
Funcionalidade: Solicitar acesso a outras trilhas de aprendizagem
  Para estudar conteúdos de outras trilhas
  Como aluno
  Quero solicitar acesso a uma trilha justificando o pedido,
  respeitando a justificativa válida e a notificação ao gestor da trilha

  Contexto:
    Dado que a trilha "10" tem o gestor "gestor1"
    E que a trilha "20" tem o gestor "gestor2"
    E que sou o servidor "servidor1"

  # RN1 - o bloqueio de pedido pendente ou de matrícula ativa na mesma trilha é testado em
  # solicitacao-acesso-trilha.feature (RN4 da ERIC-F3); aqui ficam os casos que não bloqueiam.

  Cenário: RN1 - Solicitação pendente em outra trilha não impede o novo pedido
    Dado que já tenho uma solicitação pendente para a trilha "20"
    Quando eu solicito acesso à trilha "10" com a justificativa "Preciso aprender gestão de contratos"
    Então a solicitação é registrada como pendente para a trilha "10"

  Cenário: RN1 - Solicitação rejeitada anteriormente não impede o novo pedido
    Dado que tive uma solicitação rejeitada para a trilha "10"
    Quando eu solicito acesso à trilha "10" com a justificativa "Preciso aprender gestão de contratos"
    Então a solicitação é registrada como pendente para a trilha "10"

  # RN2 - justificativa obrigatória com 10 a 500 caracteres válidos

  Esquema do Cenário: RN2 - Justificativas com tamanho inválido são recusadas
    Quando eu tento solicitar acesso à trilha "10" com uma justificativa de <tamanho> caracteres válidos
    Então o pedido é recusado porque a justificativa deve ter entre 10 e 500 caracteres
    E nenhuma solicitação é registrada para a trilha "10"

    Exemplos:
      | tamanho |
      | 0       |
      | 9       |
      | 501     |

  Esquema do Cenário: RN2 - Justificativas com tamanho nos limites são aceitas
    Quando eu solicito acesso à trilha "10" com uma justificativa de <tamanho> caracteres válidos
    Então a solicitação é registrada como pendente para a trilha "10"

    Exemplos:
      | tamanho |
      | 10      |
      | 500     |

  Cenário: RN2 - Não é possível enviar justificativa somente com espaços
    Quando eu tento solicitar acesso à trilha "10" com a justificativa "              "
    Então o pedido é recusado porque a justificativa deve ter entre 10 e 500 caracteres

  Cenário: RN2 - Espaços nas extremidades não contam como caracteres válidos
    Quando eu tento solicitar acesso à trilha "10" com a justificativa "   curto   "
    Então o pedido é recusado porque a justificativa deve ter entre 10 e 500 caracteres

  # RN3 - notificação automática ao gestor da trilha

  Cenário: RN3 - O gestor da trilha é notificado ao registrar a solicitação
    Quando eu solicito acesso à trilha "10" com a justificativa "Preciso aprender gestão de contratos"
    Então o gestor "gestor1" recebe uma notificação sobre a solicitação do servidor "servidor1" para a trilha "10"

  Cenário: RN3 - O gestor de outra trilha não é notificado
    Quando eu solicito acesso à trilha "10" com a justificativa "Preciso aprender gestão de contratos"
    Então o gestor "gestor2" não recebe notificação

  Cenário: RN3 - Pedido recusado por justificativa inválida não notifica ninguém
    Quando eu tento solicitar acesso à trilha "10" com a justificativa "curta"
    Então o pedido é recusado porque a justificativa deve ter entre 10 e 500 caracteres
    E o gestor "gestor1" não recebe notificação

  Cenário: RN3 - Pedido recusado por duplicidade não gera nova notificação
    Dado que já tenho uma solicitação pendente para a trilha "10"
    Quando eu tento solicitar acesso à trilha "10" com a justificativa "Preciso aprender gestão de contratos"
    Então o pedido é recusado porque já existe solicitação pendente para a trilha
    E o gestor "gestor1" não recebe notificação
```
