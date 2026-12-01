# Executar e testar as funcionalidades de Gabriel

## Pré-requisitos

- JDK 25.
- Maven 3.9 ou superior.
- Node.js 22 e npm.

## Backend

Na pasta `cesaredu`:

```powershell
mvn -pl ui-backend -am spring-boot:run
```

Usuários locais:

| Perfil | Usuário | Senha |
|---|---|---|
| Gestor | `gestor` | `gestor` |
| Professor | `professor` | `professor` |
| Servidor | `servidor` | `servidor` |

O banco H2 é criado pelo Spring/JPA. Arquivos de materiais são guardados como BLOB na tabela `ARM_ARQUIVO_MATERIAL`.

## Frontend

Na pasta `cesaredu/ui-frontend/src/main/react`:

```powershell
npm install
npm run start
```

Acesse `/conteudo` após autenticar. O gestor administra todos os conteúdos, o professor administra os quatro níveis dos próprios cursos e o servidor visualiza apenas curso publicado com matrícula ativa; esse vínculo pertence à funcionalidade de outro integrante e deve ser criado pela integração correspondente.

## Validações

```powershell
# Na pasta cesaredu
mvn -pl ui-backend -am test

# Na pasta cesaredu/ui-frontend/src/main/react
npm test
npm run build

# Em cada pasta que contém context-map.cml
cm validate -i context-map.cml
```
