# Cenários de teste BDD — Gabriel Aniceto de Sousa Alencar Barros

**Situação:** automatizados com Cucumber. Os arquivos `.feature` ficam em `dominio-cesaredu/src/test/resources/features/` e o executor está em `dominio-cesaredu/src/test/java/cesar/edu/cesaredu/dominio/cesaredu/` (`CucumberTests.java` e os passos em `GestaoConteudoSteps.java`).

São 17 cenários: um por regra de negócio (RN01 a RN04) de cada funcionalidade e um cenário adicional que confirma o acesso global do gestor. Cada cenário prepara uma regra pelo nome e confere o resultado esperado (`sucesso`, `negado`, `arquivado`, `desativada`, `bloqueado` ou `excluido`).

| Funcionalidade | Arquivo | Resultados esperados |
|---|---|---|
| GABRIEL-F1 — Cursos | `curso.feature` | sucesso, sucesso, negado, arquivado |
| GABRIEL-F2 — Módulos | `modulo.feature` | sucesso, sucesso, sucesso, bloqueado |
| GABRIEL-F3 — Aulas | `aula.feature` | sucesso, sucesso, sucesso, desativada |
| GABRIEL-F4 — Materiais | `material.feature` | sucesso, sucesso, sucesso, excluido |

## curso.feature

```gherkin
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
```

## modulo.feature

```gherkin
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
```

## aula.feature

```gherkin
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
```

## material.feature

```gherkin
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
```
