# Funcionalidades — Plataforma de Formação Contínua para Servidores Públicos (CESAR EDU / Conecta Recife)

**Instituição:** C.E.S.A.R School — Ciência da Computação (Turma A)
**Disciplina:** Projetos 5 / Engenharia de Requisitos de Software
**Equipe (Grupo 02):** Amanda Luz Chaves, Eric Gonçalves Albuquerque, Gabriel Aniceto de Sousa Alencar Barros, Mircio Ferreira dos Santos Neto

## Índice geral

| ID | Funcionalidade | Membro | Perfil | Complexidade |
|----|----------------|--------|--------|--------------|
| ERIC-F1 | Dashboard analítico de métricas, indicadores e filtros interativos do gestor | Eric | Gestor | Alta |
| ERIC-F2 | Cadastro de contas de professores e servidores da trilha | Eric | Gestor | Fácil |
| ERIC-F3 | Gestão e homologação de solicitações de acesso interdisciplinar a outras trilhas | Eric | Gestor | Fácil |
| AMANDA-F1 | Solicitação de acesso a outras trilhas de aprendizagem pelo aluno | Amanda | Aluno | Fácil |
| AMANDA-F2 | Progresso e consumo de aulas do curso pelo aluno | Amanda | Aluno | Média |
| AMANDA-F3 | Avaliação e feedback do curso pelo aluno | Amanda | Aluno | Fácil |
| GABRIEL-F1 | Gerenciamento de Cursos | Gabriel | Professor / Servidor | Fácil |
| GABRIEL-F2 | Gerenciamento de Módulos | Gabriel | Professor / Servidor | Fácil |
| GABRIEL-F3 | Gerenciamento de Aulas | Gabriel | Professor / Servidor | Fácil |
| GABRIEL-F4 | Gerenciamento de Materiais de Estudo | Gabriel | Professor / Servidor | Fácil |
| MIRCIO-F1 | Gestão de provas de avaliação do curso | Mircio | Professor | Média |
| MIRCIO-F2 | Gestão de comentários, dúvidas e respostas na aula | Mircio | Aluno / Professor | Fácil |
| MIRCIO-F3 | Gestão de avisos e notificações do gestor para alunos da trilha | Mircio | Gestor | Fácil |

---

# 👤 Eric Gonçalves Albuquerque — Perfil Gestor da Trilha

## ERIC-F1 — Dashboard analítico de métricas, indicadores e filtros interativos do gestor (Alta)

**Descrição:** Permite que o gestor da trilha visualize indicadores analíticos consolidados de desempenho e engajamento da sua equipe/secretaria, aplicando filtros dinâmicos (período, curso, secretaria e status) e alterando a estrutura do banco de dados em tempo de execução através da gravação de visualizações salvas e registros de auditoria de consultas.

**Entidades:** Gestor, TrilhaDeAprendizagem, Curso, Servidor, MatriculaTrilha, MatriculaCurso, AvaliacaoQuiz, PesquisaSatisfacao, DashboardConfigGestor, DashboardLogConsulta

### Regras de negócio

- **RN 1 — Visibilidade e escopo restrito ao gestor responsável** *(Baixa)*
  O gestor vê apenas dados e métricas das trilhas e servidores sob sua responsabilidade direta, isolando dados entre secretarias e órgãos municipais.
  *Consultas:* verificar se a trilha ou servidor consultado está associado ao ID do gestor logado.
- **RN 2 — Persistência de filtros e visualizações personalizadas (Custom Views)** *(Média)*
  Permite salvar preferências de filtros, ordenações e layouts do dashboard, resgatando a visualização nos acessos seguintes.
  *Consultas:* verificar se o gestor possui configuração salva e atualizar/inserir o registro na tabela de preferências do dashboard.
- **RN 3 — Registro de auditoria de consultas analíticas** *(Baixa)*
  Toda atualização, filtro ou consulta no dashboard grava automaticamente um log com parâmetros pesquisados, identificador do usuário e tempo de resposta.
  *Consultas:* inserir registro na tabela de logs de auditoria com ID do gestor, parâmetros e timestamp.
- **RN 4 — Indicador de progresso coletivo e meta da secretaria** *(Média)*
  Barra de progresso com o total de horas de capacitação concluídas pelos servidores no mês, comparado à meta definida pela liderança.
  *Consultas:* somatório das cargas horárias dos cursos concluídos pelos servidores do gestor no mês vigente.
