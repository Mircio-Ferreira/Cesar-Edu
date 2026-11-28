# Padrões de projeto — Eric Gonçalves Albuquerque

**Padrão adotado:** Proxy, para as três funcionalidades.
**Situação:** definido no projeto, ainda não implementado. Os nomes de classes são sugestões.
**Funcionalidades:** ERIC-F1 (dashboard analítico), ERIC-F2 (cadastro de professores) e ERIC-F3 (homologação de solicitações).

## Proxy — proteção de acesso e de alteração

- Problema: as regras do gestor são sobre quem pode acessar e o que pode ser alterado. O gestor só vê as trilhas sob sua responsabilidade. Só gestor ativo cadastra professor. O vínculo professor–trilha não pode ser alterado nem excluído. Uma solicitação decidida não pode ser reaberta. Espalhar essas verificações pelos serviços as torna fáceis de esquecer.
- Participantes sugeridos:
  - Interface comum (sujeito): por exemplo `IDashboardServico`, `IVinculoProfessorTrilhaRepositorio` e `ISolicitacaoAcessoTrilhaRepositorio`.
  - Objeto real: a implementação que faz o trabalho, sem verificar permissões.
  - Proxy de proteção: `DashboardProtegido`, `VinculoProfessorTrilhaProtegido` e `SolicitacaoAcessoProtegida`, que conferem a regra e só então repassam a chamada ao objeto real.
- Módulos previstos: `dominio-cesaredu` para as interfaces e `infraestrutura` para o objeto real e os proxies.
- Benefício: a regra de acesso fica garantida por construção. Quem usa a interface não consegue pular a verificação, e o objeto real continua simples.

## Uso em cada funcionalidade

| Funcionalidade | Proxy | O que ele garante | Regras atendidas |
|---|---|---|---|
| ERIC-F1 | `DashboardProtegido` | consulta só dados de trilhas e servidores do gestor logado | RN01 (escopo restrito ao gestor responsável) |
| ERIC-F2 | `VinculoProfessorTrilhaProtegido` | aceita a inclusão, rejeita atualização e exclusão; só gestor ativo cadastra | RN01 (permissão do gestor) e RN04 (vínculo irrevogável) |
| ERIC-F3 | `SolicitacaoAcessoProtegida` | só o gestor da trilha decide; rejeita nova decisão sobre solicitação já decidida | RN01 (solicitações das trilhas do gestor) e RN04 (decisão irreversível) |

As demais regras (cálculo dos indicadores, unicidade de CPF e e-mail, senha provisória, justificativa mínima e matrícula automática) ficam nos serviços de domínio. O proxy cuida só do acesso e da imutabilidade.

## Por que não outros padrões

Strategy e Template Method já são usados pelo Gabriel. O Decorator serviria para a auditoria das consultas (F1 RN03), mas não cobre o cadastro nem a homologação. Observer e Iterator não resolvem um problema concreto de acesso ou de imutabilidade.
