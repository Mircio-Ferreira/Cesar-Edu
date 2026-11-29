# language: pt
Funcionalidade: Cadastrar servidores em uma trilha
  Para conceder acesso inicial aos cursos de uma trilha
  Como gestor responsável por uma trilha
  Quero criar a conta de um servidor e matriculá-lo na minha trilha

  Contexto:
    Dado que a trilha "10" é gerenciada por "gestor1"
    E que a trilha "20" é gerenciada por "gestor2"

  # RN1 e RN5 - cadastro permitido ao gestor ativo na própria trilha

  Cenário: RN1/RN5 - Gestor ativo cadastra servidor e cria matrícula ativa na própria trilha
    Dado que o gestor ativo "gestor1" está autenticado
    E que nenhum servidor está cadastrado com CPF "44444444444" nem e-mail "servidor@exemplo.org"
    Quando cadastro o servidor "Servidor Um" com CPF "44444444444" e e-mail "servidor@exemplo.org" na trilha "10"
    Então a conta do servidor é criada com credencial provisória
    E uma matrícula ativa do servidor na trilha "10" é criada

  Esquema do Cenário: RN1/RN5 - Gestor inativo ou de outra trilha não cria conta nem matrícula
    Dado que o gestor "<situacao>" "<gestor>" está autenticado
    Quando tento cadastrar o servidor "Servidor Um" com CPF "44444444444" e e-mail "servidor@exemplo.org" na trilha "10"
    Então o cadastro é rejeitado por falta de autorização
    E nenhuma conta ou matrícula de servidor é criada

    Exemplos:
      | situacao | gestor  |
      | inativo  | gestor1 |
      | ativo    | gestor2 |

  # RN2 - CPF e e-mail são únicos entre todos os perfis

  Esquema do Cenário: RN2/RN5 - Identidade já cadastrada impede conta e matrícula duplicadas
    Dado que o gestor ativo "gestor1" está autenticado
    E que já existe conta com perfil "<perfil>" e campo "<campo>" "<valor>"
    Quando tento cadastrar um servidor com CPF "55555555555" e e-mail "duplicado@exemplo.org" na trilha "10"
    Então o cadastro é rejeitado por duplicidade de "<campo>"
    E nenhuma matrícula de servidor é criada

    Exemplos:
      | perfil     | campo  | valor                 |
      | professor  | CPF    | 55555555555           |
      | servidor   | e-mail | duplicado@exemplo.org |
      | gestor     | CPF    | 55555555555           |

  # RN3 - credencial provisória deve ser trocada no primeiro acesso

  Cenário: RN3 - Servidor troca credencial provisória no primeiro acesso
    Dado que a conta do servidor "servidor1" foi criada com credencial provisória
    Quando o servidor entra pela primeira vez e define uma nova credencial
    Então a credencial provisória do servidor deixa de ser válida
    E a navegação do servidor é liberada

  Cenário: RN3 - Servidor não navega antes de trocar a credencial provisória
    Dado que a conta do servidor "servidor1" foi criada com credencial provisória
    Quando o servidor tenta navegar sem definir uma nova credencial
    Então a navegação do servidor é bloqueada
    E a conta do servidor continua marcada para troca obrigatória de credencial

  # RN5 - a matrícula é ativa ao ser criada e o gestor pode somente desativá-la

  Cenário: RN5 - Matrícula criada pelo gestor é ativa sem depender de solicitação interdisciplinar
    Dado que o gestor ativo "gestor1" está autenticado
    E que o servidor "servidor2" ainda não possui matrícula na trilha "10"
    Quando cadastro o servidor "Servidor Dois" com CPF "66666666666" e e-mail "servidor2@exemplo.org" na trilha "10"
    Então uma matrícula ativa do servidor na trilha "10" é criada

  Cenário: RN5 - Servidor já cadastrado não recebe matrícula duplicada pelo recadastro
    Dado que o gestor ativo "gestor1" está autenticado
    E que o servidor "servidor3" tem conta com CPF "77777777777" e e-mail "servidor3@exemplo.org" e matrícula ativa na trilha "10"
    Quando tento cadastrar um servidor com CPF "77777777777" e e-mail "servidor3@exemplo.org" na trilha "10"
    Então o cadastro é rejeitado por identidade duplicada
    E o servidor "servidor3" continua com apenas uma matrícula ativa na trilha "10"

  Cenário: RN5 - Gestor desativa matrícula ativa sem excluir o histórico
    Dado que o gestor ativo "gestor1" está autenticado
    E que o servidor "servidor3" tem conta com CPF "77777777777" e e-mail "servidor3@exemplo.org" e matrícula ativa na trilha "10"
    Quando o gestor desativa a matrícula "matricula1"
    Então a matrícula "matricula1" fica inativa
    E a matrícula "matricula1" continua registrada

  Cenário: RN5 - Gestor não pode reativar uma matrícula desativada
    Dado que o gestor ativo "gestor1" está autenticado
    E que o servidor "servidor3" tem conta com CPF "77777777777" e e-mail "servidor3@exemplo.org" e matrícula ativa na trilha "10"
    Quando o gestor tenta reativar a matrícula "matricula1"
    Então a alteração da matrícula é rejeitada
    E a matrícula "matricula1" continua ativa

  Cenário: RN5 - Gestor não pode transferir uma matrícula para outra trilha
    Dado que o gestor ativo "gestor1" está autenticado
    E que o servidor "servidor3" tem conta com CPF "77777777777" e e-mail "servidor3@exemplo.org" e matrícula ativa na trilha "10"
    Quando o gestor tenta transferir a matrícula "matricula1" para a trilha "20"
    Então a alteração da matrícula é rejeitada
    E a matrícula "matricula1" continua ativa

  Cenário: RN5 - Gestor não pode excluir uma matrícula
    Dado que o gestor ativo "gestor1" está autenticado
    E que o servidor "servidor3" tem conta com CPF "77777777777" e e-mail "servidor3@exemplo.org" e matrícula ativa na trilha "10"
    Quando o gestor tenta excluir a matrícula "matricula1"
    Então a exclusão da matrícula é rejeitada por falta de autorização
    E a matrícula "matricula1" continua ativa