- **RN 5 — Tabela de acompanhamento individualizado da equipe** *(Média)*
  Lista nominal dos servidores supervisionados com status por curso (Não Iniciado, Em Andamento, Concluído), percentual de avanço na trilha e nota final acumulada.
  *Consultas:* dados cadastrais dos servidores e status das matrículas em cursos e trilhas associadas ao gestor.
- **RN 6 — Fila de homologação em tempo real** *(Baixa)*
  Destaca contagem e listagem das solicitações de acesso a outras trilhas pendentes, com navegação rápida ao módulo de aprovação.
  *Consultas:* total de solicitações com status pendente nas trilhas sob gestão do usuário logado.
- **RN 7 — Alerta de estagnação de servidores** *(Média)*
  Sinaliza servidores ativos que não fazem login ou não avançam nos conteúdos há mais de 15 dias consecutivos.
  *Consultas:* data do último acesso/progresso do servidor, filtrando diferença superior a 15 dias.
- **RN 8 — Taxa de conclusão e aprovação na primeira tentativa** *(Alta)*
  Percentual de servidores que atingem a nota mínima já na primeira tentativa da avaliação final do curso.
  *Consultas:* tentativas de provas dos alunos; proporção de aprovações com número da tentativa = 1.
- **RN 9 — Média geral de notas e índice de reprovação por curso** *(Média)*
  Média aritmética das notas finais por curso e percentual de tentativas abaixo do mínimo, sinalizando cursos de dificuldade atípica ou material insuficiente.
  *Consultas:* notas das avaliações para calcular média e percentual de exames abaixo do limite de corte.
- **RN 10 — Taxa de evasão e desempenho comparativo entre trilhas** *(Alta)*
  Percentual de abandono de cursos antes da conclusão no prazo, comparando engajamento, média de notas e satisfação entre trilhas.
  *Consultas:* histórico de matrículas ativas vs. canceladas/expiradas por curso, com agrupamento comparativo entre trilhas.

## ERIC-F2 — Cadastro de contas de professores e servidores da trilha (Fácil)

**Descrição:** Permite que o gestor cadastre professores vinculados à sua trilha e servidores matriculados nela. O cadastro gera uma conta com credencial provisória que deve ser obrigatoriamente alterada no primeiro acesso. O vínculo professor–trilha é fixo e permanente; a matrícula do servidor é criada ativa e pode somente ser desativada pelo gestor responsável, sem exclusão ou reativação, seguindo o fluxo de solicitações de acesso da ERIC-F3.

**Entidades:** Gestor, Professor, Servidor, TrilhaDeAprendizagem, VinculoProfessorTrilha, MatriculaTrilha, Usuario

### Regras de negócio

- **RN 1 — Permissão exclusiva do gestor da trilha** *(Baixa)*
  Apenas gestores ativos podem cadastrar e vincular professores ou servidores às suas próprias trilhas.
  *Consultas:* verificar se o ID do usuário logado é um gestor com status ativo.
- **RN 2 — Unicidade de CPF e e-mail no cadastro** *(Baixa)*
  Impede cadastro de professor ou servidor com CPF ou e-mail já existente para qualquer perfil.
  *Consultas:* verificar se já existe usuário com o mesmo CPF ou e-mail.
- **RN 3 — Credencial provisória e indicador de primeiro acesso** *(Baixa)*
  Ao criar qualquer uma das contas, gera senha provisória e marca a alteração obrigatória como pendente; no primeiro login exige nova senha antes de liberar a navegação.
  *Consultas:* inserir usuário e professor com a flag de senha provisória = verdadeira.
- **RN 4 — Atribuição fixa e irrevogável à trilha** *(Média)*
  O vínculo é permanente; o sistema bloqueia alteração ou exclusão após a confirmação do cadastro.
  *Consultas:* inserir a associação ID professor × ID trilha, rejeitando UPDATE/DELETE nessa tabela.
- **RN 5 — Cadastro e desativação de matrícula de servidor** *(Baixa)*
  O gestor ativo pode cadastrar um servidor na própria trilha; a conta recebe credencial provisória e a matrícula é criada ativa. O gestor responsável pode desativá-la, preservando o histórico; não pode reativá-la, transferi-la para outra trilha ou excluí-la. Isso não substitui nem reabre solicitações de acesso da ERIC-F3.
  *Consultas:* inserir usuário e matrícula ativa para servidor × trilha, após validar o escopo do gestor; desativar a matrícula sem removê-la.

