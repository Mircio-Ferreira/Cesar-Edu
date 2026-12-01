# Cenários de teste BDD — Eric Gonçalves Albuquerque

## ERIC-F1 — Dashboard analítico do gestor

Os cenários em português estão em [dashboard-analitico.feature](features/dashboard-analitico.feature). A cobertura automatizada disponível para esta funcionalidade está nos testes MockMvc do backend; os cenários ainda não possuem StepDefinitions Cucumber.

| Regra | Cenário positivo | Cenário negativo |
|---|---|---|
| RN1 — Escopo do gestor | Consulta dados das próprias trilhas | Tentativa de consultar trilha de outro gestor é recusada |
| RN2 — Visualizações salvas | Filtros e meta persistem para reuso | Visualizações de outro gestor não aparecem |
| RN3 — Auditoria | Consulta registra filtros, instante e duração | Histórico de outro gestor não aparece |
| RN4 — Meta mensal | Horas concluídas são comparadas com a meta | Sem conclusões no mês, horas exibidas são zero |
| RN5 — Acompanhamento individual | Mostra status, avanço e nota final | Servidores fora do escopo não aparecem |
| RN6 — Homologação | Lista solicitações pendentes das próprias trilhas | Perfil sem papel de gestor não acessa a fila |
| RN7 — Estagnação | Atividade ausente por mais de 15 dias sinaliza servidor | Atividade recente não sinaliza servidor |
| RN8 — Aprovação inicial | Nota mínima na primeira tentativa conta como aprovação | Aprovação apenas em tentativa posterior não conta |
| RN9 — Métricas por curso | Exibe média final e reprovação | Curso sem tentativas mantém percentuais em zero |
| RN10 — Evasão e comparativos | Compara todas as trilhas do gestor, mesmo com filtro de trilha | Trilhas de outros gestores ficam excluídas |

Limitações conhecidas: o modelo atual não guarda prazo de conclusão do curso, então a taxa de evasão ainda usa inatividade superior a 15 dias como estimativa; a visualização salva persiste filtros e meta, mas não permite personalizar ordenação ou layout. Ambos os pontos precisam de decisão/modelagem antes de serem considerados cobertura completa da regra.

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
