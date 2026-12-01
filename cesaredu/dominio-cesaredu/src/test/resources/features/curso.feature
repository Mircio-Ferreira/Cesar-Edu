# language: pt
Funcionalidade: Gerenciamento de cursos

  Cenário: RN01 - professor cria curso com responsável
    Dado que a regra "curso-criar" está preparada
    Quando executo a operação da regra
    Então a regra deve produzir "sucesso"

  Cenário: RN02 - servidor consulta curso publicado com permissão
    Dado que a regra "curso-consultar-servidor" está preparada
    Quando executo a operação da regra
    Então a regra deve produzir "sucesso"

  Cenário: RN03 - outro professor não atualiza o curso
    Dado que a regra "curso-atualizar-outro-professor" está preparada
    Quando executo a operação da regra
    Então a regra deve produzir "negado"

  Cenário: RN04 - curso com histórico é arquivado
    Dado que a regra "curso-remover-com-historico" está preparada
    Quando executo a operação da regra
    Então a regra deve produzir "arquivado"

  Cenário: Gestor atualiza curso de qualquer professor
    Dado que a regra "curso-atualizar-gestor" está preparada
    Quando executo a operação da regra
    Então a regra deve produzir "sucesso"