## ERIC-F3 — Gestão e homologação de solicitações de acesso interdisciplinar a outras trilhas (Fácil)

**Descrição:** O gestor visualiza a fila de pedidos de servidores para ingressar em trilhas fora da sua secretaria nativa e pode homologar (aprovar) ou indeferir (rejeitar). A aprovação gera matrícula automática na trilha; o indeferimento exige justificativa textual.

**Entidades:** Gestor, Servidor, TrilhaDeAprendizagem, SolicitacaoAcessoTrilha, MatriculaTrilha

### Regras de negócio

- **RN 1 — Exibição de solicitações pendentes de análise** *(Baixa)*
  O painel mostra somente solicitações direcionadas às trilhas do gestor com status pendente.
  *Consultas:* solicitações associadas ao ID do gestor logado com status = pendente.
- **RN 2 — Justificativa obrigatória no indeferimento** *(Baixa)*
  Rejeitar exige parecer textual com no mínimo 10 caracteres.
  *Consultas:* atualizar a solicitação para rejeitado, gravando justificativa e data da decisão.
- **RN 3 — Homologação e criação automática de matrícula** *(Média)*
  Ao aprovar, muda o status para aprovado e cria matrícula ativa do servidor na trilha, liberando acesso imediato aos cursos.
  *Consultas:* atualizar status para aprovado e inserir registro ativo na tabela de matrículas da trilha.
- **RN 4 — Irreversibilidade da decisão e bloqueio de solicitações duplicadas** *(Baixa)*
  A decisão não pode ser reaberta/alterada; bloqueia novo pedido do mesmo servidor para a mesma trilha se houver pedido pendente ou matrícula ativa.
  *Consultas:* verificar solicitação pendente ou matrícula ativa antes de abrir novo pedido.

---

# 👤 Amanda Luz Chaves — Perfil Aluno

## AMANDA-F1 — Solicitação de acesso a outras trilhas de aprendizagem pelo aluno (Fácil)

**Descrição:** O aluno (servidor público municipal) solicita inscrição em trilhas de outras secretarias, justificando o pedido. O sistema registra a solicitação para análise do gestor e gera notificação automatizada para a liderança responsável.

**Entidades:** Aluno, TrilhaDeAprendizagem, SolicitacaoTrilha, Notificacao, Gestor

### Regras de negócio

- **RN 1 — Unicidade de solicitação pendente ou aprovada** *(Baixa)*
  Não permite nova solicitação se já houver solicitação pendente ou matrícula/vínculo ativo na trilha.
  *Consultas:* existência de solicitação pendente/aprovada para o ID do aluno e ID da trilha.
- **RN 2 — Validação de justificativa obrigatória** *(Baixa)*
  Justificativa com mínimo de 10 e máximo de 500 caracteres válidos; impede envio em branco ou só com espaços.
  *Consultas:* não requer (validação de formulário/string).
- **RN 3 — Notificação automática ao gestor da trilha** *(Baixa)*
  Ao registrar a solicitação, emite automaticamente notificação ao gestor responsável pela secretaria da trilha.
  *Consultas:* ID do gestor responsável pela trilha solicitada.

## AMANDA-F2 — Progresso e consumo de aulas do curso pelo aluno (Média)

**Descrição:** O aluno se matricula no curso, consome conteúdos das aulas (vídeos, leituras, materiais), marca o progresso de cada aula e acompanha a evolução percentual. O sistema atualiza o status de conclusão do curso, registra logs diários de estudo e calcula dias consecutivos de estudo (streaks).

**Entidades:** Aluno, Curso, Aula, Matricula, ProgressoAula, LogEstudo

### Regras de negócio

- **RN 1 — Obrigatoriedade de matrícula ativa para acesso ao curso** *(Baixa)*
  Só alunos com matrícula regular e ativa acessam conteúdos, consomem aulas ou registram progresso.
  *Consultas:* matrícula com status ativo do usuário logado para o curso da aula.
- **RN 2 — Atualização de progresso e recálculo do percentual de conclusão** *(Média)*
  Ao concluir uma aula, atualiza o status individual e recalcula o percentual do curso; ao atingir 100%, a matrícula passa a concluída.
  *Consultas:* total de aulas do curso e quantidade de aulas concluídas pelo aluno.
