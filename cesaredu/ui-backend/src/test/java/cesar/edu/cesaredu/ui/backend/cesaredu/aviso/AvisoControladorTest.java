package cesar.edu.cesaredu.ui.backend.cesaredu.aviso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import cesar.edu.cesaredu.BackendAplicacao;

/** Testa a API REST dos avisos de ponta a ponta: segurança, JSON, serviço, repositório e banco em memória. */
@SpringBootTest(classes = BackendAplicacao.class)
class AvisoControladorTest {
	private static final String BASE = "/backend/cesaredu/aviso";
	private static final AtomicInteger SEQUENCIA = new AtomicInteger(40000);

	@Autowired
	private WebApplicationContext contexto;

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private PasswordEncoder codificadorSenha;

	private MockMvc mvc;
	private Long gestor;
	private String trilha;
	private String alunoAtivo;
	private String alunoInativo;
	private String outroGestor;

	private record Conta(Long identificador, String email) {
	}

	private record Resposta(int status, String corpo) {
	}

	@BeforeEach
	void prepararTrilha() {
		mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
		// O gestor de demonstração é criado na inicialização da aplicação.
		gestor = jdbc.queryForObject("select USU_ID from USU_USUARIO where USU_EMAIL_CONTATO = 'gestor@cesaredu.local'",
				Long.class);
		trilha = inserirTrilha(gestor);
		alunoAtivo = inserirConta("SERVIDOR").email();
		vincular(alunoAtivo, trilha, true);
		alunoInativo = inserirConta("SERVIDOR").email();
		vincular(alunoInativo, trilha, false);
		outroGestor = inserirConta("GESTOR").email();
	}

	private Conta inserirConta(String perfil) {
		var numero = SEQUENCIA.incrementAndGet();
		var email = "conta" + numero + "@exemplo.org";
		jdbc.update("insert into USU_USUARIO (USU_NOME, USU_CPF, USU_EMAIL_CONTATO, USU_PERFIL, USU_ATIVO, "
				+ "USU_CREDENCIAL_CODIFICADA, USU_ALTERACAO_CREDENCIAL_PENDENTE) values (?, ?, ?, ?, true, ?, false)",
				"Conta " + numero, String.format("%011d", numero), email, perfil, codificadorSenha.encode("senha"));
		return new Conta(jdbc.queryForObject("select max(USU_ID) from USU_USUARIO", Long.class), email);
	}

	private String inserirTrilha(Long gestorDaTrilha) {
		jdbc.update("insert into TDA_TRILHA_APRENDIZAGEM (TDA_NOME, USU_ID) values ('Trilha de teste', ?)",
				gestorDaTrilha);
		return jdbc.queryForObject("select max(TDA_ID) from TDA_TRILHA_APRENDIZAGEM", String.class);
	}

	private void vincular(String emailDoAluno, String trilhaDoVinculo, boolean ativa) {
		var aluno = jdbc.queryForObject("select USU_ID from USU_USUARIO where USU_EMAIL_CONTATO = ?", Long.class,
				emailDoAluno);
		jdbc.update("insert into MTR_MATRICULA_TRILHA (USU_ID, TDA_ID, MTR_ATIVA) values (?, ?, ?)", aluno,
				Long.valueOf(trilhaDoVinculo), ativa);
	}

	private Resposta chamar(String metodo, String caminho, String login, String senha, String corpo) throws Exception {
		var requisicao = MockMvcRequestBuilders.request(HttpMethod.valueOf(metodo), caminho)
				.with(httpBasic(login, senha));
		if (corpo != null) {
			requisicao = requisicao.with(csrf()).contentType(MediaType.APPLICATION_JSON).content(corpo);
		}
		var resposta = mvc.perform(requisicao).andReturn().getResponse();
		return new Resposta(resposta.getStatus(), resposta.getContentAsString(StandardCharsets.UTF_8));
	}

	private Resposta comoGestor(String metodo, String caminho, String corpo) throws Exception {
		return chamar(metodo, caminho, "gestor@cesaredu.local", "gestor", corpo);
	}

	private Resposta comoConta(String email, String metodo, String caminho, String corpo) throws Exception {
		return chamar(metodo, caminho, email, "senha", corpo);
	}

