# Cenários de teste — AMANDA-F3: Avaliação e feedback do curso pelo aluno

**Responsável:** Amanda Luz Chaves
**Funcionalidade:** [AMANDA-F3](../funcionalidades.md)
**Plano:** [plano de implementação](../plano/plano-de-implementacao-amanda.md)
**Situação:** cenários automatizados com Cucumber em `AvaliacaoCursoStepDefinitions`, sobre o `ContextoAluno` compartilhado com a F2. O Observer roda de ponta a ponta: o `AvaliacaoCursoServico` publica `AvaliacaoEnviada`, e o `RecalculadorDeMediaDoCurso` atualiza a média.

## Onde fica o arquivo executável

O Cucumber só lê o arquivo `.feature` do módulo de domínio, então a versão que executa fica em:

`dominio-cesaredu/src/test/resources/features/avaliacao-curso.feature`

Este documento reproduz o mesmo conteúdo para consulta. Ao alterar um cenário, altere o `.feature` e copie a mudança para cá.

## Rastreabilidade entre regras e cenários

| Regra | Cenários |
|---|---|
| RN1 — matrícula ativa | sem concluir aceita; concluída aceita; sem matrícula e inativa recusadas |
| RN2 — unicidade | reavaliar atualiza; alunos diferentes coexistem; outro curso não interfere |
| RN3 — média | primeira avaliação; média de dois alunos; editar recalcula sem mudar o total |
| Nota e comentário (decisão de projeto) | nota 0 e 6 recusadas (esquema); comentário em branco aceito; comentário de 1001 caracteres recusado |

## Pontos de atenção

- A especificação não define a faixa da nota (estrelas) nem se o comentário é obrigatório. Foi decidido, no projeto, que a nota vai de 1 a 5 e que o comentário é opcional, com até 1000 caracteres, e há cenários para esses limites.
- A matrícula concluída também avalia (RN1); só a matrícula inativa, ou a falta dela, impede.
- Não há cenário de exclusão da avaliação, porque a especificação não a prevê.

## Cenários (Gherkin)

