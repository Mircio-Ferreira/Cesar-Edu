# Plano da tela de avisos do gestor — publicar, editar e excluir avisos da trilha

**Responsável:** Mircio Ferreira dos Santos Neto
**Perfil:** Gestor (papel `GESTOR`)
**Funcionalidade coberta:** MIRCIO-F3 — Gestão de avisos e notificações do gestor para alunos da trilha (RN1 a RN5)
**Subdomínio:** cesaredu
**Fonte visual:** submódulo `docs/prototipo-telas`, arquivo `gestor-avisos.html`
**Situação:** implementado (cenários, backend e a tela em React) na `main`, em 6 commits. O que foi diferente do plano está na seção 11. O visual não foi conferido em um navegador pela IA.

## 1. Objetivo

Completar a MIRCIO-F3 de ponta a ponta. O backend já publica, edita, exclui e lê o feed, e o servidor já lê o feed. Falta a tela do gestor, que cria, edita e exclui os avisos da trilha dele. O plano também corrige o que a auditoria da F3 apontou no lado de leitura e nos cenários.

## 2. Decisões tomadas com o usuário

| Ponto | Decisão |
|---|---|
| Trilha do gestor | Endpoint próprio: o `minha-trilha` (MIRCIO-F3) passa a devolver também as trilhas de que o gestor é responsável. A tela não depende do dashboard do Eric. |
| Gestor com várias trilhas | A tela usa só a primeira trilha do gestor (na demonstração, cada gestor tem uma). |
| Barra de formatação do protótipo | Não entra. Caixa de texto simples com contador de 0 a 2000 caracteres, porque o backend guarda texto puro. |
| Menu | Item "Avisos" no `LayoutGestor` (do Eric), entre Homologação e Cadastro de professor, como no protótipo. |
| Correções da auditoria | Entram: o nome do gestor passa a vir numa projeção (CQRS), a leitura do feed e da pesquisa responde 403 nos dois caminhos para quem não pode ler (RN3), os cenários que não testam o que dizem são corrigidos e o context map é atualizado. |
| Sobrescritas de `incluir` e `alterar` no `AvisoServico` | Não mexer agora. |
| Processo | Etapas do `AGENTS.md` que se aplicam, um commit por etapa na `main`, sem `push`. |

## 3. Tela do protótipo e rota

| Protótipo | Rota | O que tem |
|---|---|---|
| `gestor-avisos.html` | `/gestor/avisos` | "Criar novo aviso" (caixa de texto, contador, "Publicar no Feed"); "Feed da Trilha (N avisos ativos)", do mais recente ao mais antigo; cada aviso com selo "Gestor da Trilha", "editado" com a data, "Visível para: Alunos da Trilha X", botões Editar e Excluir; modal "Editar aviso" ("Salvar alteração") e modal "Excluir aviso?" ("Confirmar exclusão"). |

## 4. Situação atual

- **Backend pronto:** `POST aviso/incluir`, `POST aviso/{id}/alterar`, `POST aviso/{id}/excluir`, `GET aviso/feed?trilha=` e `GET aviso/pesquisa?trilha=`. O domínio garante RN1 a RN5.
- **Servidor:** já lê o feed na tela Avisos e no mural de Trilhas.
- **Gestor:** a área existe (`LayoutGestor`, Dashboard, Homologação, Cadastros), sem avisos.
- **Problemas da auditoria a corrigir:**
  - o `AvisoControlador.feed` busca o nome do gestor com `IUsuarioRepositorio`, uma consulta por aviso (fere o CQRS);
  - o servidor sem vínculo recebe 403 no feed, mas 200 com lista vazia na pesquisa;
  - o cenário "RN4 - Um aviso nunca editado não aparece como editado" confere o repositório, não o feed;
  - os passos de rejeição conferem só o tipo da exceção, não a mensagem;
  - as recusas `AUTOR_DIFERENTE`, `AVISO_IMUTAVEL` e trilha inexistente não têm cenário;
  - o `context-map.cml` não tem a operação `feed` nem `FeedDeAvisos` e `IteradorDeAvisos`, e o `instante` não está como opcional;
  - o `padrao-projeto.md` diz "ainda não implementado" e que o cliente do Iterator são os serviços.

## 5. Backend

### 5.1 Trilhas do gestor (`minhatrilha`)

