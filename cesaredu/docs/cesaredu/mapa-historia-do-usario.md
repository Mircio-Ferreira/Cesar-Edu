# Mapa de História do Usuário (User Story Mapping)

## 1. Objetivo do produto

Desenvolver a plataforma de formação contínua CESAR EDU (Conecta Recife), que permita aos servidores públicos municipais (alunos) acessar trilhas de aprendizagem, estudar cursos, fazer provas e acompanhar o próprio progresso, aos professores gerenciar os cursos e aos gestores vincular professores às trilhas, homologar acessos e acompanhar a evolução das suas equipes.

## 2. Estrutura do mapa

O mapa é lido de cima para baixo e da esquerda para a direita:

```text
        👤 Persona                         👤 Persona
 ┌──────────────────────┐   │   ┌──────────────────────┐
 │      Atividade 1     │   │   │      Atividade 2     │     ← Backbone
 └──────────────────────┘   │   └──────────────────────┘
 ┌──────┐┌──────┐┌──────┐   │   ┌──────┐┌──────┐┌──────┐
 │  T   ││  T   ││  T   │   │   │  T   ││  T   ││  T   │     ← Tarefas
 └──────┘└──────┘└──────┘   │   └──────┘└──────┘└──────┘
────────────────────────────┼─────────────────────────────
 ┌──────┐┌──────┐┌──────┐   │   ┌──────┐┌──────┐┌──────┐
 │  H   ││  H   ││  H   │   │   │  H   ││  H   ││  H   │     ← Histórias
 └──────┘└──────┘└──────┘   │   └──────┘└──────┘└──────┘
```

- **Persona**: quem realiza a atividade.
- **Atividade**: grande objetivo do usuário; o conjunto das atividades forma o backbone.
- **Tarefas**: passos da atividade, lado a lado, na ordem em que o usuário os realiza.
- **Linha horizontal**: separa o backbone (atividades e tarefas) das histórias.
- **Histórias**: ficam abaixo da tarefa à qual pertencem, na mesma coluna.
- **Linha vertical**: separa uma atividade da outra.

## 3. Backbone 

| # | Atividade | Persona |
|---|---|---|
| 1 | Vincular professores à trilha | Gestor, Professor |
| 2 | Gerenciar curso | Professor |
| 3 | Gerenciar módulo | Professor |
| 4 | Gerenciar aula | Professor |
| 5 | Solicitar e homologar acesso à trilha | Aluno, Gestor |
| 6 | Estudar | Aluno, Professor |
| 7 | Fazer a prova | Aluno |
| 8 | Avaliar o curso | Aluno |
| 9 | Publicar avisos | Gestor, Aluno |
| 10 | Acompanhar indicadores | Gestor |

## 4. User Story Map

![Mapa de História do Usuário](imagens/mapa-historia-do-usuario.png)

### Atividade 1 — Vincular professores à trilha

👤 **Persona:** Gestor, Professor

| **Tarefas** | Cadastrar professor | Vincular professor à trilha | Evitar cadastro duplicado | Receber senha provisória | Trocar senha no primeiro acesso |
|---|---|---|---|---|---|
| **Histórias** | Como gestor, quero cadastrar um professor com nome, CPF e e-mail para que ele tenha acesso à plataforma. | Como gestor, quero vincular o professor à minha trilha para que ele crie cursos nela. | Como gestor, quero ser avisado quando o CPF ou o e-mail já estiver cadastrado para evitar contas duplicadas. | Como professor, quero receber uma senha provisória para fazer o primeiro acesso. | Como professor, quero definir uma nova senha no primeiro acesso para proteger minha conta. |

### Atividade 2 — Gerenciar curso

👤 **Persona:** Professor

