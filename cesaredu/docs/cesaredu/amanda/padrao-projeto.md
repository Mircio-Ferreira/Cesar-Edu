# Padrões de projeto — Amanda Luz Chaves

**Padrão adotado:** Observer, para as três funcionalidades.
**Situação:** implementado nas três funcionalidades (domínio, testes, banco, infraestrutura, backend, chamadas à API e telas do front). Os testes da AMANDA-F3 passaram no Maven.
**Funcionalidades:** AMANDA-F1 (solicitação de trilhas), AMANDA-F2 (progresso das aulas) e AMANDA-F3 (avaliação do curso).

## Observer — reações a eventos do aluno

- Problema: um mesmo fato dispara várias consequências independentes. Registrar uma solicitação deve notificar o gestor. Concluir uma aula deve recalcular o percentual do curso, registrar o log diário e atualizar o streak. Enviar uma avaliação deve recalcular a média do curso. Se o serviço chamasse cada consequência diretamente, ele ficaria acoplado a todas elas.
- Participantes:
  - Contrato: `IObservador<E>` (`getTipoEvento` e `notificar`) e `PublicadorDeEventos`, no pacote `cesar.edu.cesaredu.dominio.cesaredu.evento`.
  - Eventos (sujeito): `AulaConcluida` (F2) e `SolicitacaoRegistrada` (F1); `AvaliacaoEnviada` (F3).
  - Observadores: `RecalculadorDeProgresso` e `RegistradorDeLogDeEstudo` (F2) e `NotificadorDeGestor` (F1); `RecalculadorDeMediaDoCurso` (F3).
  - Publicador: o serviço da funcionalidade, que entrega o evento ao `PublicadorDeEventos`. Na F2, é o `ProgressoAulaServico.concluirAula`. Na F3, é o `AvaliacaoCursoServico.avaliar`. Na F1, é o `SolicitacaoAcessoTrilhaServico.solicitar`, que já existia na ERIC-F3 e ganhou, por uma alteração só aditiva, a publicação do evento depois de gravar o pedido.
- Onde ficou: tudo no `dominio-cesaredu`. Os observadores ficaram no domínio, e não em `aplicacao` ou `infraestrutura` como se previu, porque aplicam regras de negócio (RN02 e RN03). Fora do domínio, eles deixariam o modelo anêmico.
- Por que uma ação própria: o D5 não oferece gancho depois de `incluir` e `alterar`. Por isso o evento é publicado em uma ação adicional (`concluirAula`), logo depois de gravar.
- Registro: o D5 registra sozinho só serviços e repositórios. A classe `AprendizagemConfiguracao` (módulo `ui-backend`) cria os observadores e o publicador.
- Transação: os observadores rodam na mesma transação da requisição. Se um falhar, a conclusão da aula inteira é desfeita.
- Benefício: o serviço não conhece quem reage ao evento, e novas reações entram sem alterar o fluxo principal.

## Uso em cada funcionalidade

| Funcionalidade | Evento | Observadores | Regras atendidas |
|---|---|---|---|
| AMANDA-F1 (implementada) | `SolicitacaoRegistrada` | `NotificadorDeGestor` | RN03 (notificação automática ao gestor da trilha) |
| AMANDA-F2 (implementada) | `AulaConcluida` | `RecalculadorDeProgresso`, `RegistradorDeLogDeEstudo` | RN02 (percentual e conclusão da matrícula) e RN03 (log diário e streak) |
| AMANDA-F3 (implementada) | `AvaliacaoEnviada` | `RecalculadorDeMediaDoCurso` | RN03 (média e total de avaliações do curso) |

As regras de validação (F1 RN01 e RN02, F2 RN01 e F3 RN01 e RN02) ficam no serviço, antes de o evento ser publicado. O Observer só atua depois que a operação principal foi aceita.

## Fluxo da F2

```
ProgressoAulaServico.concluirAula(curso, aula)
  ├─ valida (matrícula ativa, aula do curso, aula ainda não concluída)
  ├─ grava ProgressoAula
  └─ PublicadorDeEventos.publicar(AulaConcluida)
        ├─ RecalculadorDeProgresso    → percentual; em 100% a matrícula vira CONCLUIDA
        └─ RegistradorDeLogDeEstudo   → log do dia, se for a primeira aula do dia
```

A sequência de dias consecutivos (streak) não é guardada em coluna própria: a `SequenciaDeEstudo` a calcula a partir das datas dos logs de estudo. Os testes Cucumber ligam os observadores reais ao publicador, então o Observer é testado de ponta a ponta.

## Fluxo da F1

```
SolicitacaoAcessoTrilhaServico.solicitar(trilha, justificativa)
  ├─ valida a justificativa (10 a 500 caracteres), o servidor, a trilha, o pedido pendente e a matrícula ativa
  ├─ grava SolicitacaoAcessoTrilha (pendente)
  └─ PublicadorDeEventos.publicar(SolicitacaoRegistrada)
        └─ NotificadorDeGestor → grava a Notificacao para o gestor da trilha
```

A validação roda antes de gravar, então pedido recusado (justificativa inválida ou duplicidade) nunca publica o evento e não notifica ninguém. A notificação diz o nome do servidor e o da trilha. Os cenários Cucumber da F1 usam um contexto próprio, com o publicador e o `NotificadorDeGestor` reais, para testar o Observer de ponta a ponta.

## Fluxo da F3

```
AvaliacaoCursoServico.avaliar(curso, nota, comentario)
  ├─ valida (servidor, matrícula ativa ou concluída no curso, nota de 1 a 5, comentário de até 1000 caracteres)
  ├─ cria a AvaliacaoCurso da matrícula ou, se já existe, a atualiza (uma por aluno e curso)
  └─ PublicadorDeEventos.publicar(AvaliacaoEnviada)
        └─ RecalculadorDeMediaDoCurso → soma e conta as avaliações do curso e grava o ResumoAvaliacaoCurso (média e total)
```

A média é a aritmética de todas as avaliações do curso, e editar a própria avaliação a recalcula sem mudar o total. O `ResumoAvaliacaoCurso` é o lado de leitura: o catálogo lê a média pronta, em vez de recalculá-la a cada consulta. Os cenários Cucumber ligam o `RecalculadorDeMediaDoCurso` real ao publicador, e no backend ele é registrado na `AprendizagemConfiguracao`.

## Por que não outros padrões

Strategy e Template Method já são usados pelo Gabriel. Iterator, Proxy e Decorator não resolvem um problema concreto das três funcionalidades: não há percurso de estruturas, controle de acesso a um objeto nem comportamento a ser acrescentado em volta de uma operação.
