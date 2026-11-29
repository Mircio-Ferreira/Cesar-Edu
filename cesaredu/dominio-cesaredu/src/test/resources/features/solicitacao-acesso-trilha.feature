# language: pt
Funcionalidade: Homologar solicitações de acesso a outras trilhas
  Para controlar o acesso interdisciplinar de servidores
  Como gestor responsável por uma trilha
  Quero analisar solicitações de acesso e registrar uma decisão definitiva

  Contexto:
    Dado que "gestor1" responde pela trilha "10"
    E que "gestor2" responde pela trilha "20"

  # RN1 - A fila contém somente solicitações pendentes das trilhas do gestor

  Cenário: RN1 - Gestor consulta somente solicitações pendentes das próprias trilhas
    Dado que o gestor responsável ativo "gestor1" está autenticado
    E que há solicitação "solicitacao1" do servidor "servidor1" para a trilha "10" pendente
    E que há solicitação "solicitacao2" do servidor "servidor2" para a trilha "10" aprovada
    E que há solicitação "solicitacao3" do servidor "servidor3" para a trilha "20" pendente
    Quando consulto a fila de solicitações pendentes
    Então a fila contém somente a solicitação "solicitacao1"

  Cenário: RN1 - Usuário sem papel de gestor não consulta a fila de homologação
    Dado que o servidor "servidor1" está autenticado
    Quando tento consultar a fila de solicitações pendentes
    Então a consulta é rejeitada por falta de autorização

  # RN2 - O indeferimento exige parecer com no mínimo dez caracteres

  Cenário: RN2 - Gestor rejeita solicitação com parecer válido
    Dado que o gestor responsável ativo "gestor1" está autenticado
    E que há solicitação "solicitacao1" do servidor "servidor1" para a trilha "10" pendente
    Quando rejeito a solicitação "solicitacao1" com parecer "Falta de vaga"
    Então a solicitação "solicitacao1" fica rejeitada com o parecer "Falta de vaga"
    E nenhuma matrícula é criada para a solicitação "solicitacao1"

  Cenário: RN2 - Parecer com menos de dez caracteres não rejeita solicitação
    Dado que o gestor responsável ativo "gestor1" está autenticado
    E que há solicitação "solicitacao1" do servidor "servidor1" para a trilha "10" pendente
    Quando tento rejeitar a solicitação "solicitacao1" com parecer "Sem vaga"
    Então a decisão é rejeitada por parecer inválido
    E a solicitação "solicitacao1" continua pendente

  # RN3 - A aprovação cria matrícula ativa para liberar acesso à trilha

  Cenário: RN3 - Gestor aprova solicitação e cria matrícula ativa
    Dado que o gestor responsável ativo "gestor1" está autenticado
    E que há solicitação "solicitacao1" do servidor "servidor1" para a trilha "10" pendente
    Quando aprovo a solicitação "solicitacao1"
    Então a solicitação "solicitacao1" fica aprovada
    E uma matrícula ativa é criada para o servidor "servidor1" na trilha "10"

  Cenário: RN3 - Gestor de outra trilha não aprova a solicitação
    Dado que o gestor responsável ativo "gestor2" está autenticado
    E que há solicitação "solicitacao1" do servidor "servidor1" para a trilha "10" pendente
    Quando tento aprovar a solicitação "solicitacao1"
    Então a decisão é rejeitada por falta de autorização
    E nenhuma matrícula é criada para a solicitação "solicitacao1"

  # RN4 - Decisões são definitivas e solicitações duplicadas são bloqueadas

  Cenário: RN4 - Servidor solicita acesso quando não há solicitação nem matrícula ativa
    Dado que o servidor "servidor1" está autenticado
    E que não existe solicitação nem matrícula ativa do servidor "servidor1" na trilha "10"
    Quando solicito acesso do servidor "servidor1" à trilha "10"
    Então uma solicitação pendente é criada para o servidor "servidor1" na trilha "10"

  Esquema do Cenário: RN4 - Solicitação duplicada é bloqueada enquanto há pendência ou matrícula ativa
    Dado que o servidor "servidor1" está autenticado
    E que o servidor "servidor1" já possui "<situacao>" para a trilha "10"
    Quando solicito acesso do servidor "servidor1" à trilha "10"
    Então a nova solicitação é rejeitada por duplicidade

    Exemplos:
      | situacao              |
      | solicitação pendente  |
      | matrícula ativa       |

  Esquema do Cenário: RN4 - Solicitação decidida não pode ser reaberta nem receber outra decisão
    Dado que o gestor responsável ativo "gestor1" está autenticado
    E que a solicitação "solicitacao1" do servidor "servidor1" para a trilha "10" está "<situacao>"
    Quando tento <decisao> a solicitação "solicitacao1"
    Então a decisão é rejeitada porque a solicitação já foi decidida
    E a solicitação "solicitacao1" continua "<situacao>"

    Exemplos:
      | situacao  | decisao |
      | aprovada  | rejeitar |
      | rejeitada | aprovar  |
