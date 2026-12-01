package cesar.edu.cesaredu.ui.backend.cesaredu.comentario;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import cesar.edu.cesaredu.BackendAplicacao;

/** Testa a API REST dos comentários de ponta a ponta: segurança, JSON, serviço, repositório e banco em memória. */
@SpringBootTest(classes = BackendAplicacao.class)
class ComentarioControladorTest {
	private static final String BASE = "/backend/cesaredu/comentario";

	@Autowired
	private WebApplicationContext contexto;

	@Autowired
	private JdbcTemplate jdbc;

	private MockMvc mvc;
	private String aula;
	private String aulaSemMatricula;

	@BeforeEach
	void prepararAulas() {
		mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
		// Aula de um curso do professor "professor", em que o servidor "servidor" tem matrícula ativa.
		aula = inserirAula("professor");
		jdbc.update("insert into MTC_MATRICULA_CURSO (CUR_ID, MTC_SERVIDOR, MTC_SITUACAO) values (?, 'servidor', 'ATIVA')",
				jdbc.queryForObject("select max(CUR_ID) from CUR_CURSO", Long.class));
		// Aula de outro curso, sem matrícula do servidor.
		aulaSemMatricula = inserirAula("professor");
	}

	private String inserirAula(String professor) {
		jdbc.update("insert into CUR_CURSO (CUR_TITULO, CUR_DESCRICAO, CUR_SITUACAO, CUR_PROFESSOR) values ('Curso', 'Descrição', 'PUBLICADO', ?)",
				professor);
		var curso = jdbc.queryForObject("select max(CUR_ID) from CUR_CURSO", Long.class);
		jdbc.update("insert into MOD_MODULO (CUR_ID, MOD_TITULO, MOD_DESCRICAO, MOD_POSICAO) values (?, 'Módulo', 'Descrição', 1)",
				curso);
		var modulo = jdbc.queryForObject("select max(MOD_ID) from MOD_MODULO", Long.class);
		jdbc.update("insert into AUL_AULA (MOD_ID, AUL_TITULO, AUL_DESCRICAO, AUL_DURACAO_MINUTOS, AUL_CONTEUDO, AUL_POSICAO, AUL_SITUACAO) values (?, 'Aula', 'Descrição', 10, 'https://cesar.school/aula', 1, 'ATIVA')",
				modulo);
		return jdbc.queryForObject("select max(AUL_ID) from AUL_AULA", String.class);
	}

	private record Resposta(int status, String corpo) {
	}

	private Resposta chamar(String metodo, String caminho, String usuario, String corpo) throws Exception {
		var requisicao = MockMvcRequestBuilders.request(HttpMethod.valueOf(metodo), caminho)
				.with(httpBasic(usuario, usuario));
		if (corpo != null) {
			requisicao = requisicao.with(csrf()).contentType(MediaType.APPLICATION_JSON).content(corpo);
		}
		var resposta = mvc.perform(requisicao).andReturn().getResponse();
		return new Resposta(resposta.getStatus(), resposta.getContentAsString(StandardCharsets.UTF_8));
	}

	private Resposta publicar(String usuario, String aulaDaMensagem, String pai, String conteudo) throws Exception {
		var comentarioPai = pai == null ? "" : ",\"comentarioPai\":\"" + pai + "\"";
		return chamar("POST", BASE + "/incluir", usuario, "{\"aula\":\"%s\",\"autor\":\"%s\"%s,\"conteudo\":\"%s\",\"editado\":false}"
				.formatted(aulaDaMensagem, usuario, comentarioPai, conteudo));
	}

	private String primeiroIdentificador(String json) {
		var encontrado = Pattern.compile("\"identificador\":\"(\\d+)\"").matcher(json);
		assertTrue(encontrado.find(), json);
		return encontrado.group(1);
	}

	private String pesquisar(String usuario, String parametros) throws Exception {
		return chamar("GET", BASE + "/pesquisa?" + parametros, usuario, null).corpo();
	}

	@Test
	void professorEServidorConversamEAsMensagensSaoMarcadasEEditadasEExcluidas() throws Exception {
		var primeiro = publicar("professor", aula, null, "Bem-vindos à aula");
		assertEquals(200, primeiro.status(), primeiro.corpo());
		var pesquisa = pesquisar("servidor", "aula=" + aula);
		assertTrue(pesquisa.contains("\"total\":1"), pesquisa);
		assertTrue(pesquisa.contains("\"professor\":true"), pesquisa);
		assertTrue(pesquisa.contains("\"quantidadeRespostas\":0"), pesquisa);
		var pai = primeiroIdentificador(pesquisa);

		var resposta = publicar("servidor", aula, pai, "Obrigado!");
		assertEquals(200, resposta.status(), resposta.corpo());

		var discussao = chamar("GET", BASE + "/" + pai + "/discussao", "professor", null);
		assertEquals(200, discussao.status(), discussao.corpo());
		assertTrue(discussao.corpo().indexOf("Bem-vindos à aula") < discussao.corpo().indexOf("Obrigado!"),
				discussao.corpo());
		assertTrue(discussao.corpo().contains("\"professor\":true") && discussao.corpo().contains("\"professor\":false"),
				discussao.corpo());

		var respostas = pesquisar("professor", "aula=" + aula + "&pai=" + pai);
		assertTrue(respostas.contains("Obrigado!") && !respostas.contains("Bem-vindos"), respostas);
		var idResposta = primeiroIdentificador(respostas);

		var corpoEdicao = "{\"identificador\":\"%s\",\"aula\":\"%s\",\"autor\":\"servidor\",\"comentarioPai\":\"%s\",\"conteudo\":\"Obrigado, professor!\",\"editado\":false}"
				.formatted(idResposta, aula, pai);
		assertEquals(403, chamar("POST", BASE + "/" + idResposta + "/alterar", "professor", corpoEdicao).status());
		assertEquals(200, chamar("POST", BASE + "/" + idResposta + "/alterar", "servidor", corpoEdicao).status());
		var editada = chamar("GET", BASE + "/" + pai + "/discussao", "servidor", null).corpo();
		assertTrue(editada.contains("Obrigado, professor!") && editada.contains("\"editado\":true"), editada);

		assertEquals(403, chamar("POST", BASE + "/" + pai + "/excluir", "servidor", "").status());
		assertEquals(200, chamar("POST", BASE + "/" + pai + "/excluir", "professor", "").status());
		assertTrue(pesquisar("professor", "aula=" + aula).contains("\"total\":0"));
		assertEquals(403, chamar("GET", BASE + "/" + pai + "/discussao", "professor", null).status());
		assertEquals(0, jdbc.queryForObject("select count(*) from COM_COMENTARIO where AUL_ID = " + aula, Integer.class));
	}