	private String corpoDoAviso(Object autor, String trilhaDoAviso, String conteudo) {
		return "{\"trilha\":\"%s\",\"gestor\":\"%s\",\"conteudo\":\"%s\"}".formatted(trilhaDoAviso, autor, conteudo);
	}

	private String primeiroIdentificador(String json) {
		var encontrado = Pattern.compile("\"identificador\":\"(\\d+)\"").matcher(json);
		assertTrue(encontrado.find(), json);
		return encontrado.group(1);
	}

	@Test
	void gestorPublicaEditaEExcluiEOsAlunosLeemOFeed() throws Exception {
		var primeiro = comoGestor("POST", BASE + "/incluir", corpoDoAviso(gestor, trilha, "Inscrições abertas"));
		assertEquals(200, primeiro.status(), primeiro.corpo());
		assertEquals(200, comoGestor("POST", BASE + "/incluir", corpoDoAviso(gestor, trilha, "Prazo prorrogado")).status());

		var feed = comoConta(alunoAtivo, "GET", BASE + "/feed?trilha=" + trilha, null);
		assertEquals(200, feed.status(), feed.corpo());
		assertTrue(feed.corpo().indexOf("Prazo prorrogado") < feed.corpo().indexOf("Inscrições abertas"), feed.corpo());
		assertTrue(feed.corpo().contains("\"editado\":false"), feed.corpo());
		assertTrue(feed.corpo().contains("\"gestorNome\":\""), feed.corpo());

		var pesquisa = comoConta(alunoAtivo, "GET", BASE + "/pesquisa?trilha=" + trilha, null);
		assertEquals(200, pesquisa.status(), pesquisa.corpo());
		assertTrue(pesquisa.corpo().contains("\"total\":2"), pesquisa.corpo());
		var recente = primeiroIdentificador(pesquisa.corpo());

		var edicao = "{\"identificador\":\"%s\",\"trilha\":\"%s\",\"gestor\":\"%s\",\"conteudo\":\"Prazo prorrogado até segunda\"}"
				.formatted(recente, trilha, gestor);
		assertEquals(403, comoConta(alunoAtivo, "POST", BASE + "/" + recente + "/alterar", edicao).status());
		assertEquals(403, comoConta(outroGestor, "POST", BASE + "/" + recente + "/alterar", edicao).status());
		var alterado = comoGestor("POST", BASE + "/" + recente + "/alterar", edicao);
		assertEquals(200, alterado.status(), alterado.corpo());
		var editado = comoConta(alunoAtivo, "GET", BASE + "/feed?trilha=" + trilha, null).corpo();
		assertTrue(editado.contains("Prazo prorrogado até segunda") && editado.contains("\"editado\":true"), editado);
		assertTrue(editado.contains("\"atualizadoEm\":\""), editado);

		assertEquals(403, comoConta(alunoAtivo, "POST", BASE + "/" + recente + "/excluir", "").status());
		assertEquals(200, comoGestor("POST", BASE + "/" + recente + "/excluir", "").status());
		var depois = comoConta(alunoAtivo, "GET", BASE + "/feed?trilha=" + trilha, null).corpo();
		assertTrue(!depois.contains("Prazo prorrogado") && depois.contains("Inscrições abertas"), depois);
	}

	@Test
	void quemNaoPodeLerOFeedRecebeProibido() throws Exception {
		assertEquals(200, comoGestor("POST", BASE + "/incluir", corpoDoAviso(gestor, trilha, "Inscrições abertas")).status());
		var caminho = BASE + "/feed?trilha=" + trilha;

		assertEquals(403, comoConta(alunoInativo, "GET", caminho, null).status(), "vínculo inativo");
		assertEquals(403, comoConta(outroGestor, "GET", caminho, null).status(), "gestor de outra trilha");
		assertEquals(403, chamar("GET", caminho, "servidor", "servidor", null).status(), "aluno sem vínculo");
		assertEquals(403, chamar("GET", caminho, "professor", "professor", null).status(), "professor");

		// A pesquisa segue a mesma regra do feed (RN3): quem não pode ler recebe 403, e não uma lista vazia.
		var pesquisa = BASE + "/pesquisa?trilha=" + trilha;
		assertEquals(403, chamar("GET", pesquisa, "servidor", "servidor", null).status(), "aluno sem vínculo");
		assertEquals(403, comoConta(alunoInativo, "GET", pesquisa, null).status(), "vínculo inativo");
		assertEquals(403, comoConta(outroGestor, "GET", pesquisa, null).status(), "gestor de outra trilha");
	}

