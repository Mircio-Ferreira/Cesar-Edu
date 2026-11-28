# language: pt
Funcionalidade: Gerenciamento de materiais de estudo

  Cenário: RN01 - professor adiciona material com referência válida
    Dado que a regra "material-criar" está preparada
    Quando executo a operação da regra
    Então a regra deve produzir "sucesso"

  Cenário: RN02 - servidor consulta material de aula permitida
    Dado que a regra "material-consultar-servidor" está preparada
    Quando executo a operação da regra
    Então a regra deve produzir "sucesso"

  Cenário: RN03 - professor atualiza o material da sua aula
    Dado que a regra "material-atualizar" está preparada
    Quando executo a operação da regra
    Então a regra deve produzir "sucesso"

  Cenário: RN04 - professor exclui material da sua aula
    Dado que a regra "material-excluir" está preparada
    Quando executo a operação da regra
    Então a regra deve produzir "excluido"