	@Test
	void servidorSemMatriculaNaoPublicaNemVeAsMensagens() throws Exception {
		assertEquals(200, publicar("professor", aulaSemMatricula, null, "Aula sem o servidor").status());

		assertEquals(403, publicar("servidor", aulaSemMatricula, null, "Posso comentar?").status());
		assertTrue(pesquisar("servidor", "aula=" + aulaSemMatricula).contains("\"total\":0"));
	}

	@Test
	void naoSePodeResponderAUmaResposta() throws Exception {
		assertEquals(200, publicar("professor", aula, null, "Comentário").status());
		var pai = primeiroIdentificador(pesquisar("professor", "aula=" + aula));
		assertEquals(200, publicar("servidor", aula, pai, "Resposta").status());
		var resposta = primeiroIdentificador(pesquisar("professor", "aula=" + aula + "&pai=" + pai));

		var tentativa = publicar("servidor", aula, resposta, "Resposta da resposta");

		assertEquals(422, tentativa.status(), tentativa.corpo());
		assertTrue(tentativa.corpo().contains("Uma resposta não pode ser respondida"), tentativa.corpo());
	}

	@Test
	void conteudoForaDoLimiteEPesquisaSemAulaSaoRecusados() throws Exception {
		assertEquals(422, publicar("professor", aula, null, "a".repeat(1001)).status());
		assertEquals(422, publicar("professor", aula, null, "     ").status());
		assertEquals(422, chamar("GET", BASE + "/pesquisa", "professor", null).status());
	}

	@Test
	void gestorEUsuarioSemPapelNaoParticipam() throws Exception {
		for (var usuario : new String[] { "gestor", "u" }) {
			assertEquals(403, publicar(usuario, aula, null, "Texto").status(), usuario);
			assertEquals(403, chamar("GET", BASE + "/pesquisa?aula=" + aula, usuario, null).status(), usuario);
		}
	}

	@Test
	void autenticacaoInformaAsAutorizacoesDosComentarios() throws Exception {
		var professor = chamar("GET", "/backend/autenticacao", "professor", null).corpo();
		var servidor = chamar("GET", "/backend/autenticacao", "servidor", null).corpo();
		var usuario = chamar("GET", "/backend/autenticacao", "u", null).corpo();

		assertTrue(Pattern.compile("\"comentario\":\\{[^}]*\"incluir\":true").matcher(professor).find(), professor);
		assertTrue(Pattern.compile("\"comentario\":\\{[^}]*\"incluir\":true").matcher(servidor).find(), servidor);
		assertTrue(Pattern.compile("\"comentario\":\\{[^}]*\"incluir\":false").matcher(usuario).find(), usuario);
	}

	@Test
	void documentacaoOpenApiDescreveOsEndpointsDosComentarios() throws Exception {
		var documentacao = mvc.perform(MockMvcRequestBuilders.get("/v3/api-docs")).andReturn().getResponse();
		var json = documentacao.getContentAsString(StandardCharsets.UTF_8);

		assertEquals(200, documentacao.getStatus(), json);
		for (var caminho : new String[] { BASE + "/inclusao", BASE + "/incluir", BASE + "/{identificador}/alteracao",
				BASE + "/{identificador}/alterar", BASE + "/{identificador}/exclusao", BASE + "/{identificador}/excluir",
				BASE + "/pesquisa", BASE + "/{identificador}/discussao" }) {
			assertTrue(json.contains("\"" + caminho + "\""), "Faltou documentar " + caminho);
		}
		assertTrue(json.contains("Publica um comentário ou uma resposta"), json);
		assertTrue(json.contains("\"tags\":[\"Comentário\"]"), json);
	}

	@Test
	void umaMensagemNovaNuncaEPublicadaComoEditada() throws Exception {
		var corpo = "{\"aula\":\"%s\",\"autor\":\"professor\",\"conteudo\":\"Texto\",\"editado\":true}".formatted(aula);
		assertEquals(200, chamar("POST", BASE + "/incluir", "professor", corpo).status());

		var pai = primeiroIdentificador(pesquisar("professor", "aula=" + aula));
		var discussao = chamar("GET", BASE + "/" + pai + "/discussao", "professor", null).corpo();

		assertTrue(discussao.contains("\"editado\":false"), discussao);
	}
}