	@Test
	void soOGestorResponsavelPelaTrilhaPublica() throws Exception {
		var corpo = corpoDoAviso(gestor, trilha, "Aviso indevido");

		assertEquals(403, comoConta(alunoAtivo, "POST", BASE + "/incluir", corpo).status(), "aluno com vínculo ativo");
		assertEquals(403, chamar("POST", BASE + "/incluir", "professor", "professor", corpo).status(), "professor");
		var deOutroGestor = comoConta(outroGestor, "POST", BASE + "/incluir", corpoDoAviso(
				jdbc.queryForObject("select USU_ID from USU_USUARIO where USU_EMAIL_CONTATO = ?", Long.class, outroGestor),
				trilha, "Aviso do gestor de outra trilha"));
		assertEquals(403, deOutroGestor.status(), deOutroGestor.corpo());
		assertEquals(0, jdbc.queryForObject("select count(*) from AVI_AVISO where TDA_ID = " + trilha, Integer.class));
	}

	@Test
	void conteudoForaDoLimiteEPesquisaSemTrilhaSaoRecusados() throws Exception {
		assertEquals(422, comoGestor("POST", BASE + "/incluir", corpoDoAviso(gestor, trilha, "a".repeat(2001))).status());
		assertEquals(422, comoGestor("POST", BASE + "/incluir", corpoDoAviso(gestor, trilha, "     ")).status());
		assertEquals(422, comoGestor("GET", BASE + "/pesquisa", null).status());
	}

	@Test
	void umAvisoNovoNuncaEPublicadoComoEditado() throws Exception {
		var corpo = "{\"trilha\":\"%s\",\"gestor\":\"%s\",\"conteudo\":\"Texto\",\"editado\":true,\"atualizadoEm\":\"2020-01-01T00:00:00Z\"}"
				.formatted(trilha, gestor);
		assertEquals(200, comoGestor("POST", BASE + "/incluir", corpo).status());

		var feed = comoGestor("GET", BASE + "/feed?trilha=" + trilha, null).corpo();

		assertTrue(feed.contains("\"editado\":false"), feed);
	}

	@Test
	void autenticacaoInformaAsAutorizacoesDosAvisos() throws Exception {
		var gestorLogado = comoGestor("GET", "/backend/autenticacao", null).corpo();
		var servidor = chamar("GET", "/backend/autenticacao", "servidor", "servidor", null).corpo();

		assertTrue(Pattern.compile("\"aviso\":\\{[^}]*\"incluir\":true").matcher(gestorLogado).find(), gestorLogado);
		assertTrue(Pattern.compile("\"aviso\":\\{[^}]*\"incluir\":false").matcher(servidor).find(), servidor);
	}

	@Test
	void documentacaoOpenApiDescreveOsEndpointsDosAvisos() throws Exception {
		var documentacao = mvc.perform(MockMvcRequestBuilders.get("/v3/api-docs")).andReturn().getResponse();
		var json = documentacao.getContentAsString(StandardCharsets.UTF_8);

		assertEquals(200, documentacao.getStatus(), json);
		for (var caminho : new String[] { BASE + "/inclusao", BASE + "/incluir", BASE + "/{identificador}/alteracao",
				BASE + "/{identificador}/alterar", BASE + "/{identificador}/exclusao", BASE + "/{identificador}/excluir",
				BASE + "/pesquisa", BASE + "/feed" }) {
			assertTrue(json.contains("\"" + caminho + "\""), "Faltou documentar " + caminho);
		}
		assertTrue(json.contains("Publica um aviso na trilha"), json);
		assertTrue(json.contains("\"tags\":[\"Aviso\"]"), json);
	}
}
