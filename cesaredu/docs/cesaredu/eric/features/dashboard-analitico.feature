# language: pt
Funcionalidade: Dashboard analítico do gestor
  Como gestor de trilha
  Quero acompanhar indicadores da equipe e comparar trilhas sob minha responsabilidade
  Para orientar ações de capacitação sem acessar dados de outros gestores

  Contexto:
    Dado que existem trilhas, cursos, servidores e atividades de aprendizagem cadastrados

  @ERIC-F1-RN1
  Cenário: Consultar dados das próprias trilhas
    Dado que estou autenticado como gestor ativo de uma trilha
    Quando consulto o dashboard dessa trilha
    Então vejo somente servidores, cursos e solicitações no meu escopo

  @ERIC-F1-RN1
  Cenário: Impedir acesso a trilha de outro gestor
    Dado que estou autenticado como gestor ativo
    Quando consulto uma trilha pertencente a outro gestor
    Então a consulta é recusada

  @ERIC-F1-RN2
  Cenário: Reutilizar filtros e meta de uma visualização salva
    Dado que salvei uma visualização com trilha, curso, período, status e meta mensal
    Quando consulto minhas visualizações salvas
    Então encontro os mesmos filtros e a meta mensal

  @ERIC-F1-RN2
  Cenário: Impedir acesso às visualizações de outro gestor
    Dado que outro gestor salvou uma visualização
    Quando consulto minhas visualizações
    Então não vejo a visualização do outro gestor

  @ERIC-F1-RN3
  Cenário: Auditar consultas analíticas
    Dado que consultei o dashboard com filtros definidos
    Quando consulto o histórico de auditoria
    Então encontro os filtros, o instante e o tempo de resposta da consulta

  @ERIC-F1-RN3
  Cenário: Isolar a auditoria por gestor
    Dado que outro gestor realizou consultas analíticas
    Quando consulto meu histórico de auditoria
    Então não vejo os registros do outro gestor

  @ERIC-F1-RN4
  Cenário: Comparar horas concluídas com a meta mensal
    Dado que servidores concluíram aulas no mês e defini uma meta mensal
    Quando consulto o dashboard
    Então vejo as horas concluídas e a meta lado a lado

  @ERIC-F1-RN4
  Cenário: Mostrar zero quando não há horas concluídas no mês
    Dado que nenhum servidor concluiu aulas no mês
    Quando consulto o dashboard
    Então as horas concluídas no mês são zero

  @ERIC-F1-RN5
  Cenário: Acompanhar situação, avanço e nota final dos servidores
    Dado que servidores possuem matrículas e tentativas de avaliação
    Quando consulto o acompanhamento individual
    Então vejo o status por curso, o avanço médio da trilha e a nota final

  @ERIC-F1-RN5
  Cenário: Restringir o acompanhamento aos servidores supervisionados
    Dado que existem servidores vinculados a trilhas de outro gestor
    Quando consulto o acompanhamento individual
    Então os servidores de outro gestor não aparecem

  @ERIC-F1-RN6
  Cenário: Consultar solicitações pendentes de homologação
    Dado que há solicitações pendentes para minhas trilhas
    Quando consulto a fila de homologação
    Então vejo somente as solicitações pendentes das minhas trilhas

  @ERIC-F1-RN6
  Cenário: Recusar a fila para quem não é gestor
    Dado que estou autenticado como servidor
    Quando consulto a fila de homologação
    Então o acesso é recusado

  @ERIC-F1-RN7
  Cenário: Sinalizar servidor sem atividade recente
    Dado que um servidor ativo não registra atividade há mais de 15 dias
    Quando consulto o acompanhamento individual
    Então o servidor aparece sinalizado como estagnado

  @ERIC-F1-RN7
  Cenário: Não sinalizar servidor com atividade recente
    Dado que um servidor ativo registrou atividade nos últimos 15 dias
    Quando consulto o acompanhamento individual
    Então o servidor não aparece sinalizado como estagnado

  @ERIC-F1-RN8
  Cenário: Calcular aprovação na primeira tentativa
    Dado que uma avaliação possui nota mínima e tentativa inicial
    Quando a nota da tentativa inicial atinge a nota mínima
    Então a tentativa conta como aprovação na primeira tentativa

  @ERIC-F1-RN8
  Cenário: Não considerar aprovação tardia como aprovação inicial
    Dado que o servidor alcançou a nota mínima somente em tentativa posterior
    Quando consulto a taxa de aprovação na primeira tentativa
    Então essa avaliação não conta como aprovação inicial

  @ERIC-F1-RN9
  Cenário: Exibir média final e índice de reprovação por curso
    Dado que há tentativas de avaliação para um curso
    Quando consulto o resumo de cursos
    Então vejo a média das tentativas finais e o percentual abaixo da nota mínima

  @ERIC-F1-RN9
  Cenário: Evitar divisão por zero em curso sem avaliações
    Dado que um curso não possui tentativas de avaliação
    Quando consulto o resumo de cursos
    Então os indicadores percentuais do curso são zero

  @ERIC-F1-RN10
  Cenário: Comparar trilhas no escopo do gestor
    Dado que sou responsável por mais de uma trilha
    Quando consulto o dashboard com uma trilha selecionada
    Então o comparativo ainda apresenta todas as minhas trilhas

  @ERIC-F1-RN10
  Cenário: Não incluir trilhas de outros gestores no comparativo
    Dado que existem trilhas de outros gestores
    Quando consulto o comparativo de trilhas
    Então nenhuma trilha de outro gestor é apresentada
