# Funcionalidades — Amanda Luz Chaves

**Perfil:** Aluno
**Fonte:** `docs/Funcionalidades-Grupo02.md`

## AMANDA-F1 — Solicitação de acesso a outras trilhas de aprendizagem pelo aluno (Fácil)

**Descrição:** O aluno (servidor público municipal) solicita acesso a trilhas de que ainda não participa, justificando o pedido. O sistema registra a solicitação para análise do gestor da trilha e gera uma notificação automática para ele. A decisão (aprovar ou rejeitar) é da ERIC-F3.

**Entidades:** Aluno, TrilhaDeAprendizagem, SolicitacaoAcessoTrilha, MatriculaTrilha, Notificacao, Gestor

**Regras de negócio**

- **RN 1 — Unicidade de solicitação pendente ou aprovada** *(Baixa)*: não permite nova solicitação se o aluno já tiver solicitação pendente para a trilha ou matrícula ativa nela. Solicitação já rejeitada não impede um novo pedido. O bloqueio é aplicado pelo serviço da solicitação de acesso, que a ERIC-F3 também usa.
- **RN 2 — Validação de justificativa obrigatória** *(Baixa)*: justificativa com mínimo de 10 e máximo de 500 caracteres válidos; impede envio em branco ou só com espaços.
- **RN 3 — Notificação automática ao gestor da trilha** *(Baixa)*: ao registrar a solicitação, emite uma notificação ao gestor responsável pela trilha solicitada. Solicitação recusada pelas regras não gera notificação.

## AMANDA-F2 — Progresso e consumo de aulas do curso pelo aluno (Média)

**Descrição:** O aluno se matricula no curso, consome conteúdos das aulas (vídeos, leituras, materiais), marca o progresso de cada aula e acompanha a evolução percentual. O sistema atualiza o status de conclusão do curso, registra logs diários de estudo e calcula dias consecutivos de estudo (streaks).

**Entidades:** Aluno, Curso, Aula, Matricula, ProgressoAula, LogEstudo

**Regras de negócio**

- **RN 1 — Obrigatoriedade de matrícula ativa para acesso ao curso** *(Baixa)*: só alunos com matrícula regular e ativa acessam conteúdos, consomem aulas ou registram progresso. A matrícula concluída mantém o acesso ao curso; só a matrícula inativa o bloqueia.
- **RN 2 — Atualização de progresso e recálculo do percentual de conclusão** *(Média)*: ao concluir uma aula, atualiza o status individual e recalcula o percentual do curso; ao atingir 100%, a matrícula passa a concluída.
- **RN 3 — Registro de log diário e contagem de ofensivas (streak)** *(Média)*: na primeira aula concluída do dia, salva o log de estudo e incrementa a contagem de dias consecutivos.
- **RN 4 — Matrícula no curso** *(Baixa)*: o aluno só se matricula em curso publicado e tem no máximo uma matrícula por curso. A matrícula começa ativa, com 0% de conclusão.
- **RN 5 — Matrícula restrita às trilhas do servidor** *(Média)*: o aluno só se matricula em curso cujo professor responsável tem vínculo com uma trilha em que o aluno tem matrícula ativa. Um aluno pode ter mais de uma trilha, por exemplo quando uma solicitação de acesso a outra trilha é aprovada. A lista de cursos disponíveis mostra só esses cursos.

## AMANDA-F3 — Avaliação e feedback do curso pelo aluno (Fácil)

**Descrição:** O aluno atribui nota (estrelas) e comentário a qualquer curso em que esteja matriculado, mesmo sem tê-lo concluído. A nota vai de 1 a 5 estrelas, e o comentário é opcional, com até 1000 caracteres. O sistema armazena a avaliação e atualiza a média geral do curso.

**Entidades:** Aluno, Curso, Matricula, AvaliacaoCurso

**Regras de negócio**

- **RN 1 — Exigência de matrícula ativa para avaliação** *(Baixa)*: o formulário está disponível a qualquer aluno com matrícula ativa, independentemente de ter concluído. A matrícula concluída também avalia; só a matrícula inativa, ou a falta de matrícula, impede.
- **RN 2 — Unicidade e permissão para edição de avaliação** *(Baixa)*: uma avaliação por aluno por curso; se já existir, permite atualizar nota e comentário.
- **RN 3 — Recálculo automático da nota média do curso** *(Baixa)*: após envio ou alteração, recalcula a média aritmética das notas de todas as avaliações do curso e atualiza o total de avaliações exibido no catálogo. Alterar a própria avaliação muda a média, mas não o total.
