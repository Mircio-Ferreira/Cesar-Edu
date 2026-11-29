# language: pt
Funcionalidade: Cadastrar servidores em uma trilha
  Para conceder acesso inicial aos cursos de uma trilha
  Como gestor responsável por uma trilha
  Quero criar a conta de um servidor e matriculá-lo na minha trilha

  Contexto:
    Dado que existe a trilha "10" gerenciada pelo gestor ativo "gestor1"
    E que existe a trilha "20" gerenciada pelo gestor ativo "gestor2"

  # RN1 e RN5 - cadastro permitido ao gestor ativo na própria trilha

  Cenário: RN1/RN5 - Gestor ativo cadastra servidor e cria matrícula ativa na própria trilha
    Dado que sou o gestor ativo "gestor1"
    E que não existe conta com o CPF "44444444444" nem o e-mail "servidor@exemplo.org"
    Quando cadastro o servidor "Servidor Um" com CPF "44444444444" e e-mail "servidor@exemplo.org" na trilha "10"
    Então a conta do servidor é criada com credencial provisória
    E uma matrícula ativa do servidor na trilha "10" é criada

  Esquema do Cenário: RN1/RN5 - Gestor inativo ou de outra trilha não cria conta nem matrícula
    Dado que sou <situacao> "<gestor>"
    Quando tento cadastrar o servidor "Servidor Um" com CPF "44444444444" e e-mail "servidor@exemplo.org" na trilha "10"
    Então a operação é rejeitada por falta de autorização
    E nenhuma conta ou matrícula de servidor é criada

    Exemplos:
      | situacao       | gestor  |
      | gestor inativo | gestor1 |
      | gestor ativo   | gestor2 |

  # RN2 - CPF e e-mail são únicos entre todos os perfis

  Esquema do Cenário: RN2/RN5 - Identidade já cadastrada impede conta e matrícula duplicadas
    Dado que sou o gestor ativo "gestor1"
    E que já existe uma conta de perfil "<perfil>" com <campo> "<valor>"
    Quando tento cadastrar um servidor com CPF "55555555555" e e-mail "duplicado@exemplo.org" na trilha "10"
    Então a operação é rejeitada por duplicidade de <campo>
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
    Então a credencial provisória deixa de ser válida
    E a navegação é liberada

  Cenário: RN3 - Servidor não navega antes de trocar a credencial provisória
    Dado que a conta do servidor "servidor1" foi criada com credencial provisória
    Quando o servidor tenta navegar sem definir uma nova credencial
    Então a navegação é bloqueada
    E a conta continua marcada para troca obrigatória de credencial

  # RN5 - a matrícula do servidor é ativa e não herda a irrevogabilidade do vínculo docente

  Cenário: RN5 - Matrícula criada pelo gestor é ativa sem depender de solicitação interdisciplinar
    Dado que sou o gestor ativo "gestor1"
    E que o servidor "servidor2" ainda não possui matrícula na trilha "10"
    Quando cadastro o servidor "Servidor Dois" com CPF "66666666666" e e-mail "servidor2@exemplo.org" na trilha "10"
    Então uma matrícula ativa do servidor "servidor2" na trilha "10" é criada

  Cenário: RN5 - Servidor já cadastrado não recebe matrícula duplicada pelo recadastro
    Dado que sou o gestor ativo "gestor1"
    E que o servidor "servidor3" possui matrícula ativa na trilha "10"
    E que a conta do servidor "servidor3" possui CPF "77777777777" e e-mail "servidor3@exemplo.org"
    Quando tento cadastrar um servidor com CPF "77777777777" e e-mail "servidor3@exemplo.org" na trilha "10"
    Então a operação é rejeitada por duplicidade de identidade
    E o servidor "servidor3" continua com apenas uma matrícula ativa na trilha "10"