- `MinhaTrilhaAplicacaoServico.listar` passa a aceitar o gestor: para o servidor, as trilhas com matrícula ativa (como hoje); para o gestor, as trilhas de que ele é responsável.
- `IMinhaTrilhaAplicacaoRepositorio` ganha `listarDoGestor(UsuarioIdentificador)`, com JPQL sobre `TrilhaDeAprendizagemJpa`.
- Testes de repositório e de API (gestor vê a própria trilha e não a de outro; professor continua recebendo 403).

### 5.2 Leitura do feed pela projeção (CQRS e RN3)

- `AvisoProjecao` ganha `gestorNome`, preenchido no `select new` do `AvisoJpaRepositorio` (`g.nome`).
- O `GET aviso/feed` passa a ser servido pela aplicação, a partir dessa projeção, em ordem do mais recente ao mais antigo, com o "editado". O controlador deixa de usar `IUsuarioRepositorio`.
- A RN3 passa a ser conferida no `AvisoAplicacaoServico` antes da consulta: quem não pode ler a trilha recebe 403 no feed e na pesquisa. O filtro no JPQL fica como segunda barreira.
- O `AvisoServico.feed` (domínio, com o Iterator) continua existindo para o uso do domínio, sem ser exposto pelo controlador. O `FeedDeAvisos.getAvisos()` sai, para não expor a lista.

### 5.3 Testes

- Ajuste do `AvisoControladorTest` (pesquisa sem vínculo passa a 403; `gestorNome` no feed).
- `AvisoAplicacaoRepositorioTest` com o `gestorNome`.

## 6. Domínio e cenários (correções da auditoria)

- O cenário "nunca editado" passa a conferir o feed.
- Os passos de rejeição passam a conferir a mensagem onde ela é específica (`SEM_RESPONSAVEL`, `SEM_VINCULO_ATIVO`); onde o D5 dá a recusa genérica, o passo é renomeado para "a ação não é autorizada".
- Cenários novos para `AUTOR_DIFERENTE` (publicar em nome de outro gestor), `AVISO_IMUTAVEL` (trocar a trilha ou o gestor na edição) e trilha inexistente.
- Sem mudança nas regras nem nas sobrescritas do `AvisoServico` (decisão do usuário).

## 7. Frontend

- **Rota e menu:** `/gestor/avisos`, dentro do `LayoutGestor`, com o item "Avisos" no menu.
- **API:** em `src/app/gestor/avisos-api.ts`: trilhas do gestor (`minha-trilha`), feed, publicar, editar e excluir.
- **Tela `AvisosDoGestor.tsx`**, no visual do protótipo:
  - "Criar novo aviso": `textarea` com React Hook Form, contador "N / 2000 caracteres", aviso "O campo não pode ser publicado em branco." e o botão "Publicar no Feed" desabilitado quando o texto é vazio ou passa de 2000 (o backend continua decidindo, RN2);
  - "Feed da Trilha (N avisos ativos)", "Mais recentes primeiro";
  - cada aviso: avatar com as iniciais, nome do gestor, selo "Gestor da Trilha", "editado" e a linha "Publicado em … · editado em …" (RN4), o texto e "Visível para: Alunos da Trilha X";
  - modal "Editar aviso" com o texto e "Ao salvar, o aviso passa a exibir o selo “editado” com a data da atualização.";
  - modal "Excluir aviso?" com "Esta ação removerá permanentemente este comunicado do feed de todos os alunos da trilha." (RN5);
  - estados de carregando, erro e vazio ("Você ainda não publicou avisos nesta trilha."); gestor sem trilha vê "Seu perfil não é responsável por nenhuma trilha.".
- **Reuso:** o `FeedDeAvisos` do servidor ganha as ações Editar e Excluir quando a tela é do gestor, para os dois feeds terem o mesmo visual.
- **Depois de publicar, editar ou excluir:** invalidar o feed da trilha, para o gestor e o servidor verem a mudança.
- **Testes:** publicar (botão desabilitado em branco e acima de 2000), editar com o selo "editado", excluir com confirmação, erro do backend exibido, gestor sem trilha e o item de menu.

## 8. Etapas e commits (na `main`, sem `push`)

1. **Plano:** este documento.
2. **Cenários e context map:** correções do `aviso.feature` e dos passos; `context-map.cml` com `feed`, `FeedDeAvisos`, `IteradorDeAvisos`, `instante` opcional e a consulta de trilhas do gestor.
3. **Backend: trilhas do gestor** (`minhatrilha`), com testes.
4. **Backend: feed pela projeção e RN3 unificada**, com testes.
5. **Frontend: tela de avisos do gestor**, menu e testes; `tsc` e `npm run build`.
6. **Fechamento:** `padrao-projeto.md` (uso real do Iterator), `cenarios-de-teste-de-aviso.md`, plano da F3 (etapa 9 concluída), `README.md` e o registro de uso de IA (seção 10).

