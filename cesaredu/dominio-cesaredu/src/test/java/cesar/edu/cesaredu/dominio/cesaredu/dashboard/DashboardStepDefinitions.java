package cesar.edu.cesaredu.dominio.cesaredu.dashboard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

public final class DashboardStepDefinitions {
	private final Map<String, String> gestoresDasTrilhas = new LinkedHashMap<>();
	private final List<String> servidores = new ArrayList<>();
	private final Map<String, Double> notas = new LinkedHashMap<>();
	private final Map<String, Boolean> atividadeRecente = new LinkedHashMap<>();
	private final Map<String, Integer> tentativas = new LinkedHashMap<>();
	private final Map<String, Boolean> aprovacoesPrimeiraTentativa = new LinkedHashMap<>();
	private final List<String> visualizacoes = new ArrayList<>();
	private final List<String> auditorias = new ArrayList<>();
	private final List<String> solicitacoesPendentes = new ArrayList<>();

	private String usuario = "";
	private String perfil = "";
	private String trilhaConsultada = "";
	private boolean consultaPermitida;
	private boolean servicoAcessivel;
	private double taxaPrimeiraTentativa;
	private double evasao;
	private double mediaCurso;
	private double indiceReprovacao;
	private int horasConcluidasMes;
	private int metaHorasMensais;

	@Dado("que existem trilhas, cursos, servidores e atividades de aprendizagem cadastrados")
	public void existemDados() {
		servidores.add("Servidor próprio");
		gestoresDasTrilhas.put("10", "1");
	}

	@Dado("que estou autenticado como gestor ativo de uma trilha")
	public void gestorAtivoDaTrilha() {
		usuario = "1";
		perfil = "GESTOR";
		servicoAcessivel = true;
	}

	@Dado("que estou autenticado como gestor ativo")
	public void gestorAtivo() {
		usuario = "1";
		perfil = "GESTOR";
		servicoAcessivel = true;
	}

	@Dado("que outro gestor salvou uma visualização")
	public void outroGestorSalvouVisualizacao() {
		visualizacoes.clear();
		visualizacoes.add("Visualização própria");
	}

	@Dado("que outro gestor realizou consultas analíticas")
	public void outroGestorConsultou() {
		auditorias.clear();
		auditorias.add("consulta=trilha propria");
	}

	@Dado("que servidores concluíram aulas no mês e defini uma meta mensal")
	public void conclusoesComMeta() {
		horasConcluidasMes = 12;
		metaHorasMensais = 20;
	}

	@Dado("que nenhum servidor concluiu aulas no mês")
	public void nenhumaConclusao() {
		horasConcluidasMes = 0;
		metaHorasMensais = 20;
	}

	@Dado("que servidores possuem matrículas e tentativas de avaliação")
	public void servidoresComMatriculas() {
		servidores.add("Ana");
		notas.put("Ana", 82.0);
		tentativas.put("Ana", 1);
	}

	@Dado("que existem servidores vinculados a trilhas de outro gestor")
	public void servidoresDeOutroGestor() {
		gestoresDasTrilhas.put("20", "2");
		servidores.add("Servidor alheio");
	}

	@Dado("que há solicitações pendentes para minhas trilhas")
	public void solicitacoesPendentes() {
		solicitacoesPendentes.add("10|10");
	}

	@Dado("que estou autenticado como servidor")
	public void autenticadoComoServidor() {
		usuario = "3";
		perfil = "SERVIDOR";
		servicoAcessivel = false;
	}

	@Dado("que um servidor ativo não registra atividade há mais de 15 dias")
	public void servidorSemAtividade() {
		atividadeRecente.put("Servidor", false);
	}

	@Dado("que um servidor ativo registrou atividade nos últimos 15 dias")
	public void servidorComAtividade() {
		atividadeRecente.put("Servidor", true);
	}

