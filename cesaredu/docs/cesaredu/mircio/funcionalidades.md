# Funcionalidades — Mircio Ferreira dos Santos Neto

**Perfil:** Professor, Aluno e Gestor
**Fonte:** `docs/Funcionalidades-Grupo02.md`

## Perfis Professor, Aluno e Gestor — Mircio Ferreira dos Santos Neto

## MIRCIO-F1 — Gestão de provas de avaliação do curso (Média)

**Descrição:** O professor cadastra, pesquisa, altera e exclui provas de múltipla escolha com gabaritos e critérios de aprovação, garantindo a integridade histórica dos exames aplicados.

**Entidades:** Curso, Prova, Questão, Alternativa, Gabarito, TentativaDeProva, RespostaDaTentativa

**Regras de negócio**

- **RN 1 — Estrutura mínima obrigatória de questões e alternativas** *(Média)*: prova com ao menos 1 questão; cada questão com no mínimo 2 alternativas e exatamente 1 correta no gabarito.
- **RN 2 — Limite mínimo para nota de corte de aprovação** *(Baixa)*: a nota de corte deve ser superior a 50%; igual ou inferior é proibido.
- **RN 3 — Validação contínua de requisitos mínimos na edição** *(Média)*: ao editar, revalida as regras de criação; não salva se a prova ficar sem questões, com questões de menos de 2 alternativas ou sem correta, ou com nota de corte igual ou inferior a 50%.
- **RN 4 — Efeito não retroativo da alteração da nota de corte** *(Média)*: a nova nota vale apenas para tentativas futuras; tentativas passadas mantêm o resultado calculado na época.
- **RN 5 — Unicidade de prova por curso** *(Baixa)*: no máximo uma prova por curso; bloqueia a criação de uma segunda.
- **RN 6 — Autoria e permissão de gestão de prova restrita ao professor do curso** *(Baixa)*: só o professor responsável pelo curso cria, visualiza, edita ou exclui a prova; não manipula provas de outros instrutores.
- **RN 7 — Realização da prova pelo servidor matriculado** *(Média)*: só o servidor com matrícula no curso (ativa ou concluída) realiza a prova, a qualquer momento e quantas vezes quiser. Cada tentativa recebe o número seguinte ao da última. A prova que o servidor lê não traz o gabarito.
- **RN 8 — Tentativa completa e correção pelo sistema** *(Média)*: a tentativa só é aceita com exatamente uma alternativa marcada em cada questão da prova. O sistema corrige pelo gabarito vigente: nota = acertos ÷ questões × 100 (arredondada para baixo), e a tentativa é aprovada quando a nota é maior ou igual à nota de corte vigente (RN 4).
- **RN 9 — Revisão da tentativa pelo próprio servidor** *(Baixa)*: a tentativa guarda o enunciado, a alternativa marcada e a alternativa correta de cada questão, de modo que a revisão não muda se o professor editar a prova depois. Só o servidor autor da tentativa a revê.

**Protótipo:** [Figma](https://www.figma.com/files/team/1420508059409608470/recents-and-sharing/recently-viewed?fuid=1420508057173953503)

## MIRCIO-F2 — Gestão de comentários, dúvidas e respostas na aula (Fácil)

**Descrição:** Alunos matriculados e o professor do curso publicam comentários e respostas em cada aula. Um comentário pode ter várias respostas, mas uma resposta não pode ser respondida (um único nível). Há destaque visual para interações do professor, validação de edição pelo autor e exclusão em cascata das respostas.

**Entidades:** Aluno, Professor, Curso, Aula, Matrícula, Comentário (auto-relacionamento: comentário pai e respostas filhas, em um único nível)

**Regras de negócio**

- **RN 1 — Permissão de acesso e interação no fórum da aula** *(Média)*: só o professor responsável ou o aluno com matrícula ativa no curso publica; sem vínculo, bloqueia.
- **RN 2 — Validação de conteúdo não vazio do comentário** *(Baixa)*: mínimo de 1 caractere válido, sem apenas espaços, e limite máximo (ex.: 1.000 caracteres).
- **RN 3 — Destaque visual e identificação de autoridade do professor** *(Baixa)*: mensagens do professor responsável recebem selo "Professor" e fundo destacado.
- **RN 4 — Permissão exclusiva para edição de mensagens** *(Baixa)*: só o autor edita sua publicação; mensagens alteradas exibem o indicador "editado".
- **RN 5 — Exclusão em cascata de comentários e respostas** *(Média)*: o usuário exclui apenas os próprios comentários; ao excluir um comentário pai, todas as respostas são removidas em cascata.
- **RN 6 — Limite de um nível de resposta** *(Baixa)*: uma resposta não pode ser respondida; toda resposta aponta para um comentário pai, nunca para outra resposta, e pertence à mesma aula do pai.

## MIRCIO-F3 — Gestão de avisos e notificações do gestor para alunos da trilha (Fácil)

**Descrição:** O gestor da trilha cria, pesquisa, altera e exclui comunicados e avisos em formato de feed, direcionados aos alunos (servidores) vinculados às suas trilhas.

**Entidades:** Gestor, Aluno, TrilhaDeAprendizagem, Aviso (o agregado do aviso se chama `Aviso`, porque o nome `Notificacao` já é usado na AMANDA-F1)

**Regras de negócio**

- **RN 1 — Permissão de criação e gestão restrita ao gestor da trilha** *(Baixa)*: apenas o gestor responsável pela trilha cria, edita ou exclui avisos dela. Quem não é o gestor dessa trilha, mesmo sendo gestor de outra, é bloqueado.
- **RN 2 — Validação de conteúdo não vazio do aviso** *(Baixa)*: mínimo de 1 caractere válido e limite máximo (ex.: 2.000 caracteres).
- **RN 3 — Visibilidade do feed restrita aos alunos da trilha** *(Média)*: o aviso é exibido exclusivamente a alunos com vínculo ativo na trilha (e ao próprio gestor responsável). Aluno sem vínculo, com vínculo inativo ou de outra trilha não vê o feed.
- **RN 4 — Permissão de edição pelo autor e sinalização de histórico** *(Média)*: o gestor responsável pode editar o aviso; o feed é atualizado e exibe "editado" com a data da última atualização. Um aviso nunca editado não exibe "editado".
- **RN 5 — Exclusão de mensagem do feed** *(Baixa)*: excluir remove permanentemente o aviso da visualização dos alunos.

**Protótipo:** [Figma — Feed de Aviso à Comunidade da trilha](https://www.figma.com/design/9CYrgtsUtnemqfzsqeg1jY/Feed-de-Aviso-a-Comunidade-da-trilha?node-id=2-297&t=CdagvXBkOl1GTywc-0)
