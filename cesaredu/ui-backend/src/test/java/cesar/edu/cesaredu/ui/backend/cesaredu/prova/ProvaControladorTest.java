package cesar.edu.cesaredu.ui.backend.cesaredu.prova;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import cesar.edu.cesaredu.BackendAplicacao;

/** Testa a API REST da prova de ponta a ponta: segurança, JSON, serviço, repositório e banco em memória. */
@SpringBootTest(classes = BackendAplicacao.class)
class ProvaControladorTest {
	private static final AtomicInteger SEQUENCIA = new AtomicInteger();
	private static final String PROVA_VALIDA = """
			{"curso":"%s","notaCorte":%d,"questoes":[
			  {"enunciado":"Qual é a capital do Brasil?","alternativas":[
			    {"texto":"São Paulo","correta":false},{"texto":"Brasília","correta":true}]}]}
			""";

	@Autowired
	private WebApplicationContext contexto;

	@Autowired
	private JdbcTemplate jdbc;

	private MockMvc mvc;
	private String curso;
	private String tituloCurso;

	@BeforeEach
	void prepararCurso() {
		mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
		tituloCurso = "Curso-de-teste-" + SEQUENCIA.incrementAndGet();
		jdbc.update("insert into CUR_CURSO (CUR_TITULO, CUR_DESCRICAO, CUR_SITUACAO, CUR_PROFESSOR) values (?, 'Descrição', 'PUBLICADO', 'professor')",
				tituloCurso);
		curso = jdbc.queryForObject("select max(CUR_ID) from CUR_CURSO", String.class);
	}

	private record Resposta(int status, String corpo) {
	}

	private Resposta chamar(String metodo, String caminho, String usuario, String corpo) throws Exception {
		MockHttpServletRequestBuilder requisicao = MockMvcRequestBuilders.request(
				org.springframework.http.HttpMethod.valueOf(metodo), caminho).with(httpBasic(usuario, usuario));
		if (corpo != null) {
			requisicao = requisicao.with(csrf()).contentType(MediaType.APPLICATION_JSON).content(corpo);
		}
		MockHttpServletResponse resposta = mvc.perform(requisicao).andReturn().getResponse();
		return new Resposta(resposta.getStatus(), resposta.getContentAsString(java.nio.charset.StandardCharsets.UTF_8));
	}

	private String identificadorDaProva() throws Exception {
		var pesquisa = chamar("GET", "/backend/cesaredu/prova/pesquisa?cursoTitulo=" + tituloCurso,
				"professor", null).corpo();
		var encontrado = Pattern.compile("\"identificador\":\"(\\d+)\"").matcher(pesquisa);
		assertTrue(encontrado.find(), pesquisa);
		return encontrado.group(1);
	}

	@Test
	void professorResponsavelIncluiPesquisaAlteraEExcluiAProva() throws Exception {
		var inclusao = chamar("POST", "/backend/cesaredu/prova/incluir", "professor", PROVA_VALIDA.formatted(curso, 70));
		assertEquals(200, inclusao.status(), inclusao.corpo());

		var identificador = identificadorDaProva();
		var pesquisa = chamar("GET", "/backend/cesaredu/prova/pesquisa", "professor", null);
		assertEquals(200, pesquisa.status());
		assertTrue(pesquisa.corpo().contains(tituloCurso), pesquisa.corpo());
		assertTrue(pesquisa.corpo().contains("\"notaCorte\":70"), pesquisa.corpo());

		var alteracao = chamar("GET", "/backend/cesaredu/prova/" + identificador + "/alteracao", "professor", null);
		assertEquals(200, alteracao.status(), alteracao.corpo());
		assertTrue(alteracao.corpo().contains("Brasília"), alteracao.corpo());

		var corpoAlterado = """
				{"identificador":"%s","curso":"%s","notaCorte":85,"questoes":[
				  {"enunciado":"Quanto é 2 + 2?","alternativas":[
				    {"texto":"4","correta":true},{"texto":"5","correta":false}]}]}
				""".formatted(identificador, curso);
		var alterada = chamar("POST", "/backend/cesaredu/prova/" + identificador + "/alterar", "professor", corpoAlterado);
		assertEquals(200, alterada.status(), alterada.corpo());
		var depois = chamar("GET", "/backend/cesaredu/prova/" + identificador + "/alteracao", "professor", null).corpo();
		assertTrue(depois.contains("85") && depois.contains("Quanto é 2 + 2?"), depois);

		var exclusao = chamar("POST", "/backend/cesaredu/prova/" + identificador + "/excluir", "professor", "");
		assertEquals(200, exclusao.status(), exclusao.corpo());
		// Sem a prova não há curso para conferir o professor responsável, e a autorização é verificada antes da existência.
		assertEquals(403, chamar("GET", "/backend/cesaredu/prova/" + identificador + "/alteracao", "professor", null).status());
	}

