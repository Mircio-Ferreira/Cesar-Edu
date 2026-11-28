# Mapa de História do Usuário (User Story Mapping)

## 1. Objetivo do produto

Desenvolver a plataforma de formação contínua CESAR EDU (Conecta Recife), que permita aos servidores públicos municipais (alunos) acessar trilhas de aprendizagem, estudar cursos, fazer provas e acompanhar o próprio progresso, aos professores gerenciar os cursos e aos gestores vincular professores às trilhas, homologar acessos e acompanhar a evolução das suas equipes.

## 2. Backbone (Coluna vertebral)

Representa a jornada principal do usuário, composta pelas grandes atividades necessárias para alcançar seu objetivo.

1. Vincular professores à trilha
2. Gerenciar curso
3. Gerenciar módulo
4. Gerenciar aula
5. Solicitar e homologar acesso à trilha
6. Estudar
7. Fazer a prova
8. Avaliar o curso
9. Publicar avisos
10. Acompanhar indicadores

## 3. User Story Map

As atividades são divididas em tarefas e, posteriormente, em histórias de usuário.

| **Backbone (Atividades)** | Vincular professores à trilha | Gerenciar curso | Gerenciar módulo | Gerenciar aula | Solicitar e homologar acesso à trilha | Estudar | Fazer a prova | Avaliar o curso | Publicar avisos | Acompanhar indicadores |
|---|---|---|---|---|---|---|---|---|---|---|
| **Tarefas do usuário** | Cadastrar professor | Criar curso | Criar módulo | Criar aula | Solicitar acesso à trilha | Consultar cursos da trilha | Fazer a prova | Dar nota ao curso | Publicar aviso | Filtrar o dashboard |
|  | Vincular professor à trilha | Consultar meus cursos | Ordenar módulos | Editar aula | Justificar a solicitação | Navegar por módulos e aulas | Ver resultado da prova | Comentar a avaliação | Pesquisar avisos | Salvar visualização |
|  | Evitar cadastro duplicado | Editar curso | Editar módulo | Excluir aula | Receber notificação de solicitação | Assistir à aula | Refazer prova | Alterar minha avaliação | Editar aviso | Ver progresso coletivo |
|  | Receber senha provisória | Arquivar curso | Excluir módulo | Desativar aula | Consultar solicitações pendentes | Baixar materiais |  | Ver média do curso | Excluir aviso | Acompanhar a equipe |
|  | Trocar senha no primeiro acesso | Excluir curso |  | Adicionar material | Homologar solicitação | Concluir aula |  |  | Ler avisos da trilha | Ver fila de homologação |
|  |  | Cadastrar prova |  | Editar material | Indeferir solicitação | Ver progresso do curso |  |  |  | Ver alertas de estagnação |
|  |  | Definir nota de corte |  | Excluir material |  | Comentar dúvida na aula |  |  |  | Ver aprovação na 1ª tentativa |
|  |  | Editar prova |  |  |  | Responder dúvidas |  |  |  | Ver média e reprovação por curso |
|  |  | Excluir prova |  |  |  | Editar meu comentário |  |  |  | Comparar evasão entre trilhas |
|  |  |  |  |  |  | Excluir meu comentário |  |  |  |  |
| **User Stories** | Como gestor, quero cadastrar um professor com nome, CPF e e-mail para que ele tenha acesso à plataforma. | Como professor, quero criar um curso com título, descrição e situação para disponibilizá-lo na trilha. | Como professor, quero criar módulos no meu curso para organizar as aulas. | Como professor, quero criar aulas com duração e conteúdo em um módulo para ensinar o tema. | Como aluno, quero solicitar acesso a uma trilha de outra secretaria para ampliar minha formação. | Como aluno, quero ver os cursos publicados das minhas trilhas para escolher o que estudar. | Como aluno, quero responder à prova do curso para avaliar meu aprendizado. | Como aluno, quero dar uma nota em estrelas ao curso para registrar minha opinião. | Como gestor, quero publicar um aviso no feed da trilha para comunicar informações aos alunos. | Como gestor, quero filtrar o dashboard por período, curso, secretaria e status para analisar um recorte específico. |
|  | Como gestor, quero vincular o professor à minha trilha para que ele crie cursos nela. | Como professor, quero consultar os cursos pelos quais sou responsável para acompanhá-los. | Como professor, quero definir a posição dos módulos para guiar a sequência de estudo. | Como professor, quero editar o conteúdo, a duração e a posição da aula para mantê-la atualizada. | Como aluno, quero escrever uma justificativa para explicar ao gestor por que quero participar da trilha. | Como aluno, quero ver os módulos e as aulas na ordem definida para seguir a sequência do curso. | Como aluno, quero ver minha nota e se fui aprovado para saber se atingi o critério do curso. | Como aluno, quero escrever um comentário na avaliação para detalhar minha experiência. | Como gestor, quero pesquisar os avisos publicados para encontrar um comunicado anterior. | Como gestor, quero salvar meus filtros e o layout do dashboard para reutilizá-los nos próximos acessos. |
|  | Como gestor, quero ser avisado quando o CPF ou o e-mail já estiver cadastrado para evitar contas duplicadas. | Como professor, quero editar os dados e a situação do meu curso para mantê-lo atualizado. | Como professor, quero editar o título e a descrição do módulo para corrigir informações. | Como professor, quero excluir uma aula sem progresso para retirá-la do curso. | Como gestor, quero ser notificado de novas solicitações para analisá-las rapidamente. | Como aluno, quero acessar o conteúdo da aula para aprender o tema. | Como aluno, quero refazer a prova quando não atingir a nota de corte para ter uma nova chance de aprovação. | Como aluno, quero alterar minha avaliação para refletir uma nova opinião sobre o curso. | Como gestor, quero editar um aviso, com a indicação de "editado", para corrigir informações. | Como gestor, quero ver as horas de capacitação concluídas no mês comparadas à meta para avaliar a secretaria. |
|  | Como professor, quero receber uma senha provisória para fazer o primeiro acesso. | Como professor, quero arquivar um curso com matrículas ou progresso para preservar o histórico dos alunos. | Como professor, quero excluir um módulo sem aulas para limpar a estrutura do curso. | Como professor, quero desativar uma aula com progresso para preservar o histórico dos alunos. | Como gestor, quero ver as solicitações pendentes das minhas trilhas para decidir sobre elas. | Como aluno, quero visualizar ou baixar os materiais da aula para estudar fora da plataforma. |  | Como aluno, quero ver a nota média e o total de avaliações do curso para conhecer a opinião de outros alunos. | Como gestor, quero excluir um aviso para retirá-lo do feed dos alunos. | Como gestor, quero ver o status, o avanço e a nota de cada aluno para acompanhar a equipe individualmente. |
|  | Como professor, quero definir uma nova senha no primeiro acesso para proteger minha conta. | Como professor, quero excluir um curso sem histórico para remover o que não será usado. |  | Como professor, quero anexar arquivos ou links a uma aula para complementar o estudo. | Como gestor, quero aprovar uma solicitação para que o aluno seja matriculado automaticamente na trilha. | Como aluno, quero marcar uma aula como concluída para registrar meu avanço. |  |  | Como aluno, quero ver os avisos das minhas trilhas no feed para ficar informado. | Como gestor, quero ver a quantidade de solicitações pendentes para acessar a aprovação rapidamente. |
|  |  | Como professor, quero cadastrar questões de múltipla escolha com gabarito para avaliar os alunos. |  | Como professor, quero alterar o título, o tipo ou a referência do material para corrigi-lo. | Como gestor, quero indeferir uma solicitação com um parecer para explicar ao aluno o motivo da recusa. | Como aluno, quero ver o percentual concluído do curso para saber quanto falta. |  |  |  | Como gestor, quero ser alertado sobre alunos sem atividade há mais de 15 dias para incentivá-los a retomar. |
|  |  | Como professor, quero definir uma nota de corte acima de 50% para estabelecer o critério de aprovação. |  | Como professor, quero excluir um material para que ele deixe de ser disponibilizado. |  | Como aluno, quero publicar dúvidas na aula para esclarecer o conteúdo. |  |  |  | Como gestor, quero ver o percentual de alunos aprovados na primeira tentativa para medir a eficácia dos cursos. |
|  |  | Como professor, quero editar a prova sem afetar as tentativas já feitas para manter os resultados anteriores válidos. |  |  |  | Como professor, quero responder às dúvidas dos alunos com destaque de professor para orientá-los. |  |  |  | Como gestor, quero ver a média de notas e o índice de reprovação de cada curso para identificar cursos difíceis. |
|  |  | Como professor, quero excluir a prova do meu curso para substituí-la por outra. |  |  |  | Como aluno ou professor, quero editar meus comentários para corrigir o que escrevi. |  |  |  | Como gestor, quero comparar evasão, notas e satisfação entre trilhas para priorizar melhorias. |
|  |  |  |  |  |  | Como aluno ou professor, quero excluir meus comentários e suas respostas para remover discussões que não fazem mais sentido. |  |  |  |  |

## 4. Resumo dos elementos

| Elemento | Definição |
|---|---|
| **Backbone** | Representa a jornada principal do usuário e suas grandes atividades. |
| **Atividades (Activities)** | Grandes objetivos que o usuário deseja alcançar. |
| **Tarefas (User Tasks)** | Ações realizadas pelo usuário dentro de cada atividade. |
| **Histórias (User Stories)** | Descrevem as necessidades do usuário, geralmente no formato: Como [usuário], quero [ação] para [objetivo]. |