- **RN 3 — Registro de log diário e contagem de ofensivas (Streak)** *(Média)*
  Na primeira aula concluída do dia, salva o log de estudo e incrementa a contagem de dias consecutivos.
  *Consultas:* verificar se já existe log de estudo do aluno na data atual.

## AMANDA-F3 — Avaliação e feedback do curso pelo aluno (Fácil)

**Descrição:** O aluno atribui nota (estrelas) e comentário a qualquer curso em que esteja matriculado, mesmo sem tê-lo concluído. O sistema armazena a avaliação e atualiza a média geral do curso.

**Entidades:** Aluno, Curso, Matricula, AvaliacaoCurso

### Regras de negócio

- **RN 1 — Exigência de matrícula ativa para avaliação** *(Baixa)*
  O formulário está disponível a qualquer aluno com matrícula ativa, independentemente de ter concluído.
  *Consultas:* matrícula ativa do usuário no curso.
- **RN 2 — Unicidade e permissão para edição de avaliação** *(Baixa)*
  Uma avaliação por aluno por curso; se já existir, permite atualizar nota e comentário.
  *Consultas:* verificar se o aluno já possui avaliação para o curso.
- **RN 3 — Recálculo automático da nota média do curso** *(Baixa)*
  Após envio/alteração, recalcula a média aritmética e atualiza o total de avaliações exibido no catálogo.
  *Consultas:* todas as notas do curso e quantidade total de avaliações.

---

# 👤 Gabriel Aniceto de Sousa Alencar Barros — Perfil Professor / Servidor

## GABRIEL-F1 — Gerenciamento de Cursos (Fácil)

**Descrição:** O professor realiza o CRUD completo dos cursos pelos quais é responsável; o servidor consulta e visualiza os cursos disponíveis para seu acesso.

**Entidades:** Professor, Servidor, Curso

### Regras de negócio

- **RN 1 — Criação de curso** *(Fácil)*
  O professor cria curso informando os campos obrigatórios; todo curso deve ter um professor responsável.
  *Consultas:* validar professor; inserir curso; buscar curso criado.
- **RN 2 — Consulta e visualização de cursos** *(Fácil)*
  O professor consulta os próprios cursos; o servidor visualiza os cursos publicados aos quais tem permissão, com informações principais e estrutura.
  *Consultas:* curso por ID; cursos por professor; cursos publicados; permissão do servidor.
- **RN 3 — Atualização de curso** *(Fácil)*
  Somente o professor responsável edita informações, status e demais dados.
  *Consultas:* buscar curso; verificar professor responsável; atualizar registro.
- **RN 4 — Exclusão ou arquivamento de curso** *(Fácil)*
  Curso sem histórico pode ser excluído; com matrículas, progresso ou certificados deve ser arquivado.
  *Consultas:* buscar curso; verificar relacionamentos; excluir ou atualizar status para ARQUIVADO.

## GABRIEL-F2 — Gerenciamento de Módulos (Fácil)

**Descrição:** O professor realiza o CRUD completo dos módulos que estruturam seus cursos; o servidor visualiza os módulos dos cursos aos quais tem acesso.

**Entidades:** Professor, Servidor, Curso, Módulo

### Regras de negócio

- **RN 1 — Criação de módulo** *(Fácil)*
  Somente dentro de cursos pelos quais o professor é responsável; todo módulo tem um curso associado.
  *Consultas:* buscar curso; validar professor responsável; inserir módulo.
- **RN 2 — Consulta e visualização de módulos** *(Fácil)*
  O professor consulta e organiza; o servidor visualiza os módulos de cursos com permissão, respeitando a ordem definida.
  *Consultas:* módulo por ID; módulos por curso e ordem; verificar acesso do servidor ao curso.
- **RN 3 — Atualização de módulo** *(Fácil)*
  O professor edita título, descrição e posição do módulo no curso.
  *Consultas:* buscar módulo; validar curso e professor; atualizar módulo.
- **RN 4 — Exclusão de módulo** *(Fácil)*
  Módulo sem conteúdo pode ser excluído; com aulas, o sistema impede a exclusão ou exige tratamento dos registros relacionados.
  *Consultas:* buscar módulo; verificar aulas vinculadas; excluir quando permitido.

## GABRIEL-F3 — Gerenciamento de Aulas (Fácil)

**Descrição:** O professor realiza o CRUD completo das aulas dos módulos dos seus cursos; o servidor acessa e visualiza as aulas liberadas.

