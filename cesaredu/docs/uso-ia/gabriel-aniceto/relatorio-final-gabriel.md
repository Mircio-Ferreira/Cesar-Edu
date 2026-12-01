# Relatório final — funcionalidades de Gabriel

## Resultado

Foram implementados, de ponta a ponta, os gerenciamentos de Curso, Módulo, Aula e Material. O fluxo contempla domínio, autorização, aplicação, persistência JPA, API REST e React. As 16 regras estão relacionadas na `matriz-rastreabilidade.md`.

## Arquivos e áreas alteradas

- Modelagem: `docs/cesaredu/projeto.cml`, `docs/compartilhado/projeto.cml` e `docs/cesaredu/projeto.dbml`.
- Domínio: pacotes `curso`, `modulo`, `aula`, `material` e `professor` em `dominio-cesaredu`.
- Aplicação: consultas, projeções, ordenações, serviços e portas em `aplicacao/.../cesaredu`.
- Infraestrutura: entidades, Spring Data, adaptadores e armazenamento de arquivo em `infraestrutura/.../cesaredu`.
- API: quatro controladores em `ui-backend/.../cesaredu` e perfis locais de segurança.
- React: rota `/conteudo`, página `Conteudo.tsx`, CSS, menu, início e suporte a `FormData` na API.
- Testes: quatro arquivos `.feature`, `GestaoConteudoSteps.java` e `BackendAplicacaoTest.java`.
- Documentação: quatro especificações, padrões, matriz, checklist, execução, plano e registros de IA.

## Decisões relevantes

- Um único bounded context `cesaredu` foi mantido porque o projeto já representa um monólito modular com um subdomínio; os agregados preservam limites internos.
- A alteração de posição de módulos/aulas segue as regras explícitas, com unicidade por pai. A ordem é editável, resolvendo a divergência do protótipo em favor do requisito textual.
- Exclusões preservam histórico: curso vira `ARQUIVADO` e aula vira `DESATIVADA` quando existem vínculos históricos.
- As responsabilidades dos demais integrantes aparecem no CML, mas seus casos de uso não foram implementados. Apenas tabelas de contrato mínimas suportam acesso e histórico.
- Strategy foi aplicada aos tipos de referência de material. Repository, Template Method e MVC já estruturam o restante do fluxo.

## Evidências executadas

| Comando/validação | Resultado |
|---|---|
| `mvn package` no projeto completo | 7 módulos compilados e empacotados, 0 falhas |
| `mvn -pl dominio-cesaredu -am test` | 17 cenários Cucumber, 0 falhas |
| `mvn -pl ui-backend -am test` | Cucumber + contexto Spring/JPA, 0 falhas |
| `npm test` | 161 testes Vitest em 18 arquivos, 0 falhas |
| `npm run build` | TypeScript e Vite concluídos |
| `cm validate -i projeto.cml` em `docs/compartilhado` | sem erros |
| `cm validate -i projeto.cml` em `docs/cesaredu` | sem erros, inclusive comentários de responsabilidade |

## Limites e integração futura

- A criação de matrículas, progresso e certificados permanece com os responsáveis dessas funcionalidades. Gabriel apenas consome seus contratos para autorização e preservação histórica.
- A implementação usa H2 conforme a configuração herdada do projeto. Para produção, a equipe ainda deve definir o SGBD, credenciais e política de migração.
- O upload aceita até 10 MB e armazena o conteúdo no banco; antivírus, cotas e armazenamento externo não fazem parte dos requisitos fornecidos.