	@Test
	void naoIncluiSegundaProvaParaOMesmoCurso() throws Exception {
		assertEquals(200, chamar("POST", "/backend/cesaredu/prova/incluir", "professor", PROVA_VALIDA.formatted(curso, 70)).status());

		var segunda = chamar("POST", "/backend/cesaredu/prova/incluir", "professor", PROVA_VALIDA.formatted(curso, 75));

		assertTrue(segunda.status() >= 400 && segunda.status() < 500, segunda.status() + " " + segunda.corpo());
		assertTrue(segunda.corpo().contains("já possui prova"), segunda.corpo());
	}

	@Test
	void recusaProvaComNotaDeCorteIgualA50() throws Exception {
		var resposta = chamar("POST", "/backend/cesaredu/prova/incluir", "professor", PROVA_VALIDA.formatted(curso, 50));

		assertTrue(resposta.status() >= 400 && resposta.status() < 500, resposta.status() + " " + resposta.corpo());
	}

	@Test
	void servidorEAdministradorNaoGerenciamProva() throws Exception {
		for (var usuario : new String[] { "servidor", "a" }) {
			var inclusao = chamar("POST", "/backend/cesaredu/prova/incluir", usuario, PROVA_VALIDA.formatted(curso, 70));
			assertEquals(403, inclusao.status(), usuario + ": " + inclusao.corpo());
			assertEquals(403, chamar("GET", "/backend/cesaredu/prova/pesquisa", usuario, null).status(), usuario);
		}
	}

	@Test
	void autenticacaoInformaAsAutorizacoesDaProva() throws Exception {
		var professor = chamar("GET", "/backend/autenticacao", "professor", null).corpo();
		var servidor = chamar("GET", "/backend/autenticacao", "servidor", null).corpo();

		assertTrue(Pattern.compile("\"prova\":\\{[^}]*\"incluir\":true").matcher(professor).find(), professor);
		assertTrue(Pattern.compile("\"prova\":\\{[^}]*\"incluir\":false").matcher(servidor).find(), servidor);
	}

	@Test
	void professorResponsavelConsultaODesempenhoDaProva() throws Exception {
		assertEquals(200, chamar("POST", "/backend/cesaredu/prova/incluir", "professor", PROVA_VALIDA.formatted(curso, 70)).status());
		var identificador = identificadorDaProva();
		var matricula = inserirMatricula("servidor-desempenho");
		jdbc.update("insert into TEN_TENTATIVA_PROVA (PRO_ID, MTC_ID, TEN_NUMERO, TEN_NOTA, TEN_NOTA_CORTE_APLICADA) values (?, ?, 1, 90, 70)",
				Long.valueOf(identificador), matricula);

		var desempenho = chamar("GET", "/backend/cesaredu/prova/" + identificador + "/desempenho", "professor", null);

		assertEquals(200, desempenho.status(), desempenho.corpo());
		assertTrue(desempenho.corpo().contains("\"alunosQueFizeram\":1"), desempenho.corpo());
		assertTrue(desempenho.corpo().contains("\"aprovacaoPrimeiraTentativa\":100"), desempenho.corpo());
		assertTrue(desempenho.corpo().contains("\"mediaNotas\":90.0"), desempenho.corpo());
	}

