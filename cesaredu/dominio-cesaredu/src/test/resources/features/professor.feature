# language: pt
Funcionalidade: Cadastrar professores para uma trilha
  Para disponibilizar cursos a serem ministrados
  Como gestor responsável por uma trilha
  Quero criar a conta e vincular permanentemente um professor à minha trilha

  Contexto:
    Dado que existe a trilha "10" gerenciada pelo gestor ativo "gestor1"
    E que existe a trilha "20" gerenciada pelo gestor ativo "gestor2"

  # RN1 - somente o gestor ativo da trilha pode cadastrar

  Cenário: RN1 - Gestor ativo cadastra professor na própria trilha
    Dado que sou o gestor ativo "gestor1"
    E que não existe conta com o CPF "11111111111" nem o e-mail "professor@exemplo.org"
    Quando cadastro o professor "Professor Um" com CPF "11111111111" e e-mail "professor@exemplo.org" na trilha "10"
    Então a conta do professor é criada
    E o vínculo permanente com a trilha "10" é criado

  Esquema do Cenário: RN1 - Usuário sem gestão ativa da trilha não cadastra professor
    Dado que sou o gestor "<situacao>" "<gestor>"
    Quando tento cadastrar o professor "Professor Um" com CPF "11111111111" e e-mail "professor@exemplo.org" na trilha "10"
    Então a inclusão é rejeitada por falta de autorização
    E nenhuma conta ou vínculo de professor é criado

    Exemplos:
      | situacao | gestor  |
      | inativo  | gestor1 |
      | ativo    | gestor2 |

  # RN2 - CPF e e-mail são únicos entre todos os perfis

  Cenário: RN2 - CPF e e-mail ainda não utilizados permitem o cadastro
    Dado que sou o gestor ativo "gestor1"
    E que não existe conta com o CPF "22222222222" nem o e-mail "novo.professor@exemplo.org"
    Quando cadastro o professor "Professor Dois" com CPF "22222222222" e e-mail "novo.professor@exemplo.org" na trilha "10"
    Então a conta do professor é criada

  Esquema do Cenário: RN2 - CPF ou e-mail usado por qualquer perfil impede o cadastro
    Dado que sou o gestor ativo "gestor1"
    E que já existe uma conta de perfil "<perfil>" com campo "<campo>" "<valor>"
    Quando tento cadastrar um professor com CPF "33333333333" e e-mail "duplicado@exemplo.org" na trilha "10"
    Então a operação é rejeitada por duplicidade de "<campo>"
    E nenhuma conta ou vínculo de professor é criado

    Exemplos:
      | perfil     | campo  | valor                 |
      | professor  | CPF    | 33333333333           |
      | servidor   | e-mail | duplicado@exemplo.org |
      | gestor     | CPF    | 33333333333           |

  # RN3 - credencial provisória deve ser trocada no primeiro acesso

  Cenário: RN3 - Primeiro acesso troca a credencial antes de liberar navegação
    Dado que a conta do professor "professor1" foi criada com credencial provisória
    Quando o professor entra pela primeira vez e define uma nova credencial
    Então a credencial provisória deixa de ser válida
    E a navegação é liberada

  Cenário: RN3 - Credencial provisória não libera navegação antes da troca
    Dado que a conta do professor "professor1" foi criada com credencial provisória
    Quando o professor tenta navegar sem definir uma nova credencial
    Então a navegação é bloqueada
    E a conta continua marcada para troca obrigatória de credencial

  # RN4 - vínculo professor-trilha não pode ser alterado ou removido

  Cenário: RN4 - Vínculo confirmado permanece associado à trilha original
    Dado que o professor "professor1" está vinculado à trilha "10"
    Quando consulto o vínculo do professor "professor1"
    Então a trilha associada é "10"

  Esquema do Cenário: RN4 - Vínculo confirmado não pode ser alterado nem excluído
    Dado que o professor "professor1" está vinculado à trilha "10"
    Quando tento <operacao> o vínculo do professor "professor1"
    Então a operação é rejeitada porque o vínculo é permanente
    E o professor "professor1" continua vinculado à trilha "10"

    Exemplos:
      | operacao |
      | alterar  |
      | excluir  |
