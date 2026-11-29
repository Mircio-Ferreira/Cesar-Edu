# language: pt
Funcionalidade: Solicitar acesso a outras trilhas de aprendizagem
  Para estudar conteúdos de outras trilhas
  Como aluno
  Quero solicitar acesso a uma trilha justificando o pedido,
  respeitando a justificativa válida e a notificação ao gestor da trilha

  Contexto:
    Dado que "gestor1" responde pela trilha "10"
    E que "gestor2" responde pela trilha "20"
    E que o servidor "servidor1" está autenticado
    E que não existe solicitação nem matrícula ativa do servidor "servidor1" na trilha "10"

  # RN1 - o bloqueio de pedido pendente ou de matrícula ativa na mesma trilha é testado em
  # solicitacao-acesso-trilha.feature (RN4 da ERIC-F3); aqui ficam os casos que não bloqueiam.

  Cenário: RN1 - Solicitação pendente em outra trilha não impede o novo pedido
    Dado que o servidor "servidor1" já possui "solicitação pendente" para a trilha "20"
    Quando eu solicito acesso à trilha "10" com a justificativa "Preciso aprender gestão de contratos"
    Então a solicitação é registrada como pendente para a trilha "10"

  Cenário: RN1 - Solicitação rejeitada anteriormente não impede o novo pedido
    Dado que a solicitação "antiga" do servidor "servidor1" para a trilha "10" está "rejeitada"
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
    Dado que o servidor "servidor1" já possui "solicitação pendente" para a trilha "10"
    Quando eu tento solicitar acesso à trilha "10" com a justificativa "Preciso aprender gestão de contratos"
    Então o pedido é recusado porque já existe solicitação pendente para a trilha
    E o gestor "gestor1" não recebe notificação
