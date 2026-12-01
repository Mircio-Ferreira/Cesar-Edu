# language: pt
Funcionalidade: Acompanhar o progresso e o consumo de aulas do curso
  Para acompanhar minha evolução nos estudos
  Como aluno
  Quero me matricular em um curso e concluir suas aulas,
  com atualização do percentual do curso e dos dias consecutivos de estudo

  Contexto:
    Dado que existe o curso publicado "Licitações" com 4 aulas
    E que sou o aluno "aluno1"

  # RN4 - matrícula no curso

  Cenário: RN4 - Matricular-se em um curso publicado
    Quando eu me matriculo no curso "Licitações"
    Então a matrícula é registrada com sucesso
    E a matrícula fica com a situação "ativa"
    E o percentual de conclusão do curso é 0

  Cenário: RN4 - Não é possível matricular-se em um curso não publicado
    Dado que existe o curso em rascunho "Contratos" com 2 aulas
    Quando eu tento me matricular no curso "Contratos"
    Então a operação é rejeitada porque o curso não está publicado

  Cenário: RN4 - Não é possível matricular-se duas vezes no mesmo curso
    Dado que possuo matrícula ativa no curso "Licitações"
    Quando eu tento me matricular no curso "Licitações"
    Então a operação é rejeitada porque já existe matrícula no curso

  Cenário: RN4 - Matrícula de outro aluno não impede a minha
    Dado que o aluno "aluno2" possui matrícula ativa no curso "Licitações"
    Quando eu me matriculo no curso "Licitações"
    Então a matrícula é registrada com sucesso

  # RN5 - matrícula restrita às trilhas do servidor

  Cenário: RN5 - Matricular-se em curso de uma trilha na qual tenho matrícula ativa
    Dado que o curso "Primeiros Socorros" é publicado e seu professor pertence à trilha "Saúde"
    E que tenho matrícula ativa na trilha "Saúde"
    Quando eu me matriculo no curso "Primeiros Socorros"
    Então a matrícula é registrada com sucesso

  Cenário: RN5 - Matricular-se em curso de uma segunda trilha aprovada
    Dado que o curso "Primeiros Socorros" é publicado e seu professor pertence à trilha "Saúde"
    E que tenho matrícula ativa na trilha "Saúde" além da trilha do curso "Licitações"
    Quando eu me matriculo no curso "Primeiros Socorros"
    Então a matrícula é registrada com sucesso

  Cenário: RN5 - Não é possível matricular-se em curso de uma trilha na qual não tenho matrícula
    Dado que o curso "Primeiros Socorros" é publicado e seu professor pertence à trilha "Saúde"
    Quando eu tento me matricular no curso "Primeiros Socorros"
    Então a operação é rejeitada porque o curso não pertence a uma das minhas trilhas

  Cenário: RN5 - Não é possível matricular-se em curso de uma trilha cuja matrícula foi desativada
    Dado que o curso "Primeiros Socorros" é publicado e seu professor pertence à trilha "Saúde"
    E que minha matrícula na trilha "Saúde" está desativada
    Quando eu tento me matricular no curso "Primeiros Socorros"
    Então a operação é rejeitada porque o curso não pertence a uma das minhas trilhas

  Cenário: RN5 - Não é possível matricular-se em curso de professor sem trilha
    Dado que o curso "Oficina Livre" é publicado e seu professor não pertence a nenhuma trilha
    Quando eu tento me matricular no curso "Oficina Livre"
    Então a operação é rejeitada porque o curso não pertence a uma das minhas trilhas

  # RN1 - obrigatoriedade de matrícula ativa

  Cenário: RN1 - Aluno com matrícula ativa consulta o progresso do curso
    Dado que possuo matrícula ativa no curso "Licitações"
    Quando eu consulto o progresso do curso "Licitações"
    Então o progresso do curso é exibido

  Cenário: RN1 - Aluno com matrícula concluída mantém o acesso ao curso
    Dado que possuo matrícula concluída no curso "Licitações"
    Quando eu consulto o progresso do curso "Licitações"
    Então o progresso do curso é exibido

  Cenário: RN1 - Aluno sem matrícula não consulta o progresso do curso
    Dado que não possuo matrícula no curso "Licitações"
    Quando eu tento consultar o progresso do curso "Licitações"
    Então a operação é rejeitada porque é necessária matrícula ativa no curso

  Cenário: RN1 - Aluno com matrícula inativa não registra progresso
    Dado que possuo matrícula inativa no curso "Licitações"
    Quando eu tento concluir a primeira aula do curso "Licitações"
    Então a operação é rejeitada porque é necessária matrícula ativa no curso
    E nenhum progresso é registrado

  Cenário: RN1 - Aluno sem matrícula não registra progresso
    Dado que não possuo matrícula no curso "Licitações"
    Quando eu tento concluir a primeira aula do curso "Licitações"
    Então a operação é rejeitada porque é necessária matrícula ativa no curso
    E nenhum progresso é registrado

  # RN2 - atualização do progresso e recálculo do percentual

  Cenário: RN2 - Concluir uma aula atualiza o percentual do curso
    Dado que possuo matrícula ativa no curso "Licitações"
    Quando eu concluo a primeira aula do curso "Licitações"
    Então a aula fica com a situação "concluída"
    E o percentual de conclusão do curso é 25
    E a matrícula continua ativa

  Cenário: RN2 - Concluir mais uma aula recalcula o percentual
    Dado que possuo matrícula ativa no curso "Licitações"
    E que já concluí 2 aulas do curso "Licitações"
    Quando eu concluo a terceira aula do curso "Licitações"
    Então o percentual de conclusão do curso é 75
    E a matrícula continua ativa

  Cenário: RN2 - Concluir a última aula conclui a matrícula
    Dado que possuo matrícula ativa no curso "Licitações"
    E que já concluí 3 aulas do curso "Licitações"
    Quando eu concluo a quarta aula do curso "Licitações"
    Então o percentual de conclusão do curso é 100
    E a matrícula passa a "concluída"

  Cenário: RN2 - Progresso de outro aluno não altera o meu percentual
    Dado que possuo matrícula ativa no curso "Licitações"
    E que o aluno "aluno2" concluiu a primeira aula do curso "Licitações"
    Quando eu consulto o progresso do curso "Licitações"
    Então o percentual de conclusão do curso é 0

  Cenário: RN2 - Não é possível concluir a mesma aula duas vezes
    Dado que possuo matrícula ativa no curso "Licitações"
    E que concluí a primeira aula do curso "Licitações" em "10/03/2026"
    Quando eu tento concluir a primeira aula do curso "Licitações"
    Então a operação é rejeitada porque a aula já foi concluída
    E o percentual de conclusão do curso é 25
    E existe apenas um log de estudo em "10/03/2026"

  # RN3 - log diário de estudo e contagem de dias consecutivos (streak)

  Cenário: RN3 - Primeira aula concluída do dia registra o log e inicia a sequência
    Dado que possuo matrícula ativa no curso "Licitações"
    E que não tenho log de estudo registrado
    Quando eu concluo a primeira aula do curso "Licitações" em "10/03/2026"
    Então existe um log de estudo em "10/03/2026"
    E a sequência de dias consecutivos é 1

  Cenário: RN3 - Segunda aula concluída no mesmo dia não duplica o log nem a sequência
    Dado que possuo matrícula ativa no curso "Licitações"
    E que concluí a primeira aula do curso "Licitações" em "10/03/2026"
    Quando eu concluo a segunda aula do curso "Licitações" em "10/03/2026"
    Então existe apenas um log de estudo em "10/03/2026"
    E a sequência de dias consecutivos é 1

  Cenário: RN3 - Estudar no dia seguinte incrementa a sequência
    Dado que possuo matrícula ativa no curso "Licitações"
    E que concluí a primeira aula do curso "Licitações" em "10/03/2026"
    Quando eu concluo a segunda aula do curso "Licitações" em "11/03/2026"
    Então existe um log de estudo em "11/03/2026"
    E a sequência de dias consecutivos é 2

  Cenário: RN3 - Pular um dia reinicia a sequência
    Dado que possuo matrícula ativa no curso "Licitações"
    E que concluí a primeira aula do curso "Licitações" em "10/03/2026"
    Quando eu concluo a segunda aula do curso "Licitações" em "12/03/2026"
    Então existe um log de estudo em "12/03/2026"
    E a sequência de dias consecutivos é 1
