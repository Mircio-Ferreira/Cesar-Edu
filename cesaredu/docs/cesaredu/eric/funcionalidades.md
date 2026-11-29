# Funcionalidades — Eric Gonçalves Albuquerque

**Perfil:** Gestor da trilha
**Fonte:** `docs/Funcionalidades-Grupo02.md`

## ERIC-F1 — Dashboard analítico de métricas, indicadores e filtros interativos do gestor (Alta)

**Descrição:** Permite que o gestor da trilha visualize indicadores analíticos consolidados de desempenho e engajamento da sua equipe/secretaria, aplicando filtros dinâmicos (período, curso, secretaria e status) e gravando visualizações salvas e registros de auditoria de consultas.

**Entidades:** Gestor, TrilhaDeAprendizagem, Curso, Servidor, MatriculaTrilha, MatriculaCurso, AvaliacaoQuiz, PesquisaSatisfacao, DashboardConfigGestor, DashboardLogConsulta

**Regras de negócio**

- **RN 1 — Visibilidade e escopo restrito ao gestor responsável** *(Baixa)*: o gestor vê apenas dados e métricas das trilhas e servidores sob sua responsabilidade direta, isolando dados entre secretarias e órgãos municipais.
- **RN 2 — Persistência de filtros e visualizações personalizadas** *(Média)*: permite salvar preferências de filtros, ordenações e layouts do dashboard e resgatá-las nos acessos seguintes.
- **RN 3 — Registro de auditoria de consultas analíticas** *(Baixa)*: toda atualização, filtro ou consulta grava um log com parâmetros pesquisados, identificador do usuário e tempo de resposta.
- **RN 4 — Indicador de progresso coletivo e meta da secretaria** *(Média)*: barra de progresso com o total de horas de capacitação concluídas pelos servidores no mês, comparado à meta definida pela liderança.
- **RN 5 — Tabela de acompanhamento individualizado da equipe** *(Média)*: lista nominal dos servidores supervisionados com status por curso (Não Iniciado, Em Andamento, Concluído), percentual de avanço na trilha e nota final acumulada.
- **RN 6 — Fila de homologação em tempo real** *(Baixa)*: destaca a contagem e a listagem das solicitações de acesso pendentes, com navegação rápida ao módulo de aprovação.
- **RN 7 — Alerta de estagnação de servidores** *(Média)*: sinaliza servidores ativos que não fazem login ou não avançam nos conteúdos há mais de 15 dias consecutivos.
- **RN 8 — Taxa de conclusão e aprovação na primeira tentativa** *(Alta)*: percentual de servidores que atingem a nota mínima já na primeira tentativa da avaliação final do curso.
- **RN 9 — Média geral de notas e índice de reprovação por curso** *(Média)*: média aritmética das notas finais por curso e percentual de tentativas abaixo do mínimo, sinalizando cursos de dificuldade atípica ou material insuficiente.
- **RN 10 — Taxa de evasão e desempenho comparativo entre trilhas** *(Alta)*: percentual de abandono de cursos antes da conclusão no prazo, comparando engajamento, média de notas e satisfação entre trilhas.

## ERIC-F2 — Cadastro de contas de professores e servidores da trilha (Fácil)

**Descrição:** Permite que o gestor cadastre professores vinculados à sua trilha e servidores matriculados nela. O cadastro gera uma conta com credencial provisória, que deve ser alterada no primeiro acesso. O vínculo professor–trilha é fixo e permanente; a matrícula do servidor é criada ativa e pode somente ser desativada pelo gestor responsável, sem exclusão ou reativação, seguindo o fluxo de solicitações de acesso da ERIC-F3.

**Entidades:** Gestor, Professor, Servidor, TrilhaDeAprendizagem, VinculoProfessorTrilha, MatriculaTrilha, Usuario

**Regras de negócio**

- **RN 1 — Permissão exclusiva do gestor da trilha** *(Baixa)*: apenas gestores ativos cadastram e vinculam professores ou servidores às suas próprias trilhas.
- **RN 2 — Unicidade de CPF e e-mail no cadastro** *(Baixa)*: impede o cadastro de professor ou servidor com CPF ou e-mail já existente para qualquer perfil.
- **RN 3 — Credencial provisória e indicador de primeiro acesso** *(Baixa)*: ao criar qualquer uma das contas, gera senha provisória e marca a alteração obrigatória como pendente; no primeiro login exige nova senha antes de liberar a navegação.
- **RN 4 — Atribuição fixa e irrevogável à trilha** *(Média)*: o vínculo é permanente; o sistema bloqueia alteração ou exclusão após a confirmação do cadastro.
- **RN 5 — Cadastro e desativação de matrícula de servidor** *(Baixa)*: o gestor ativo pode cadastrar um servidor na própria trilha; a conta recebe credencial provisória e a matrícula é criada ativa. O gestor responsável pode desativá-la, preservando o histórico; não pode reativá-la, transferi-la para outra trilha ou excluí-la. Isso não substitui nem reabre solicitações de acesso da ERIC-F3.

## ERIC-F3 — Gestão e homologação de solicitações de acesso interdisciplinar a outras trilhas (Fácil)

**Descrição:** O gestor visualiza a fila de pedidos de servidores para ingressar em trilhas fora da sua secretaria nativa e pode homologar (aprovar) ou indeferir (rejeitar). A aprovação gera matrícula automática na trilha; o indeferimento exige justificativa textual.

**Entidades:** Gestor, Servidor, TrilhaDeAprendizagem, SolicitacaoAcessoTrilha, MatriculaTrilha

**Regras de negócio**

- **RN 1 — Exibição de solicitações pendentes de análise** *(Baixa)*: o painel mostra somente solicitações direcionadas às trilhas do gestor com status pendente.
- **RN 2 — Justificativa obrigatória no indeferimento** *(Baixa)*: rejeitar exige parecer textual com no mínimo 10 caracteres.
- **RN 3 — Homologação e criação automática de matrícula** *(Média)*: ao aprovar, muda o status para aprovado e cria matrícula ativa do servidor na trilha, liberando acesso imediato aos cursos.
- **RN 4 — Irreversibilidade da decisão e bloqueio de solicitações duplicadas** *(Baixa)*: a decisão não pode ser reaberta; bloqueia novo pedido do mesmo servidor para a mesma trilha se houver pedido pendente ou matrícula ativa.
