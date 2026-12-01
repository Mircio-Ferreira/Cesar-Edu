# Contas de demonstração por trilha

Seis trilhas de aprendizagem, cada uma com o seu gestor, o seu professor e o seu servidor. São criadas automaticamente na subida do backend (`ServidoresDemonstracaoInicializador`) e servem só para ambiente local.

**A senha de cada conta é igual ao login.** O login é o perfil, um hífen e o nome da trilha, em minúsculas e sem acento. Nenhuma conta exige troca de senha no primeiro acesso.

| Trilha | Gestor | Professor | Servidor |
|---|---|---|---|
| atendimento | `gestor-atendimento` | `professor-atendimento` | `servidor-atendimento` |
| processos | `gestor-processos` | `professor-processos` | `servidor-processos` |
| licitacoes | `gestor-licitacoes` | `professor-licitacoes` | `servidor-licitacoes` |
| redacao | `gestor-redacao` | `professor-redacao` | `servidor-redacao` |
| pessoas | `gestor-pessoas` | `professor-pessoas` | `servidor-pessoas` |
| tecnologia | `gestor-tecnologia` | `professor-tecnologia` | `servidor-tecnologia` |

Exemplo: login `servidor-atendimento`, senha `servidor-atendimento`.

## O que cada perfil faz

- **Gestor:** publica avisos para os servidores da trilha dele e decide os pedidos de acesso de outras trilhas.
- **Professor:** cria cursos, módulos, aulas, materiais e a prova. Os cursos dele só aparecem para os servidores da trilha dele.
- **Servidor:** vê os cursos da trilha dele, assiste às aulas, baixa os materiais, comenta, faz a prova, lê o feed de avisos do gestor e pede acesso a outras trilhas.

Cada trilha já vem com um curso completo, do professor dela, publicado e com a prova:

| Trilha | Curso |
|---|---|
| atendimento | Atendimento ao Cidadão |
| processos | Gestão de Processos |
| licitacoes | Licitações e Contratos |
| redacao | Redação Oficial |
| pessoas | Gestão de Pessoas |
| tecnologia | Tecnologia e Inovação |

Cada curso tem 2 módulos, 4 aulas (cada uma com um vídeo de amostra em MP4), materiais (um guia em arquivo, um link e um vídeo complementar) e uma prova de 3 questões com nota de corte 60. Um servidor só vê o curso da própria trilha.

## Como funciona

- Cada gestor é dono de uma única trilha. O professor tem vínculo com a trilha e o servidor tem matrícula ativa nela.
- O campo de login da aplicação é o e-mail de contato, que não tem validação de formato. Por isso o login pode ser só texto.
- As contas são criadas só quando `gestor-atendimento` ainda não existe, então reiniciar o backend não duplica nada.
- A chave `cesaredu.demonstracao.servidores.ativa=false` em `cesaredu/ui-backend/src/main/resources/application.properties` desliga a criação.
- Se o banco for perdido ao reiniciar o backend, as contas são recriadas na subida seguinte.
- Os CPFs são fictícios.
- Cada gestor já publica dois avisos de boas-vindas na própria trilha.

As contas fixas `a`, `professor`, `servidor` e `u` não existem mais na aplicação; só os testes do `ui-backend` as usam.