| **Tarefas** | Criar curso | Consultar meus cursos | Editar curso | Arquivar curso | Excluir curso | Cadastrar prova | Definir nota de corte | Editar prova | Excluir prova |
|---|---|---|---|---|---|---|---|---|---|
| **Histórias** | Como professor, quero criar um curso com título, descrição e situação para disponibilizá-lo na trilha. | Como professor, quero consultar os cursos pelos quais sou responsável para acompanhá-los. | Como professor, quero editar os dados e a situação do meu curso para mantê-lo atualizado. | Como professor, quero arquivar um curso com matrículas ou progresso para preservar o histórico dos alunos. | Como professor, quero excluir um curso sem histórico para remover o que não será usado. | Como professor, quero cadastrar questões de múltipla escolha com gabarito para avaliar os alunos. | Como professor, quero definir uma nota de corte acima de 50% para estabelecer o critério de aprovação. | Como professor, quero editar a prova sem afetar as tentativas já feitas para manter os resultados anteriores válidos. | Como professor, quero excluir a prova do meu curso para substituí-la por outra. |

### Atividade 3 — Gerenciar módulo

👤 **Persona:** Professor

| **Tarefas** | Criar módulo | Ordenar módulos | Editar módulo | Excluir módulo |
|---|---|---|---|---|
| **Histórias** | Como professor, quero criar módulos no meu curso para organizar as aulas. | Como professor, quero definir a posição dos módulos para guiar a sequência de estudo. | Como professor, quero editar o título e a descrição do módulo para corrigir informações. | Como professor, quero excluir um módulo sem aulas para limpar a estrutura do curso. |

### Atividade 4 — Gerenciar aula

👤 **Persona:** Professor

| **Tarefas** | Criar aula | Editar aula | Excluir aula | Desativar aula | Adicionar material | Editar material | Excluir material |
|---|---|---|---|---|---|---|---|
| **Histórias** | Como professor, quero criar aulas com duração e conteúdo em um módulo para ensinar o tema. | Como professor, quero editar o conteúdo, a duração e a posição da aula para mantê-la atualizada. | Como professor, quero excluir uma aula sem progresso para retirá-la do curso. | Como professor, quero desativar uma aula com progresso para preservar o histórico dos alunos. | Como professor, quero anexar arquivos ou links a uma aula para complementar o estudo. | Como professor, quero alterar o título, o tipo ou a referência do material para corrigi-lo. | Como professor, quero excluir um material para que ele deixe de ser disponibilizado. |

### Atividade 5 — Solicitar e homologar acesso à trilha

👤 **Persona:** Aluno, Gestor

| **Tarefas** | Solicitar acesso à trilha | Justificar a solicitação | Receber notificação de solicitação | Consultar solicitações pendentes | Homologar solicitação | Indeferir solicitação |
|---|---|---|---|---|---|---|
| **Histórias** | Como aluno, quero solicitar acesso a uma trilha de outra secretaria para ampliar minha formação. | Como aluno, quero escrever uma justificativa para explicar ao gestor por que quero participar da trilha. | Como gestor, quero ser notificado de novas solicitações para analisá-las rapidamente. | Como gestor, quero ver as solicitações pendentes das minhas trilhas para decidir sobre elas. | Como gestor, quero aprovar uma solicitação para que o aluno seja matriculado automaticamente na trilha. | Como gestor, quero indeferir uma solicitação com um parecer para explicar ao aluno o motivo da recusa. |

### Atividade 6 — Estudar

👤 **Persona:** Aluno, Professor

| **Tarefas** | Consultar cursos da trilha | Navegar por módulos e aulas | Assistir à aula | Baixar materiais | Concluir aula | Ver progresso do curso | Comentar dúvida na aula | Responder dúvidas | Editar meu comentário | Excluir meu comentário |
|---|---|---|---|---|---|---|---|---|---|---|
| **Histórias** | Como aluno, quero ver os cursos publicados das minhas trilhas para escolher o que estudar. | Como aluno, quero ver os módulos e as aulas na ordem definida para seguir a sequência do curso. | Como aluno, quero acessar o conteúdo da aula para aprender o tema. | Como aluno, quero visualizar ou baixar os materiais da aula para estudar fora da plataforma. | Como aluno, quero marcar uma aula como concluída para registrar meu avanço. | Como aluno, quero ver o percentual concluído do curso para saber quanto falta. | Como aluno, quero publicar dúvidas na aula para esclarecer o conteúdo. | Como professor, quero responder às dúvidas dos alunos com destaque de professor para orientá-los. | Como aluno ou professor, quero editar meus comentários para corrigir o que escrevi. | Como aluno ou professor, quero excluir meus comentários e suas respostas para remover discussões que não fazem mais sentido. |

