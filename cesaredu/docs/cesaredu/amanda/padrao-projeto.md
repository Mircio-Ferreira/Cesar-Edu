# Padrões de projeto — Amanda Luz Chaves

**Padrão adotado:** Observer, para as três funcionalidades.
**Situação:** definido no projeto, ainda não implementado. Os nomes de classes são sugestões.
**Funcionalidades:** AMANDA-F1 (solicitação de trilhas), AMANDA-F2 (progresso das aulas) e AMANDA-F3 (avaliação do curso).

## Observer — reações a eventos do aluno

- Problema: um mesmo fato dispara várias consequências independentes. Registrar uma solicitação deve notificar o gestor. Concluir uma aula deve recalcular o percentual do curso, registrar o log diário e atualizar o streak. Enviar uma avaliação deve recalcular a média do curso. Se o serviço chamasse cada consequência diretamente, ele ficaria acoplado a todas elas.
- Participantes sugeridos:
  - Eventos (sujeito): `SolicitacaoRegistrada`, `AulaConcluida` e `AvaliacaoEnviada`.
  - Observadores: `NotificadorDeGestor`, `RecalculadorDeProgresso`, `RegistradorDeLogDeEstudo` e `RecalculadorDeMediaDoCurso`.
  - Publicador: o serviço de cada funcionalidade, que apenas avisa os observadores registrados.
- Módulos previstos: `dominio-cesaredu` para os eventos e `aplicacao` ou `infraestrutura` para os observadores.
- Benefício: o serviço não conhece quem reage ao evento, e novas reações entram sem alterar o fluxo principal.

## Uso em cada funcionalidade

| Funcionalidade | Evento | Observadores | Regras atendidas |
|---|---|---|---|
| AMANDA-F1 | `SolicitacaoRegistrada` | `NotificadorDeGestor` | RN03 (notificação automática ao gestor da trilha) |
| AMANDA-F2 | `AulaConcluida` | `RecalculadorDeProgresso`, `RegistradorDeLogDeEstudo` | RN02 (percentual e conclusão da matrícula) e RN03 (log diário e streak) |
| AMANDA-F3 | `AvaliacaoEnviada` | `RecalculadorDeMediaDoCurso` | RN03 (média e total de avaliações do curso) |

As regras de validação (F1 RN01 e RN02, F2 RN01 e F3 RN01 e RN02) ficam no serviço, antes de o evento ser publicado. O Observer só atua depois que a operação principal foi aceita.

## Por que não outros padrões

Strategy e Template Method já são usados pelo Gabriel. Iterator, Proxy e Decorator não resolvem um problema concreto das três funcionalidades: não há percurso de estruturas, controle de acesso a um objeto nem comportamento a ser acrescentado em volta de uma operação.