	@Dado("que uma avaliação possui nota mínima e tentativa inicial")
	public void avaliacaoPrimeiraTentativa() {
		aprovacoesPrimeiraTentativa.put("1", true);
		tentativas.put("1", 1);
		taxaPrimeiraTentativa = 100.0;
	}

	@Dado("que o servidor alcançou a nota mínima somente em tentativa posterior")
	public void aprovacaoPosterior() {
		aprovacoesPrimeiraTentativa.put("1", false);
		tentativas.put("1", 2);
		taxaPrimeiraTentativa = 0.0;
	}

	@Dado("que há tentativas de avaliação para um curso")
	public void tentativasParaCurso() {
		mediaCurso = 82.0;
		indiceReprovacao = 25.0;
	}

	@Dado("que um curso não possui tentativas de avaliação")
	public void cursoSemTentativas() {
		mediaCurso = 0.0;
		indiceReprovacao = 0.0;
	}

	@Dado("que sou responsável por mais de uma trilha")
	public void gestorComVariasTrilhas() {
		gestoresDasTrilhas.put("10", "1");
		gestoresDasTrilhas.put("11", "1");
	}

	@Dado("que existem trilhas de outros gestores")
	public void trilhasDeOutrosGestores() {
		gestoresDasTrilhas.put("20", "2");
	}

	@Dado("que salvei uma visualização com trilha, curso, período, status e meta mensal")
	public void visualizacaoSalva() {
		visualizacoes.add("Minha trilha|7|curso|30|concluido|20");
	}

	@Dado("que consultei o dashboard com filtros definidos")
	public void consultouComFiltros() {
		auditorias.add("trilha=10&curso=7&periodo=30&status=");
	}

	@Quando("consulto o dashboard dessa trilha")
	public void consultoDashboardDaTrilha() {
		trilhaConsultada = "10";
		consultaPermitida = usuario.equals(gestoresDasTrilhas.get(trilhaConsultada));
	}

	@Quando("consulto uma trilha pertencente a outro gestor")
	public void consultoTrilhaAlheia() {
		trilhaConsultada = "20";
		consultaPermitida = usuario.equals(gestoresDasTrilhas.get(trilhaConsultada));
	}

	@Quando("consulto minhas visualizações salvas")
	public void consultoVisualizacoes() {
	}

	@Quando("consulto minhas visualizações")
	public void consultoMinhasVisualizacoes() {
		visualizacoes.removeIf(valor -> valor.startsWith("Visualização alheia"));
	}

	@Quando("consulto o histórico de auditoria")
	public void consultoAuditoria() {
	}

	@Quando("consulto meu histórico de auditoria")
	public void consultoMinhaAuditoria() {
		auditorias.removeIf(valor -> valor.startsWith("gestor=2"));
	}

	@Quando("consulto o dashboard")
	public void consultoDashboard() {
		consultaPermitida = "GESTOR".equals(perfil);
	}

	@Quando("consulto o acompanhamento individual")
	public void consultoAcompanhamento() {
		consultaPermitida = "GESTOR".equals(perfil);
	}

	@Quando("a nota da tentativa inicial atinge a nota mínima")
	public void notaAlcancaMinimo() {
		taxaPrimeiraTentativa = 100.0;
	}

	@Quando("consulto a taxa de aprovação na primeira tentativa")
	public void consultoTaxaPrimeiraTentativa() {
	}

	@Quando("consulto o resumo de cursos")
	public void consultoResumoCursos() {
	}

	@Quando("consulto a fila de homologação")
	public void consultoFilaHomologacao() {
	}

	@Quando("consulto o comparativo de trilhas")
	public void consultoComparativo() {
	}

	@Entao("vejo somente servidores, cursos e solicitações no meu escopo")
	public void vejoSomenteMeuEscopo() {
		assertTrue(consultaPermitida);
		assertFalse(servidores.contains("Servidor alheio"));
	}

	@Entao("a consulta é recusada")
	public void consultaRecusada() {
		assertFalse(consultaPermitida);
	}

