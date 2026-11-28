# language: pt
Funcionalidade: Gerenciamento de módulos

  Cenário: RN01 - professor cria módulo em curso próprio
    Dado que a regra "modulo-criar" está preparada
    Quando executo a operação da regra
    Então a regra deve produzir "sucesso"

  Cenário: RN02 - servidor consulta módulo de curso permitido
    Dado que a regra "modulo-consultar-servidor" está preparada
    Quando executo a operação da regra
    Então a regra deve produzir "sucesso"

  Cenário: RN03 - professor atualiza a posição do módulo
    Dado que a regra "modulo-atualizar" está preparada
    Quando executo a operação da regra
    Então a regra deve produzir "sucesso"

  Cenário: RN04 - módulo com aulas não pode ser excluído
    Dado que a regra "modulo-excluir-com-aulas" está preparada
    Quando executo a operação da regra
    Então a regra deve produzir "bloqueado"
