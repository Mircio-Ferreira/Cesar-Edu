# Cenários de teste BDD — Eric Gonçalves Albuquerque

## ERIC-F2 — Cadastro de contas de professores e servidores

Os cenários estão distribuídos por agregado: [professor.feature](../../../dominio-cesaredu/src/test/resources/features/professor.feature) e [matricula-trilha.feature](../../../dominio-cesaredu/src/test/resources/features/matricula-trilha.feature).

| Regra | Cenário positivo | Cenário negativo |
|---|---|---|
| RN1 — Permissão exclusiva do gestor ativo e escopo da própria trilha | Gestor ativo cadastra professor/servidor na trilha sob sua responsabilidade | Gestor inativo ou gestor de outra trilha não cadastra |
| RN2 — CPF e e-mail únicos globalmente | Cadastro com CPF e e-mail ainda não utilizados | CPF ou e-mail já usado por conta de qualquer perfil impede o cadastro |
| RN3 — Credencial provisória e primeiro acesso | Primeiro acesso exige troca da senha e libera navegação após a troca | Senha provisória não libera navegação antes da troca obrigatória |
| RN4 — Vínculo permanente do professor | Professor é associado à trilha no cadastro | Alterar a trilha ou excluir o vínculo é recusado e mantém a associação |
| RN5 — Conta e matrícula do servidor | Cadastro cria conta provisória e matrícula ativa; gestor desativa sem apagar o histórico | Matrícula não pode ser reativada, transferida ou excluída; cadastro não autorizado não cria conta nem matrícula |

Cada regra tem cenários de sucesso e rejeição. A autorização fora da trilha e a duplicidade de identidade também verificam que nenhuma matrícula/vinculação parcial é persistida.

## ERIC-F3 — Homologação de solicitações de acesso

Os cenários estão em [solicitacao-acesso-trilha.feature](../../../dominio-cesaredu/src/test/resources/features/solicitacao-acesso-trilha.feature).

| Regra | Cenário positivo | Cenário negativo |
|---|---|---|
| RN1 — Fila limitada às solicitações pendentes das trilhas do gestor | Gestor consulta somente a pendência destinada à sua trilha | Usuário sem papel de gestor não consulta a fila; pedidos de outras trilhas ou já decididos não aparecem |
| RN2 — Parecer mínimo no indeferimento | Rejeição com parecer de pelo menos 10 caracteres | Parecer curto mantém a solicitação pendente |
| RN3 — Aprovação cria matrícula ativa | Solicitação aprovada cria matrícula ativa para o servidor | Gestor de outra trilha não aprova nem cria matrícula |
| RN4 — Decisão irreversível e bloqueio de duplicidade | Solicitação é permitida quando não há pendência ou matrícula ativa | Bloqueia nova solicitação com pendência/matrícula ativa e impede nova decisão após aprovação ou rejeição |

Os cenários de autorização e duplicidade também verificam que uma operação negada não cria matrícula.