Cada etapa termina com os testes da camada passando.

## 9. Riscos e pontos a confirmar

- O item "Avisos" muda uma linha do `LayoutGestor`, que é do Eric. Avisar a ele.
- Com "só a primeira trilha", um gestor com duas trilhas não publica na segunda pela tela; a API continua aceitando.
- A pesquisa de avisos passar de 200 vazio para 403 muda o contrato da API; nenhuma tela usa a pesquisa hoje.
- O visual não será conferido pela IA no navegador.

## 10. Declaração de uso de IA (tela do front)

Ao fim da implementação, acrescentar em `docs/uso-ia/mircio-ferreira/mircio-ferreira-dos-santos-neto.md`, no mesmo formato das interações anteriores, uma seção "Tela de avisos do gestor" com:

- **Interação — Perguntas e plano:** o pedido (tela do gestor para os avisos), as perguntas feitas pela IA e as decisões do usuário (endpoint próprio para a trilha, só a primeira trilha, sem barra de formatação, item no menu do Eric, correções da auditoria sim, sobrescritas do D5 não, 403 nos dois caminhos, commit por etapa).
- **Interação — Backend:** as trilhas do gestor no `minha-trilha`, o feed pela projeção com o nome do gestor, a RN3 unificada e os testes; o que a IA corrigiu ou descobriu durante a etapa.
- **Interação — Tela do front:** os arquivos criados (`AvisosDoGestor.tsx`, `avisos-api.ts`, testes), o que foi reaproveitado do feed do servidor, o que ficou diferente do protótipo (barra de formatação e seletor de trilha fora) e por quê.
- **Validações:** números de testes do Cucumber, da infraestrutura, do `ui-backend` e do frontend, `tsc` e `npm run build`, com o comando usado.
- **Limites:** o visual não foi conferido no navegador; qualquer limite do ambiente que aparecer (porta, Mockito).
- **Pendências:** conferir a tela no navegador; avisar o Eric da mudança no `LayoutGestor`.

## 11. O que mudou em relação ao plano

- **Feed:** continua saindo de `AvisoServico.feed`, percorrido pelo Iterator (`FeedDeAvisos`), e não de uma projeção, porque a projeção faria o Iterator sair do caminho de produção. O que foi corrigido foi a consulta por aviso: o nome do gestor vem de `AvisoProjecao.gestorNome`, numa única pesquisa. O `IUsuarioRepositorio` saiu do controlador.
- **RN3 unificada:** o `AvisoServico.validarLeitura` é usado pelo `feed` e pela pesquisa (`AvisoAplicacaoServico.pesquisar`), e os dois respondem 403 a quem não pode ler.
- **`FeedDeAvisos.getAvisos()`** foi removido, como previsto.
- **Teste de repositório do `minha-trilha`:** não criei um teste de infraestrutura próprio; a consulta é coberta pelo teste de API (`MinhaTrilhaControladorTest`).
- **Teste do Eric:** `App.test.tsx` afirmava que o menu do gestor não tinha "Avisos". Atualizei para exigir o item, que agora existe.
- **Teste do logout:** o teste `leva para a página inicial ao sair` falhou uma vez sob carga da máquina; o tempo de espera passou de 1 s para 4 s.
- **`padrao-projeto.md`:** atualizado com o uso real do Iterator (inclusive o que ainda não usa: a correção da prova percorre as questões por posição, e a tela de comentários não usa a `Discussao`).

## 12. Verificações feitas

- Domínio: 234 cenários do Cucumber passam (3 novos de aviso e os de rejeição passaram a conferir a mensagem).
- Infraestrutura: 149 testes; `ui-backend`: 85 testes (a pesquisa de avisos sem vínculo passou a esperar 403; novos testes das trilhas do gestor).
- Frontend: 178 testes (8 novos da tela do gestor), `tsc` e `npm run build` passam.
- Comando do Java neste ambiente: `mvn clean install -DargLine="-javaagent:<mockito-core.jar>"`, porque o Mockito não se anexa à JVM pelo meio padrão aqui.

## 13. Pendências

- Conferir a tela `/gestor/avisos` no navegador contra o protótipo `gestor-avisos.html`.
- Avisar o Eric do item "Avisos" no `LayoutGestor` e do ajuste no `App.test.tsx`.
- Decidir com o grupo se um gestor com mais de uma trilha precisa de um seletor na tela.