	@Test
	void servidorNaoConsultaODesempenhoDaProva() throws Exception {
		assertEquals(200, chamar("POST", "/backend/cesaredu/prova/incluir", "professor", PROVA_VALIDA.formatted(curso, 70)).status());
		var identificador = identificadorDaProva();

		assertEquals(403, chamar("GET", "/backend/cesaredu/prova/" + identificador + "/desempenho", "servidor", null).status());
	}

	@Test
	void pesquisaPeloCursoDevolveAProvaDele() throws Exception {
		assertEquals(200, chamar("POST", "/backend/cesaredu/prova/incluir", "professor", PROVA_VALIDA.formatted(curso, 70)).status());

		var encontrada = chamar("GET", "/backend/cesaredu/prova/pesquisa?curso=" + curso, "professor", null);
		var inexistente = chamar("GET", "/backend/cesaredu/prova/pesquisa?curso=999999", "professor", null);

		assertEquals(200, encontrada.status(), encontrada.corpo());
		assertTrue(encontrada.corpo().contains(tituloCurso), encontrada.corpo());
		assertEquals(200, inexistente.status(), inexistente.corpo());
		assertTrue(!inexistente.corpo().contains(tituloCurso), inexistente.corpo());
	}

	private long inserirMatricula(String servidor) {
		jdbc.update("insert into MTC_MATRICULA_CURSO (CUR_ID, MTC_SERVIDOR, MTC_SITUACAO) values (?, ?, 'ATIVA')",
				Long.valueOf(curso), servidor);
		return jdbc.queryForObject("select max(MTC_ID) from MTC_MATRICULA_CURSO", Long.class);
	}

	@Test
	void autenticacaoNaoInformaNomeNemTrilhaDasContasDeDemonstracao() throws Exception {
		var professor = chamar("GET", "/backend/autenticacao", "professor", null);

		assertEquals(200, professor.status(), professor.corpo());
		assertTrue(professor.corpo().contains("\"usuario\":\"professor\""), professor.corpo());
		assertTrue(!professor.corpo().contains("\"trilha\":\"") && !professor.corpo().contains("\"nome\":\""), professor.corpo());
	}

	@Test
	void documentacaoOpenApiDescreveOsEndpointsDaProva() throws Exception {
		var documentacao = mvc.perform(MockMvcRequestBuilders.get("/v3/api-docs")).andReturn().getResponse();
		var json = documentacao.getContentAsString(java.nio.charset.StandardCharsets.UTF_8);

		assertEquals(200, documentacao.getStatus(), json);
		for (var caminho : new String[] { "/backend/cesaredu/prova/inclusao", "/backend/cesaredu/prova/incluir",
				"/backend/cesaredu/prova/{identificador}/alteracao", "/backend/cesaredu/prova/{identificador}/alterar",
				"/backend/cesaredu/prova/{identificador}/exclusao", "/backend/cesaredu/prova/{identificador}/excluir",
				"/backend/cesaredu/prova/pesquisa", "/backend/cesaredu/prova/{identificador}/desempenho" }) {
			assertTrue(json.contains("\"" + caminho + "\""), "Faltou documentar " + caminho);
		}
		assertTrue(json.contains("Inclui a prova de um curso"), json);
		assertTrue(json.contains("O curso já possui prova."), json);
		assertTrue(json.contains("\"tags\":[\"Prova\"]"), json);
		// O esquema da prova deve ter seus campos (e não ser descrito como lista de questões).
		for (var campo : new String[] { "\"notaCorte\"", "\"questoes\"", "\"alternativas\"", "\"correta\"" }) {
			assertTrue(json.contains(campo), "Esquema sem " + campo);
		}
	}
}