**Entidades:** Professor, Servidor, Curso, Módulo, Aula

### Regras de negócio

- **RN 1 — Criação de aula** *(Fácil)*
  Toda aula pertence a um módulo existente e o professor deve ser responsável pelo curso do módulo.
  *Consultas:* buscar módulo; buscar curso; validar professor; inserir aula.
- **RN 2 — Consulta e visualização de aulas** *(Fácil)*
  O professor consulta as aulas do módulo; o servidor visualiza as aulas de cursos com acesso, seguindo a ordem do módulo.
  *Consultas:* aula por ID; aulas por módulo e posição; verificar acesso do servidor ao curso.
- **RN 3 — Atualização de aula** *(Fácil)*
  O professor responsável altera título, descrição, duração, conteúdo e posição.
  *Consultas:* buscar aula; validar propriedade do curso; atualizar registro.
- **RN 4 — Exclusão de aula** *(Fácil)*
  Aula sem histórico de progresso pode ser excluída; havendo registros de servidores, preserva o histórico com exclusão lógica ou desativação.
  *Consultas:* buscar aula; verificar progresso vinculado; excluir ou desativar.

## GABRIEL-F4 — Gerenciamento de Materiais de Estudo (Fácil)

**Descrição:** O professor realiza o CRUD completo de materiais associados às aulas; o servidor acessa e visualiza os materiais dos cursos liberados para ele.

**Entidades:** Professor, Servidor, Curso, Módulo, Aula, Material

### Regras de negócio

- **RN 1 — Criação de material** *(Fácil)*
  Somente em aulas dos seus cursos; o material deve ter tipo e referência válida.
  *Consultas:* buscar aula; validar professor responsável; inserir material.
- **RN 2 — Consulta e visualização de materiais** *(Fácil)*
  O professor consulta os materiais das suas aulas; o servidor visualiza ou baixa (quando permitido) os materiais dos cursos com acesso.
  *Consultas:* material por ID; materiais por aula; verificar matrícula/permissão do servidor.
- **RN 3 — Atualização de material** *(Fácil)*
  O professor altera título, descrição, tipo, arquivo ou link, desde que responsável pelo curso.
  *Consultas:* buscar material; verificar aula, curso e professor; atualizar registro.
- **RN 4 — Exclusão de material** *(Fácil)*
  O professor remove materiais das suas aulas; após a exclusão o conteúdo não é mais disponibilizado aos servidores.
  *Consultas:* buscar material; validar professor responsável; excluir registro e, se necessário, remover arquivo do armazenamento.

*Protótipos de UI: o PDF do Gabriel inclui telas (Trilhas do servidor, Meus cursos, modais de novo/editar curso, arquivar curso, módulos, aulas, materiais e comentários).*

---

# 👤 Mircio Ferreira dos Santos Neto — Perfis Professor, Aluno e Gestor

## MIRCIO-F1 — Gestão de provas de avaliação do curso (Média)

**Descrição:** O professor cadastra, pesquisa, altera e exclui provas de múltipla escolha com gabaritos e critérios de aprovação, garantindo a integridade histórica dos exames aplicados.

**Entidades:** Curso, Prova, Questão, Alternativa, Gabarito, TentativaDeProva

### Regras de negócio

- **RN 1 — Estrutura mínima obrigatória de questões e alternativas** *(Média)*
  Prova com ao menos 1 questão; cada questão com no mínimo 2 alternativas e exatamente 1 correta no gabarito.
  *Consultas:* não requer (validação de integridade dos dados enviados).
- **RN 2 — Limite mínimo para nota de corte de aprovação** *(Baixa)*
  A nota de corte deve ser superior a 50% (igual ou inferior é proibido).
  *Consultas:* se a prova já existir, consultar o valor anterior.
- **RN 3 — Validação contínua de requisitos mínimos na edição** *(Média)*
  Ao editar, revalida as regras de criação; não salva se a prova ficar sem questões, com questões de menos de 2 alternativas/sem correta, ou com nota de corte ≤ 50%.
  *Consultas:* estado atual da prova.
- **RN 4 — Efeito não retroativo da alteração da nota de corte** *(Média)*
  A nova nota vale apenas para tentativas futuras; tentativas passadas mantêm o resultado calculado na época.
  *Consultas:* nenhuma (o percentual exigido é gravado em TentativaDeProva).
