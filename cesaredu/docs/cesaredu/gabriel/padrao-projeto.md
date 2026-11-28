# Padrões de projeto — Gabriel Aniceto de Sousa Alencar Barros

**Situação:** implementados no código (módulos `dominio-cesaredu`, `aplicacao`, `infraestrutura` e `ui-backend`).
**Funcionalidades:** GABRIEL-F1 a F4 (cursos, módulos, aulas e materiais).

## Strategy — validação da referência de material

- Problema: arquivo e URL possuem regras de referência diferentes.
- Participantes: `EstrategiaReferenciaMaterial`, `EstrategiasReferenciaMaterial`, `TipoMaterial` e `Material`.
- Módulo: `dominio-cesaredu`.
- Benefício: novos tipos não exigem condicionais espalhadas pelo agregado.
- Evidência: cenário F04-RN01 em `material.feature`.

## Repository — independência do domínio

- Problema: regras de negócio não devem depender de JPA.
- Participantes: interfaces `ICursoRepositorio`, `IModuloRepositorio`, `IAulaRepositorio`, `IMaterialRepositorio` e adaptadores da infraestrutura.
- Módulos: domínio e infraestrutura.
- Benefício: domínio testável com doubles e persistência substituível.
- Evidência: os 16 cenários Cucumber usam os contratos, enquanto o teste `BackendAplicacaoTest` inicializa os adaptadores JPA reais.

## Template Method — fluxo consistente de agregado

- Problema: inclusão, alteração, busca e exclusão repetem autorização, existência e validação.
- Participantes: `AgregadoServicoAbstrato` e os quatro serviços de domínio; `AgregadoAplicacaoRepositorioAbstrato` e os quatro adaptadores de consulta.
- Módulos: domínio, aplicação e infraestrutura.
- Benefício: ordem uniforme das validações, com pontos de extensão específicos.
- Evidência: cenários de sucesso e falha exercitam as especializações.

## MVC — separação da interface

- Model: agregados e serviços de domínio.
- Controller: quatro controladores REST em `ui-backend`.
- View: `Conteudo.tsx`, rotas e componentes React.
- Benefício: a interface não contém regras de autorização ou persistência; apenas envia comandos e apresenta projeções.

O padrão novo escolhido para a funcionalidade foi **Strategy**, por corresponder diretamente à variação real dos tipos de material. Observer, Decorator e Iterator não foram introduzidos por não resolverem um problema concreto deste escopo.
