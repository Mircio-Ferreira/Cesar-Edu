# language: pt
Funcionalidade: Gerenciamento de aulas

  Cenário: RN01 - professor cria aula em módulo de curso próprio
    Dado que a regra "aula-criar" está preparada
    Quando executo a operação da regra
    Então a regra deve produzir "sucesso"

  Cenário: RN02 - servidor consulta aula liberada
    Dado que a regra "aula-consultar-servidor" está preparada
    Quando executo a operação da regra
    Então a regra deve produzir "sucesso"

  Cenário: RN03 - professor atualiza dados da aula
    Dado que a regra "aula-atualizar" está preparada
    Quando executo a operação da regra
    Então a regra deve produzir "sucesso"

  Cenário: RN04 - aula com progresso é desativada
    Dado que a regra "aula-remover-com-progresso" está preparada
    Quando executo a operação da regra
    Então a regra deve produzir "desativada"