- **RN 5 — Unicidade de prova por curso** *(Baixa)*
  No máximo uma prova por curso; bloqueia criação de uma segunda.
  *Consultas:* `COUNT(Prova) > 0` para o ID do curso.
- **RN 6 — Autoria e permissão de gestão de prova restrita ao professor do curso** *(Baixa)*
  Só o professor responsável/criador do curso cria, visualiza, edita ou exclui a prova; não manipula provas de outros instrutores.
  *Consultas:* ID do professor logado = ID do instrutor do curso.

**Protótipo:** [Figma](https://www.figma.com/files/team/1420508059409608470/recents-and-sharing/recently-viewed?fuid=1420508057173953503)

## MIRCIO-F2 — Gestão de comentários, dúvidas e respostas na aula (Fácil)

**Descrição:** Alunos matriculados e o professor do curso publicam comentários e respostas encadeadas em cada aula, com destaque visual para interações do professor, validação de edição pelo autor e exclusão em cascata de tópicos e respostas.

**Entidades:** Aluno, Professor, Curso, Aula, Matrícula, Comentário (auto-relacionamento: comentário pai e respostas filhas)

### Regras de negócio

- **RN 1 — Permissão de acesso e interação no fórum da aula** *(Média)*
  Só o professor responsável ou aluno com matrícula ativa no curso publica; sem vínculo, bloqueia.
  *Consultas:* usuário = professor criador do curso da aula OU matrícula ativa para usuário × curso.
- **RN 2 — Validação de conteúdo não vazio do comentário** *(Baixa)*
  Mínimo de 1 caractere válido, sem apenas espaços, e limite máximo (ex.: 1.000 caracteres).
  *Consultas:* não requer.
- **RN 3 — Destaque visual e identificação de autoridade do professor** *(Baixa)*
  Mensagens do professor responsável recebem selo "Professor" e fundo destacado.
  *Consultas:* ID do autor = ID do professor do curso ao buscar mensagens da aula.
- **RN 4 — Permissão exclusiva para edição de mensagens** *(Baixa)*
  Só o autor edita sua publicação; mensagens alteradas exibem indicador "editado".
  *Consultas:* ID do usuário logado = ID do autor do comentário.
- **RN 5 — Exclusão em cascata de comentários e respostas** *(Média)*
  Usuário exclui apenas os próprios comentários; ao excluir um comentário pai, todas as respostas são removidas em cascata.
  *Consultas:* verificar autoria e buscar respostas por `comentario_pai_id`.

## MIRCIO-F3 — Gestão de avisos e notificações do gestor para alunos da trilha (Fácil)

**Descrição:** O gestor da trilha cria, pesquisa, altera e exclui comunicados e avisos em formato de feed direcionado aos alunos (servidores) vinculados às suas trilhas.

**Entidades:** Gestor, Aluno, TrilhaDeAprendizagem, Notificacao

### Regras de negócio

- **RN 1 — Permissão de criação e gestão restrita ao gestor da trilha** *(Baixa)*
  Apenas o gestor responsável pela trilha cria, edita ou exclui avisos dela.
  *Consultas:* ID do gestor logado = responsável cadastrado na TrilhaDeAprendizagem.
- **RN 2 — Validação de conteúdo não vazio do aviso** *(Baixa)*
  Mínimo de 1 caractere válido e limite máximo (ex.: 2.000 caracteres).
  *Consultas:* não requer.
- **RN 3 — Visibilidade do feed restrita aos alunos da trilha** *(Média)*
  O aviso é exibido exclusivamente a alunos com vínculo ativo na trilha.
  *Consultas:* registro ativo em VinculoTrilha para a trilha da Notificacao.
- **RN 4 — Permissão de edição pelo autor e sinalização de histórico** *(Média)*
  O gestor pode editar o aviso; o feed é atualizado e exibe "editado" com a data da última atualização, mantendo a regra de criação do texto.
  *Consultas:* ID do usuário logado = gestor criador da Notificacao.
- **RN 5 — Exclusão de mensagem do feed** *(Baixa)*
  Excluir remove permanentemente o aviso da visualização dos alunos.
  *Consultas:* localizar as mensagens do feed para encontrar a que será excluída.

**Protótipo:** [Figma — Feed de Aviso à Comunidade da trilha](https://www.figma.com/design/9CYrgtsUtnemqfzsqeg1jY/Feed-de-Aviso-a-Comunidade-da-trilha?node-id=2-297&t=CdagvXBkOl1GTywc-0)
