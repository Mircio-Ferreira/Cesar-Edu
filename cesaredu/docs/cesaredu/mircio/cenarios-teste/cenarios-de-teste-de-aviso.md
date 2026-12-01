# Cenários de teste — MIRCIO-F3: Gestão de avisos do gestor para os alunos da trilha

**Responsável:** Mircio Ferreira dos Santos Neto
**Funcionalidade:** [MIRCIO-F3](../funcionalidades.md)
**Plano:** [plano de funcionalidade de avisos](../plano/plano-de-funcionalidade-de-aviso.md)
**Situação:** cenários especificados (31 cenários e 2 esquemas, que geram 35 execuções). Automatizados com Cucumber em `dominio-cesaredu/src/test/java/cesar/edu/cesaredu/dominio/cesaredu/aviso/AvisoStepDefinitions.java`; os 35 passam.

## Onde fica o arquivo executável

O Cucumber só lê o arquivo `.feature` do módulo de domínio, então a versão que executa fica em:

`dominio-cesaredu/src/test/resources/features/aviso.feature`

Este documento reproduz o mesmo conteúdo para consulta. Ao alterar um cenário, altere o `.feature` e copie a mudança para cá.

## Rastreabilidade entre regras e cenários

| Regra | Cenários |
|---|---|
| RN1 — só o gestor responsável | o gestor responsável publica, edita e exclui; o gestor de outra trilha (mensagem de gestor não responsável ao publicar), o aluno (mesmo com vínculo ativo) e o professor são bloqueados; o gestor não publica em nome de outro; trilha inexistente é recusada; a edição não troca a trilha |
| RN2 — texto de 1 a 2.000 caracteres | tamanhos 0 e 2001 recusados (esquema); só espaços recusado; tamanhos 1 e 2000 aceitos (esquema); espaços das extremidades não são gravados; a edição respeita o tamanho |
| RN3 — feed só para quem tem vínculo ativo | o aluno com vínculo ativo vê o feed e consulta o aviso; vínculo inativo, aluno sem vínculo e aluno ativo em outra trilha são bloqueados; o gestor responsável vê o feed e o gestor de outra trilha não |
| RN4 — editado, com a data da atualização | editar torna o aviso editado, com data de atualização posterior à da publicação; aviso nunca editado não aparece como editado no feed; editar preserva trilha, gestor e data de publicação |
| RN5 — exclusão remove do feed | o aviso excluído sai do feed dos alunos; excluir um aviso preserva os outros |
| Iterator | o feed lista do mais recente ao mais antigo; o feed de uma trilha não inclui os avisos de outra |

## Passos que a automação precisa implementar

**Dado**
- `que a trilha de avisos {string} pertence ao gestor {string}`
- `que o aluno {string} tem vínculo {string} com a trilha de avisos {string}` (`ativo` ou `inativo`)
- `que estou logado como o gestor {string}`, `... como o aluno {string}` e `... como o professor {string}`
- `que existe o aviso {string} da trilha {string} publicado por {string} com o texto {string}` (criados em sequência, com data crescente)

**Quando**
- `eu publico` e `eu tento publicar na trilha {string} o aviso com o texto {string}`, e `... um aviso de {int} caracteres`
- `eu edito` e `eu tento editar o aviso {string} para o texto {string}`
- `eu excluo` e `eu tento excluir o aviso {string}`
- `eu consulto` e `eu tento consultar o feed da trilha {string}`, e `o aviso {string}`

**Então**
- `o aviso é publicado com sucesso` e `o aviso publicado tem o texto {string}`
- `o aviso {string} tem o texto {string}`, `o aviso consultado tem o texto {string}`
- `o aviso {string} aparece como editado` e `... não aparece como editado`
- `a data de atualização do aviso {string} é posterior à da publicação` e `a data de publicação do aviso {string} não muda`
- `o aviso {string} continua na trilha {string} e do gestor {string}`
- `o aviso {string} deixa de existir` e `... continua existindo`
- `o feed lista os avisos na ordem {string}` e `o feed está vazio`
- rejeições (frases exclusivas da F3, para não repetir passos de outras funcionalidades):
  - o usuário não é o gestor responsável pela trilha
  - o conteúdo do aviso deve ter entre 1 e 2000 caracteres
  - o usuário não possui vínculo ativo com a trilha

## Pontos de atenção

- Os passos de todas as funcionalidades compartilham o mesmo conjunto de definições do Cucumber: duas frases iguais em classes diferentes causam o erro de passo duplicado. Por isso as frases da F3 têm redação própria (por exemplo, "estou logado como", porque "estou autenticado como" já é da F2).
- O professor da trilha não lê o feed: a especificação diz "exclusivamente a alunos" (ponto a confirmar no plano).

## Cenários (Gherkin)