### Atividade 7 — Fazer a prova

👤 **Persona:** Aluno

| **Tarefas** | Fazer a prova | Ver resultado da prova | Refazer prova |
|---|---|---|---|
| **Histórias** | Como aluno, quero responder à prova do curso para avaliar meu aprendizado. | Como aluno, quero ver minha nota e se fui aprovado para saber se atingi o critério do curso. | Como aluno, quero refazer a prova quando não atingir a nota de corte para ter uma nova chance de aprovação. |

### Atividade 8 — Avaliar o curso

👤 **Persona:** Aluno

| **Tarefas** | Dar nota ao curso | Comentar a avaliação | Alterar minha avaliação | Ver média do curso |
|---|---|---|---|---|
| **Histórias** | Como aluno, quero dar uma nota em estrelas ao curso para registrar minha opinião. | Como aluno, quero escrever um comentário na avaliação para detalhar minha experiência. | Como aluno, quero alterar minha avaliação para refletir uma nova opinião sobre o curso. | Como aluno, quero ver a nota média e o total de avaliações do curso para conhecer a opinião de outros alunos. |

### Atividade 9 — Publicar avisos

👤 **Persona:** Gestor, Aluno

| **Tarefas** | Publicar aviso | Pesquisar avisos | Editar aviso | Excluir aviso | Ler avisos da trilha |
|---|---|---|---|---|---|
| **Histórias** | Como gestor, quero publicar um aviso no feed da trilha para comunicar informações aos alunos. | Como gestor, quero pesquisar os avisos publicados para encontrar um comunicado anterior. | Como gestor, quero editar um aviso, com a indicação de "editado", para corrigir informações. | Como gestor, quero excluir um aviso para retirá-lo do feed dos alunos. | Como aluno, quero ver os avisos das minhas trilhas no feed para ficar informado. |

### Atividade 10 — Acompanhar indicadores

👤 **Persona:** Gestor

| **Tarefas** | Filtrar o dashboard | Salvar visualização | Ver progresso coletivo | Acompanhar a equipe | Ver fila de homologação | Ver alertas de estagnação | Ver aprovação na 1ª tentativa | Ver média e reprovação por curso | Comparar evasão entre trilhas |
|---|---|---|---|---|---|---|---|---|---|
| **Histórias** | Como gestor, quero filtrar o dashboard por período, curso, secretaria e status para analisar um recorte específico. | Como gestor, quero salvar meus filtros e o layout do dashboard para reutilizá-los nos próximos acessos. | Como gestor, quero ver as horas de capacitação concluídas no mês comparadas à meta para avaliar a secretaria. | Como gestor, quero ver o status, o avanço e a nota de cada aluno para acompanhar a equipe individualmente. | Como gestor, quero ver a quantidade de solicitações pendentes para acessar a aprovação rapidamente. | Como gestor, quero ser alertado sobre alunos sem atividade há mais de 15 dias para incentivá-los a retomar. | Como gestor, quero ver o percentual de alunos aprovados na primeira tentativa para medir a eficácia dos cursos. | Como gestor, quero ver a média de notas e o índice de reprovação de cada curso para identificar cursos difíceis. | Como gestor, quero comparar evasão, notas e satisfação entre trilhas para priorizar melhorias. |

## 5. Resumo dos elementos

| Elemento | Definição |
|---|---|
| **Persona** | Usuário que realiza a atividade (aluno, professor ou gestor). |
| **Backbone** | Representa a jornada principal do usuário e suas grandes atividades. |
| **Atividades (Activities)** | Grandes objetivos que o usuário deseja alcançar. |
| **Tarefas (User Tasks)** | Ações realizadas pelo usuário dentro de cada atividade. |
| **Histórias (User Stories)** | Descrevem as necessidades do usuário, geralmente no formato: Como [usuário], quero [ação] para [objetivo]. |
