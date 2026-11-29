# language: pt
Funcionalidade: Gerenciar comentários, dúvidas e respostas na aula
  Para tirar dúvidas e trocar conhecimento sobre as aulas de um curso
  Como aluno matriculado ou professor responsável pelo curso
  Quero publicar, consultar, editar e excluir comentários e respostas,
  respeitando o vínculo com o curso, o tamanho do texto, a autoria e o limite de um nível de resposta

  Contexto:
    Dado que a aula "100" pertence ao curso "10", cujo professor responsável é "professor1"

  # RN1 - permissão de acesso e interação na discussão da aula

  Cenário: RN1 - Professor responsável publica um comentário
    Dado que estou autenticado como o professor "professor1"
    Quando eu comento na aula "100" com o texto "Bem-vindos à aula"
    Então a mensagem é publicada com sucesso

  Cenário: RN1 - Aluno com matrícula ativa publica um comentário
    Dado que o aluno "aluno1" tem matrícula "ativa" no curso "10"
    E que estou autenticado como o aluno "aluno1"
    Quando eu comento na aula "100" com o texto "Qual é o prazo do trabalho?"
    Então a mensagem é publicada com sucesso

  Cenário: RN1 - Aluno com matrícula concluída publica um comentário
    Dado que o aluno "aluno1" tem matrícula "concluída" no curso "10"
    E que estou autenticado como o aluno "aluno1"
    Quando eu comento na aula "100" com o texto "Revendo a aula"
    Então a mensagem é publicada com sucesso

  Cenário: RN1 - Aluno com matrícula inativa não publica um comentário
    Dado que o aluno "aluno1" tem matrícula "inativa" no curso "10"
    E que estou autenticado como o aluno "aluno1"
    Quando eu tento comentar na aula "100" com o texto "Posso comentar?"
    Então a ação é rejeitada porque o usuário não possui vínculo com o curso da aula

  Cenário: RN1 - Aluno sem matrícula não publica um comentário
    Dado que estou autenticado como o aluno "aluno2"
    Quando eu tento comentar na aula "100" com o texto "Posso comentar?"
    Então a ação é rejeitada porque o usuário não possui vínculo com o curso da aula

  Cenário: RN1 - Professor de outro curso não publica um comentário
    Dado que a aula "300" pertence ao curso "20", cujo professor responsável é "professor2"
    E que estou autenticado como o professor "professor2"
    Quando eu tento comentar na aula "100" com o texto "Não sou o responsável"
    Então a ação é rejeitada porque o usuário não possui vínculo com o curso da aula

  Cenário: RN1 - Gestor não publica um comentário
    Dado que estou autenticado como um gestor
    Quando eu tento comentar na aula "100" com o texto "Aviso do gestor"
    Então a ação é rejeitada porque o usuário não possui vínculo com o curso da aula

  Cenário: RN1 - Aluno com matrícula ativa responde a um comentário
    Dado que existe o comentário "1" de "professor1" na aula "100" com o texto "Bem-vindos"
    E que o aluno "aluno1" tem matrícula "ativa" no curso "10"
    E que estou autenticado como o aluno "aluno1"
    Quando eu respondo ao comentário "1" com o texto "Obrigado!"
    Então a mensagem é publicada com sucesso

  Cenário: RN1 - Aluno sem vínculo não responde a um comentário
    Dado que existe o comentário "1" de "professor1" na aula "100" com o texto "Bem-vindos"
    E que estou autenticado como o aluno "aluno2"
    Quando eu tento responder ao comentário "1" com o texto "Posso responder?"
    Então a ação é rejeitada porque o usuário não possui vínculo com o curso da aula

  Cenário: RN1 - Aluno sem vínculo não consulta a discussão
    Dado que existe o comentário "1" de "professor1" na aula "100" com o texto "Bem-vindos"
    E que estou autenticado como o aluno "aluno2"
    Quando eu tento consultar a discussão do comentário "1"
    Então a ação é rejeitada porque o usuário não possui vínculo com o curso da aula

  # RN2 - conteúdo com 1 a 1.000 caracteres válidos

  Esquema do Cenário: RN2 - Textos com tamanho inválido são recusados
    Dado que estou autenticado como o professor "professor1"
    Quando eu tento comentar na aula "100" com um texto de <tamanho> caracteres
    Então a ação é rejeitada porque o conteúdo deve ter entre 1 e 1000 caracteres

    Exemplos:
      | tamanho |
      | 0       |
      | 1001    |

  Cenário: RN2 - Não é possível publicar um texto somente com espaços
    Dado que estou autenticado como o professor "professor1"
    Quando eu tento comentar na aula "100" com o texto "     "
    Então a ação é rejeitada porque o conteúdo deve ter entre 1 e 1000 caracteres

  Esquema do Cenário: RN2 - Textos com tamanho nos limites são aceitos
    Dado que estou autenticado como o professor "professor1"
    Quando eu comento na aula "100" com um texto de <tamanho> caracteres
    Então a mensagem é publicada com sucesso

    Exemplos:
      | tamanho |
      | 1       |
      | 1000    |

  Cenário: RN2 - Os espaços das extremidades não são gravados
    Dado que estou autenticado como o professor "professor1"
    Quando eu comento na aula "100" com o texto "   Olá, turma   "
    Então a mensagem publicada tem o texto "Olá, turma"

  # RN3 - destaque e identificação do professor responsável

  Cenário: RN3 - A mensagem do professor responsável é do professor
    Dado que existe o comentário "1" de "professor1" na aula "100" com o texto "Bem-vindos"
    E que o aluno "aluno1" tem matrícula "ativa" no curso "10"
    E que estou autenticado como o aluno "aluno1"
    Quando eu consulto a discussão do comentário "1"
    Então a mensagem "1" é do professor

  Cenário: RN3 - A mensagem de um aluno não é do professor
    Dado que o aluno "aluno1" tem matrícula "ativa" no curso "10"
    E que existe o comentário "1" de "aluno1" na aula "100" com o texto "Tenho uma dúvida"
    E que estou autenticado como o aluno "aluno1"
    Quando eu consulto a discussão do comentário "1"
    Então a mensagem "1" não é do professor

  Cenário: RN3 - A resposta do professor responsável também é do professor
    Dado que o aluno "aluno1" tem matrícula "ativa" no curso "10"
    E que existe o comentário "1" de "aluno1" na aula "100" com o texto "Tenho uma dúvida"
    E que existe a resposta "2" de "professor1" ao comentário "1" com o texto "Vejamos"
    E que estou autenticado como o aluno "aluno1"
    Quando eu consulto a discussão do comentário "1"
    Então a mensagem "2" é do professor
    E a mensagem "1" não é do professor

  # RN4 - somente o autor edita, e a mensagem passa a ser "editada"

  Cenário: RN4 - O autor edita a própria mensagem
    Dado que o aluno "aluno1" tem matrícula "ativa" no curso "10"
    E que existe o comentário "1" de "aluno1" na aula "100" com o texto "Tenho uma dúvida"
    E que estou autenticado como o aluno "aluno1"
    Quando eu edito a mensagem "1" para o texto "Tenho uma dúvida sobre o trabalho"
    Então a mensagem "1" tem o texto "Tenho uma dúvida sobre o trabalho"
    E a mensagem "1" aparece como editada

  Cenário: RN4 - Outro aluno não edita a mensagem
    Dado que o aluno "aluno1" tem matrícula "ativa" no curso "10"
    E que o aluno "aluno2" tem matrícula "ativa" no curso "10"
    E que existe o comentário "1" de "aluno1" na aula "100" com o texto "Tenho uma dúvida"
    E que estou autenticado como o aluno "aluno2"
    Quando eu tento editar a mensagem "1" para o texto "Texto alterado"
    Então a ação é rejeitada porque somente o autor pode editar a mensagem
    E a mensagem "1" tem o texto "Tenho uma dúvida"

  Cenário: RN4 - O professor não edita a mensagem de um aluno
    Dado que o aluno "aluno1" tem matrícula "ativa" no curso "10"
    E que existe o comentário "1" de "aluno1" na aula "100" com o texto "Tenho uma dúvida"
    E que estou autenticado como o professor "professor1"
    Quando eu tento editar a mensagem "1" para o texto "Texto alterado"
    Então a ação é rejeitada porque somente o autor pode editar a mensagem

  Cenário: RN4 - Uma mensagem nunca editada não aparece como editada
    Dado que o aluno "aluno1" tem matrícula "ativa" no curso "10"
    E que existe o comentário "1" de "aluno1" na aula "100" com o texto "Tenho uma dúvida"
    E que estou autenticado como o aluno "aluno1"
    Quando eu consulto a discussão do comentário "1"
    Então a mensagem "1" não aparece como editada

  Cenário: RN4 - A edição também respeita o tamanho do texto
    Dado que o aluno "aluno1" tem matrícula "ativa" no curso "10"
    E que existe o comentário "1" de "aluno1" na aula "100" com o texto "Tenho uma dúvida"
    E que estou autenticado como o aluno "aluno1"
    Quando eu tento editar a mensagem "1" para o texto "     "
    Então a ação é rejeitada porque o conteúdo deve ter entre 1 e 1000 caracteres
    E a mensagem "1" tem o texto "Tenho uma dúvida"

  # RN5 - cada usuário exclui só as próprias mensagens; excluir o pai remove as respostas

  Cenário: RN5 - O autor exclui o próprio comentário
    Dado que o aluno "aluno1" tem matrícula "ativa" no curso "10"
    E que existe o comentário "1" de "aluno1" na aula "100" com o texto "Tenho uma dúvida"
    E que estou autenticado como o aluno "aluno1"
    Quando eu excluo a mensagem "1"
    Então a mensagem "1" deixa de existir

  Cenário: RN5 - Outro aluno não exclui a mensagem
    Dado que o aluno "aluno1" tem matrícula "ativa" no curso "10"
    E que o aluno "aluno2" tem matrícula "ativa" no curso "10"
    E que existe o comentário "1" de "aluno1" na aula "100" com o texto "Tenho uma dúvida"
    E que estou autenticado como o aluno "aluno2"
    Quando eu tento excluir a mensagem "1"
    Então a ação é rejeitada porque somente o autor pode excluir a mensagem
    E a mensagem "1" continua existindo

  Cenário: RN5 - O professor não exclui a mensagem de um aluno
    Dado que o aluno "aluno1" tem matrícula "ativa" no curso "10"
    E que existe o comentário "1" de "aluno1" na aula "100" com o texto "Tenho uma dúvida"
    E que estou autenticado como o professor "professor1"
    Quando eu tento excluir a mensagem "1"
    Então a ação é rejeitada porque somente o autor pode excluir a mensagem
    E a mensagem "1" continua existindo

  Cenário: RN5 - Excluir o comentário pai remove todas as respostas
    Dado que o aluno "aluno1" tem matrícula "ativa" no curso "10"
    E que existe o comentário "1" de "aluno1" na aula "100" com o texto "Tenho uma dúvida"
    E que existe a resposta "2" de "professor1" ao comentário "1" com o texto "Vejamos"
    E que existe a resposta "3" de "aluno1" ao comentário "1" com o texto "Entendi"
    E que estou autenticado como o aluno "aluno1"
    Quando eu excluo a mensagem "1"
    Então a mensagem "1" deixa de existir
    E a mensagem "2" deixa de existir
    E a mensagem "3" deixa de existir

  Cenário: RN5 - Excluir uma resposta preserva o comentário pai e as outras respostas
    Dado que o aluno "aluno1" tem matrícula "ativa" no curso "10"
    E que existe o comentário "1" de "aluno1" na aula "100" com o texto "Tenho uma dúvida"
    E que existe a resposta "2" de "professor1" ao comentário "1" com o texto "Vejamos"
    E que existe a resposta "3" de "aluno1" ao comentário "1" com o texto "Entendi"
    E que estou autenticado como o aluno "aluno1"
    Quando eu excluo a mensagem "3"
    Então a mensagem "3" deixa de existir
    E a mensagem "1" continua existindo
    E a mensagem "2" continua existindo

  # RN6 - uma resposta não pode ser respondida

  Cenário: RN6 - Responder a um comentário pai
    Dado que existe o comentário "1" de "professor1" na aula "100" com o texto "Bem-vindos"
    E que estou autenticado como o professor "professor1"
    Quando eu respondo ao comentário "1" com o texto "Qualquer dúvida, perguntem"
    Então a mensagem é publicada com sucesso

  Cenário: RN6 - Um comentário pode ter várias respostas
    Dado que existe o comentário "1" de "professor1" na aula "100" com o texto "Bem-vindos"
    E que existe a resposta "2" de "professor1" ao comentário "1" com o texto "Primeira resposta"
    E que estou autenticado como o professor "professor1"
    Quando eu respondo ao comentário "1" com o texto "Segunda resposta"
    Então a mensagem é publicada com sucesso

  Cenário: RN6 - Não é possível responder a uma resposta
    Dado que existe o comentário "1" de "professor1" na aula "100" com o texto "Bem-vindos"
    E que existe a resposta "2" de "professor1" ao comentário "1" com o texto "Primeira resposta"
    E que estou autenticado como o professor "professor1"
    Quando eu tento responder ao comentário "2" com o texto "Respondendo a uma resposta"
    Então a ação é rejeitada porque uma resposta não pode ser respondida

  Cenário: RN6 - A resposta deve pertencer à mesma aula do comentário
    Dado que a aula "200" pertence ao curso "10", cujo professor responsável é "professor1"
    E que existe o comentário "1" de "professor1" na aula "100" com o texto "Bem-vindos"
    E que estou autenticado como o professor "professor1"
    Quando eu tento responder ao comentário "1" na aula "200" com o texto "Aula errada"
    Então a ação é rejeitada porque a resposta deve pertencer à mesma aula do comentário

  # Iterator - a discussão lista o comentário pai e as respostas por ordem de data

  Cenário: A discussão lista o comentário pai e depois as respostas por ordem de data
    Dado que existe o comentário "1" de "professor1" na aula "100" com o texto "Bem-vindos"
    E que existe a resposta "2" de "professor1" ao comentário "1" com o texto "Primeira resposta"
    E que existe a resposta "3" de "professor1" ao comentário "1" com o texto "Segunda resposta"
    E que existe a resposta "4" de "professor1" ao comentário "1" com o texto "Terceira resposta"
    E que estou autenticado como o professor "professor1"
    Quando eu consulto a discussão do comentário "1"
    Então a discussão lista as mensagens na ordem "1, 2, 3, 4"