```gherkin
# language: pt
Funcionalidade: Avaliar o curso e dar feedback
  Para ajudar a melhorar os cursos e orientar outros alunos
  Como aluno
  Quero atribuir nota e comentário a um curso em que estou matriculado,
  respeitando a matrícula ativa, a unicidade da avaliação e o recálculo da média

  Contexto:
    Dado que existe o curso "Licitações" sem avaliações
    E que sou o aluno "aluno1"

  # RN1 - exigência de matrícula ativa, sem exigir conclusão

  Cenário: RN1 - Aluno com matrícula ativa avalia o curso sem tê-lo concluído
    Dado que possuo matrícula ativa no curso "Licitações" sem tê-lo concluído
    Quando eu avalio o curso "Licitações" com nota 4 e o comentário "Conteúdo claro"
    Então a avaliação é registrada com sucesso

  Cenário: RN1 - Aluno com matrícula concluída avalia o curso
    Dado que concluí o curso "Licitações"
    Quando eu avalio o curso "Licitações" com nota 5 e o comentário "Excelente"
    Então a avaliação é registrada com sucesso

  Cenário: RN1 - Aluno sem matrícula não avalia o curso
    Dado que não possuo matrícula no curso "Licitações"
    Quando eu tento avaliar o curso "Licitações" com nota 4 e o comentário "Conteúdo claro"
    Então a operação é rejeitada porque é necessária matrícula ativa no curso
    E o curso "Licitações" continua sem avaliações

  Cenário: RN1 - Aluno com matrícula inativa não avalia o curso
    Dado que possuo matrícula inativa no curso "Licitações"
    Quando eu tento avaliar o curso "Licitações" com nota 4 e o comentário "Conteúdo claro"
    Então a operação é rejeitada porque é necessária matrícula ativa no curso

  # RN2 - uma avaliação por aluno por curso, com edição permitida

  Cenário: RN2 - Reavaliar o curso atualiza a avaliação existente
    Dado que possuo matrícula ativa no curso "Licitações"
    E que avaliei o curso "Licitações" com nota 3 e o comentário "Regular"
    Quando eu avalio o curso "Licitações" com nota 5 e o comentário "Melhorou muito"
    Então a minha avaliação do curso "Licitações" tem nota 5 e o comentário "Melhorou muito"
    E o curso "Licitações" possui 1 avaliação

  Cenário: RN2 - Avaliações de alunos diferentes coexistem no mesmo curso
    Dado que possuo matrícula ativa no curso "Licitações"
    E que o aluno "aluno2" avaliou o curso "Licitações" com nota 2 e o comentário "Fraco"
    Quando eu avalio o curso "Licitações" com nota 4 e o comentário "Bom"
    Então o curso "Licitações" possui 2 avaliações

  Cenário: RN2 - Avaliar outro curso não altera a avaliação do primeiro
    Dado que existe o curso "Contratos" sem avaliações
    E que possuo matrícula ativa nos cursos "Licitações" e "Contratos"
    E que avaliei o curso "Licitações" com nota 3 e o comentário "Regular"
    Quando eu avalio o curso "Contratos" com nota 5 e o comentário "Ótimo"
    Então a minha avaliação do curso "Licitações" tem nota 3 e o comentário "Regular"

  # RN3 - recálculo automático da nota média e do total de avaliações

  Cenário: RN3 - Primeira avaliação define a média e o total
    Dado que possuo matrícula ativa no curso "Licitações"
    Quando eu avalio o curso "Licitações" com nota 4 e o comentário "Bom"
    Então a nota média do curso "Licitações" é 4,0
    E o curso "Licitações" possui 1 avaliação

  Cenário: RN3 - Nova avaliação de outro aluno recalcula a média aritmética
    Dado que possuo matrícula ativa no curso "Licitações"
    E que o aluno "aluno2" avaliou o curso "Licitações" com nota 5 e o comentário "Ótimo"
    Quando eu avalio o curso "Licitações" com nota 2 e o comentário "Fraco"
    Então a nota média do curso "Licitações" é 3,5
    E o curso "Licitações" possui 2 avaliações

  Cenário: RN3 - Alterar a própria avaliação recalcula a média sem alterar o total
    Dado que possuo matrícula ativa no curso "Licitações"
    E que o aluno "aluno2" avaliou o curso "Licitações" com nota 5 e o comentário "Ótimo"
    E que avaliei o curso "Licitações" com nota 1 e o comentário "Ruim"
    Quando eu avalio o curso "Licitações" com nota 3 e o comentário "Regular"
    Então a nota média do curso "Licitações" é 4,0
    E o curso "Licitações" possui 2 avaliações

  # Nota em estrelas (1 a 5) e comentário opcional de até 1000 caracteres

  Esquema do Cenário: Nota fora do intervalo de 1 a 5 é recusada
    Dado que possuo matrícula ativa no curso "Licitações"
    Quando eu tento avaliar o curso "Licitações" com nota <nota> e o comentário "Conteúdo claro"
    Então a operação é rejeitada porque a nota deve estar entre 1 e 5
    E o curso "Licitações" continua sem avaliações

    Exemplos:
      | nota |
      | 0    |
      | 6    |

  Cenário: Comentário em branco é aceito, pois é opcional
    Dado que possuo matrícula ativa no curso "Licitações"
    Quando eu avalio o curso "Licitações" com nota 3 e o comentário ""
    Então a avaliação é registrada com sucesso

  Cenário: Comentário com mais de 1000 caracteres é recusado
    Dado que possuo matrícula ativa no curso "Licitações"
    Quando eu tento avaliar o curso "Licitações" com nota 3 e um comentário de 1001 caracteres
    Então a operação é rejeitada porque o comentário deve ter no máximo 1000 caracteres
    E o curso "Licitações" continua sem avaliações
```