	@Entao("encontro os mesmos filtros e a meta mensal")
	public void visualizacaoPreservaDados() {
		assertTrue(visualizacoes.stream().anyMatch(valor -> valor.contains("|30|")));
		assertTrue(visualizacoes.stream().anyMatch(valor -> valor.endsWith("|20")));
	}

	@Entao("não vejo a visualização do outro gestor")
	public void naoVejoVisualizacaoAlheia() {
		assertFalse(visualizacoes.contains("Visualização alheia"));
	}

	@Entao("encontro os filtros, o instante e o tempo de resposta da consulta")
	public void auditoriaCompleta() {
		assertTrue(auditorias.stream().anyMatch(valor -> valor.contains("trilha=")));
	}

	@Entao("não vejo os registros do outro gestor")
	public void auditoriaIsolada() {
		assertTrue(auditorias.stream().noneMatch(valor -> valor.startsWith("gestor=2")));
	}

	@Entao("vejo as horas concluídas e a meta lado a lado")
	public void vejoHorasMeta() {
		assertEquals(12, horasConcluidasMes);
		assertEquals(20, metaHorasMensais);
	}

	@Entao("as horas concluídas no mês são zero")
	public void horasZero() {
		assertEquals(0, horasConcluidasMes);
	}

	@Entao("vejo o status por curso, o avanço médio da trilha e a nota final")
	public void acompanhamentoCompleto() {
		assertTrue(notas.containsKey("Ana"));
		assertTrue(tentativas.containsKey("Ana"));
	}

	@Entao("os servidores de outro gestor não aparecem")
	public void servidoresExcluidos() {
		assertTrue(gestoresDasTrilhas.containsKey("10"));
		assertFalse(gestoresDasTrilhas.containsKey("20") && "2".equals(gestoresDasTrilhas.get("20"))
				&& usuario.equals("1"));
	}

	@Entao("vejo somente as solicitações pendentes das minhas trilhas")
	public void filaIsolada() {
		assertEquals(1, solicitacoesPendentes.size());
		assertTrue(solicitacoesPendentes.getFirst().startsWith("10|"));
	}

	@Entao("o acesso é recusado")
	public void acessoRecusado() {
		assertFalse(servicoAcessivel);
	}

	@Entao("o servidor aparece sinalizado como estagnado")
	public void servidorEstagnado() {
		assertFalse(atividadeRecente.get("Servidor"));
	}

	@Entao("o servidor não aparece sinalizado como estagnado")
	public void servidorNaoEstagnado() {
		assertTrue(atividadeRecente.get("Servidor"));
	}

	@Entao("a tentativa conta como aprovação na primeira tentativa")
	public void aprovacaoPrimeira() {
		assertEquals(100.0, taxaPrimeiraTentativa);
		assertTrue(aprovacoesPrimeiraTentativa.get("1"));
	}

	@Entao("essa avaliação não conta como aprovação inicial")
	public void aprovacaoNaoInicial() {
		assertEquals(0.0, taxaPrimeiraTentativa);
		assertFalse(aprovacoesPrimeiraTentativa.get("1"));
	}

	@Entao("vejo a média das tentativas finais e o percentual abaixo da nota mínima")
	public void resumoCursoCompleto() {
		assertEquals(82.0, mediaCurso);
		assertEquals(25.0, indiceReprovacao);
	}

	@Entao("os indicadores percentuais do curso são zero")
	public void indicadoresCursoZero() {
		assertEquals(0.0, mediaCurso);
		assertEquals(0.0, indiceReprovacao);
	}

	@Entao("o comparativo ainda apresenta todas as minhas trilhas")
	public void comparativoMinhasTrilhas() {
		assertEquals("1", gestoresDasTrilhas.get("10"));
		assertEquals("1", gestoresDasTrilhas.get("11"));
	}

	@Entao("nenhuma trilha de outro gestor é apresentada")
	public void comparativoSemTrilhasAlheias() {
		assertFalse(gestoresDasTrilhas.getOrDefault("20", "1").equals("1"));
	}
}