```gherkin
# language: pt
Funcionalidade: Gerenciar avisos do gestor para os alunos da trilha
  Para comunicar novidades e orientações aos alunos de uma trilha
  Como gestor responsável pela trilha
  Quero publicar, consultar, editar e excluir avisos em formato de feed,
  respeitando a autoria, o tamanho do texto e a visibilidade restrita aos alunos com vínculo ativo

  Contexto:
    Dado que a trilha de avisos "10" pertence ao gestor "gestor1"

  # RN1 - criação e gestão restritas ao gestor responsável pela trilha

  Cenário: RN1 - O gestor responsável publica um aviso
    Dado que estou logado como o gestor "gestor1"
    Quando eu publico na trilha "10" o aviso com o texto "Inscrições abertas até sexta-feira"
    Então o aviso é publicado com sucesso

  Cenário: RN1 - O gestor de outra trilha não publica um aviso
    Dado que a trilha de avisos "20" pertence ao gestor "gestor2"
    E que estou logado como o gestor "gestor2"
    Quando eu tento publicar na trilha "10" o aviso com o texto "Aviso indevido"
    Então a ação é rejeitada porque o usuário não é o gestor responsável pela trilha

  Cenário: RN1 - O aluno com vínculo ativo não publica um aviso
    Dado que o aluno "aluno1" tem vínculo "ativo" com a trilha de avisos "10"
    E que estou logado como o aluno "aluno1"
    Quando eu tento publicar na trilha "10" o aviso com o texto "Aviso do aluno"
    Então a ação não é autorizada

  Cenário: RN1 - O professor não publica um aviso
    Dado que estou logado como o professor "professor1"
    Quando eu tento publicar na trilha "10" o aviso com o texto "Aviso do professor"
    Então a ação não é autorizada

  Cenário: RN1 - O gestor responsável edita um aviso
    Dado que existe o aviso "1" da trilha "10" publicado por "gestor1" com o texto "Reunião na segunda"
    E que estou logado como o gestor "gestor1"
    Quando eu edito o aviso "1" para o texto "Reunião na terça"
    Então o aviso "1" tem o texto "Reunião na terça"

  Cenário: RN1 - O gestor de outra trilha não edita um aviso
    Dado que existe o aviso "1" da trilha "10" publicado por "gestor1" com o texto "Reunião na segunda"
    E que a trilha de avisos "20" pertence ao gestor "gestor2"
    E que estou logado como o gestor "gestor2"
    Quando eu tento editar o aviso "1" para o texto "Texto alterado"
    Então a ação não é autorizada
    E o aviso "1" tem o texto "Reunião na segunda"

  Cenário: RN1 - O aluno não edita um aviso
    Dado que existe o aviso "1" da trilha "10" publicado por "gestor1" com o texto "Reunião na segunda"
    E que o aluno "aluno1" tem vínculo "ativo" com a trilha de avisos "10"
    E que estou logado como o aluno "aluno1"
    Quando eu tento editar o aviso "1" para o texto "Texto alterado"
    Então a ação não é autorizada

  Cenário: RN1 - O gestor responsável exclui um aviso
    Dado que existe o aviso "1" da trilha "10" publicado por "gestor1" com o texto "Reunião na segunda"
    E que estou logado como o gestor "gestor1"
    Quando eu excluo o aviso "1"
    Então o aviso "1" deixa de existir

  Cenário: RN1 - O gestor de outra trilha não exclui um aviso
    Dado que existe o aviso "1" da trilha "10" publicado por "gestor1" com o texto "Reunião na segunda"
    E que a trilha de avisos "20" pertence ao gestor "gestor2"
    E que estou logado como o gestor "gestor2"
    Quando eu tento excluir o aviso "1"
    Então a ação não é autorizada
    E o aviso "1" continua existindo

  Cenário: RN1 - O aluno não exclui um aviso
    Dado que existe o aviso "1" da trilha "10" publicado por "gestor1" com o texto "Reunião na segunda"
    E que o aluno "aluno1" tem vínculo "ativo" com a trilha de avisos "10"
    E que estou logado como o aluno "aluno1"
    Quando eu tento excluir o aviso "1"
    Então a ação não é autorizada
    E o aviso "1" continua existindo

  Cenário: RN1 - O gestor não publica um aviso em nome de outro gestor
    Dado que estou logado como o gestor "gestor1"
    Quando eu tento publicar na trilha "10" o aviso com o texto "Aviso falso" em nome do gestor "gestor2"
    Então a ação é rejeitada porque o gestor do aviso deve ser o usuário autenticado

  Cenário: RN1 - Não é possível publicar um aviso em uma trilha que não existe
    Dado que estou logado como o gestor "gestor1"
    Quando eu tento publicar na trilha "99" o aviso com o texto "Aviso sem trilha"
    Então a ação é rejeitada porque a trilha "99" não existe

  Cenário: RN1 - A edição não troca a trilha do aviso
    Dado que existe o aviso "1" da trilha "10" publicado por "gestor1" com o texto "Reunião na segunda"
    E que a trilha de avisos "20" pertence ao gestor "gestor1"
    E que estou logado como o gestor "gestor1"
    Quando eu tento mover o aviso "1" para a trilha "20"
    Então a ação é rejeitada porque a trilha e o gestor do aviso não podem ser alterados
    E o aviso "1" continua na trilha "10" e do gestor "gestor1"

  # RN2 - conteúdo com 1 a 2.000 caracteres válidos

  Esquema do Cenário: RN2 - Textos com tamanho inválido são recusados
    Dado que estou logado como o gestor "gestor1"
    Quando eu tento publicar na trilha "10" um aviso de <tamanho> caracteres
    Então a ação é rejeitada porque o conteúdo do aviso deve ter entre 1 e 2000 caracteres

    Exemplos:
      | tamanho |
      | 0       |
      | 2001    |

  Cenário: RN2 - Não é possível publicar um aviso somente com espaços
    Dado que estou logado como o gestor "gestor1"
    Quando eu tento publicar na trilha "10" o aviso com o texto "     "
    Então a ação é rejeitada porque o conteúdo do aviso deve ter entre 1 e 2000 caracteres

  Esquema do Cenário: RN2 - Textos com tamanho nos limites são aceitos
    Dado que estou logado como o gestor "gestor1"
    Quando eu publico na trilha "10" um aviso de <tamanho> caracteres
    Então o aviso é publicado com sucesso

    Exemplos:
      | tamanho |
      | 1       |
      | 2000    |

  Cenário: RN2 - Os espaços das extremidades não são gravados
    Dado que estou logado como o gestor "gestor1"
    Quando eu publico na trilha "10" o aviso com o texto "   Prazo prorrogado   "
    Então o aviso publicado tem o texto "Prazo prorrogado"

  Cenário: RN2 - A edição também respeita o tamanho do texto
    Dado que existe o aviso "1" da trilha "10" publicado por "gestor1" com o texto "Reunião na segunda"
    E que estou logado como o gestor "gestor1"
    Quando eu tento editar o aviso "1" para o texto "     "
    Então a ação é rejeitada porque o conteúdo do aviso deve ter entre 1 e 2000 caracteres
    E o aviso "1" tem o texto "Reunião na segunda"

  # RN3 - o feed só é exibido ao gestor responsável e aos alunos com vínculo ativo na trilha

  Cenário: RN3 - O aluno com vínculo ativo vê o feed
    Dado que existe o aviso "1" da trilha "10" publicado por "gestor1" com o texto "Inscrições abertas"
    E que o aluno "aluno1" tem vínculo "ativo" com a trilha de avisos "10"
    E que estou logado como o aluno "aluno1"
    Quando eu consulto o feed da trilha "10"
    Então o feed lista os avisos na ordem "1"

  Cenário: RN3 - O aluno com vínculo inativo não vê o feed
    Dado que existe o aviso "1" da trilha "10" publicado por "gestor1" com o texto "Inscrições abertas"
    E que o aluno "aluno1" tem vínculo "inativo" com a trilha de avisos "10"
    E que estou logado como o aluno "aluno1"
    Quando eu tento consultar o feed da trilha "10"
    Então a ação é rejeitada porque o usuário não possui vínculo ativo com a trilha

  Cenário: RN3 - O aluno sem vínculo não vê o feed
    Dado que existe o aviso "1" da trilha "10" publicado por "gestor1" com o texto "Inscrições abertas"
    E que estou logado como o aluno "aluno2"
    Quando eu tento consultar o feed da trilha "10"
    Então a ação é rejeitada porque o usuário não possui vínculo ativo com a trilha

  Cenário: RN3 - O aluno com vínculo ativo em outra trilha não vê o feed desta
    Dado que existe o aviso "1" da trilha "10" publicado por "gestor1" com o texto "Inscrições abertas"
    E que a trilha de avisos "20" pertence ao gestor "gestor2"
    E que o aluno "aluno1" tem vínculo "ativo" com a trilha de avisos "20"
    E que estou logado como o aluno "aluno1"
    Quando eu tento consultar o feed da trilha "10"
    Então a ação é rejeitada porque o usuário não possui vínculo ativo com a trilha

  Cenário: RN3 - O gestor responsável vê o feed da própria trilha
    Dado que existe o aviso "1" da trilha "10" publicado por "gestor1" com o texto "Inscrições abertas"
    E que estou logado como o gestor "gestor1"
    Quando eu consulto o feed da trilha "10"
    Então o feed lista os avisos na ordem "1"

  Cenário: RN3 - O gestor de outra trilha não vê o feed
    Dado que existe o aviso "1" da trilha "10" publicado por "gestor1" com o texto "Inscrições abertas"
    E que a trilha de avisos "20" pertence ao gestor "gestor2"
    E que estou logado como o gestor "gestor2"
    Quando eu tento consultar o feed da trilha "10"
    Então a ação é rejeitada porque o usuário não possui vínculo ativo com a trilha

  Cenário: RN3 - O aluno com vínculo ativo consulta um aviso
    Dado que existe o aviso "1" da trilha "10" publicado por "gestor1" com o texto "Inscrições abertas"
    E que o aluno "aluno1" tem vínculo "ativo" com a trilha de avisos "10"
    E que estou logado como o aluno "aluno1"
    Quando eu consulto o aviso "1"
    Então o aviso consultado tem o texto "Inscrições abertas"

  Cenário: RN3 - O aluno sem vínculo não consulta um aviso
    Dado que existe o aviso "1" da trilha "10" publicado por "gestor1" com o texto "Inscrições abertas"
    E que estou logado como o aluno "aluno2"
    Quando eu tento consultar o aviso "1"
    Então a ação não é autorizada

  # RN4 - edição pelo gestor, com a sinalização "editado" e a data da última atualização

  Cenário: RN4 - Editar o aviso o torna editado, com a data da atualização
    Dado que existe o aviso "1" da trilha "10" publicado por "gestor1" com o texto "Reunião na segunda"
    E que estou logado como o gestor "gestor1"
    Quando eu edito o aviso "1" para o texto "Reunião na terça"
    Então o aviso "1" aparece como editado
    E a data de atualização do aviso "1" é posterior à da publicação

  Cenário: RN4 - Um aviso nunca editado não aparece como editado
    Dado que existe o aviso "1" da trilha "10" publicado por "gestor1" com o texto "Reunião na segunda"
    E que estou logado como o gestor "gestor1"
    Quando eu consulto o feed da trilha "10"
    Então o feed mostra o aviso "1" sem a marca de editado

  Cenário: RN4 - Editar o aviso preserva a trilha, o gestor e a data de publicação
    Dado que existe o aviso "1" da trilha "10" publicado por "gestor1" com o texto "Reunião na segunda"
    E que estou logado como o gestor "gestor1"
    Quando eu edito o aviso "1" para o texto "Reunião na terça"
    Então o aviso "1" continua na trilha "10" e do gestor "gestor1"
    E a data de publicação do aviso "1" não muda

  # RN5 - a exclusão remove o aviso do feed

  Cenário: RN5 - O aviso excluído sai do feed dos alunos
    Dado que existe o aviso "1" da trilha "10" publicado por "gestor1" com o texto "Reunião na segunda"
    E que o aluno "aluno1" tem vínculo "ativo" com a trilha de avisos "10"
    E que estou logado como o gestor "gestor1"
    Quando eu excluo o aviso "1"
    E que estou logado como o aluno "aluno1"
    E eu consulto o feed da trilha "10"
    Então o feed está vazio

  Cenário: RN5 - Excluir um aviso preserva os outros
    Dado que existe o aviso "1" da trilha "10" publicado por "gestor1" com o texto "Primeiro aviso"
    E que existe o aviso "2" da trilha "10" publicado por "gestor1" com o texto "Segundo aviso"
    E que estou logado como o gestor "gestor1"
    Quando eu excluo o aviso "1"
    E eu consulto o feed da trilha "10"
    Então o feed lista os avisos na ordem "2"

  # Iterator - o feed lista os avisos do mais recente ao mais antigo

  Cenário: O feed lista os avisos do mais recente ao mais antigo
    Dado que existe o aviso "1" da trilha "10" publicado por "gestor1" com o texto "Primeiro aviso"
    E que existe o aviso "2" da trilha "10" publicado por "gestor1" com o texto "Segundo aviso"
    E que existe o aviso "3" da trilha "10" publicado por "gestor1" com o texto "Terceiro aviso"
    E que estou logado como o gestor "gestor1"
    Quando eu consulto o feed da trilha "10"
    Então o feed lista os avisos na ordem "3, 2, 1"

  Cenário: O feed de uma trilha não inclui os avisos de outra
    Dado que a trilha de avisos "20" pertence ao gestor "gestor1"
    E que existe o aviso "1" da trilha "10" publicado por "gestor1" com o texto "Aviso da trilha 10"
    E que existe o aviso "2" da trilha "20" publicado por "gestor1" com o texto "Aviso da trilha 20"
    E que estou logado como o gestor "gestor1"
    Quando eu consulto o feed da trilha "10"
    Então o feed lista os avisos na ordem "1"
```
