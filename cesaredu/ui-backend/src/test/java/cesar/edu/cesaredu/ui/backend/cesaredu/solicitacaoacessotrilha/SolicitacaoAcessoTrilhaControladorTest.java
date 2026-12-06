package cesar.edu.cesaredu.ui.backend.cesaredu.solicitacaoacessotrilha;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import cesar.edu.cesaredu.BackendAplicacao;

@SpringBootTest(classes = BackendAplicacao.class)
class SolicitacaoAcessoTrilhaControladorTest {
	private static final AtomicInteger SEQUENCIA = new AtomicInteger();
	private static final String BASE = "/backend/cesaredu/solicitacao-acesso-trilha";
	private static final String SENHA = "senha-de-teste";

	@Autowired
	private WebApplicationContext contexto;

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private PasswordEncoder codificadorSenha;

	private MockMvc mvc;
	private long gestorId;
	private String trilha;
	private String trilhaNome;
	private String servidorId;
	private String servidorEmail;
	private String outroGestorEmail;
	private String outroGestorId;
	private String outraTrilha;
	private String outraTrilhaNome;

	@BeforeEach
	void prepararDados() {
		mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
		gestorId = jdbc.queryForObject("select USU_ID from USU_USUARIO where USU_EMAIL_CONTATO = ?", Long.class,
				"gestor@cesaredu.local");
		var sequencia = SEQUENCIA.incrementAndGet();
		trilhaNome = "Trilha F3 " + sequencia;
		trilha = criarTrilha(gestorId, trilhaNome);
		var servidor = criarUsuario("Servidor F3", "SERVIDOR", "servidor-f3-" + sequencia + "@cesaredu.local");
		servidorId = servidor.id();
		servidorEmail = servidor.email();
		var outroGestor = criarUsuario("Gestor F3", "GESTOR", "gestor-f3-" + sequencia + "@cesaredu.local");
		outroGestorId = outroGestor.id();
		outroGestorEmail = outroGestor.email();
		outraTrilhaNome = "Outra trilha F3 " + sequencia;
		outraTrilha = criarTrilha(Long.parseLong(outroGestorId), outraTrilhaNome);
	}

	@Test
	void servidorSolicitaAcessoERepeticaoEhRecusada() throws Exception {
		var corpo = """
				{"trilha":"%s","justificativa":"Solicito acesso para realizar esta capacitação"}
				""".formatted(trilha);

		var criada = chamar("POST", BASE + "/solicitar", servidorEmail, SENHA, corpo);

		assertEquals(200, criada.getStatus(), criada.getContentAsString());
		assertTrue(criada.getContentAsString().contains("\"situacao\":\"PENDENTE\""), criada.getContentAsString());
		assertTrue(criada.getContentAsString().contains("\"servidorId\":\"" + servidorId + "\""),
				criada.getContentAsString());
		var repetida = chamar("POST", BASE + "/solicitar", servidorEmail, SENHA, corpo);
		assertTrue(repetida.getStatus() >= 400 && repetida.getStatus() < 500,
				repetida.getStatus() + " " + repetida.getContentAsString());
		assertEquals(1, jdbc.queryForObject(
				"select count(*) from SAT_SOLICITACAO_ACESSO_TRILHA where USU_ID = ? and TDA_ID = ?",
				Integer.class, Long.valueOf(servidorId), Long.valueOf(trilha)));
	}

	@Test
	void filaMostraSomenteSolicitacoesDasTrilhasDoGestor() throws Exception {
		jdbc.update("insert into MTR_MATRICULA_TRILHA (USU_ID, TDA_ID, MTR_ATIVA) values (?, ?, true)",
				Long.valueOf(servidorId), Long.valueOf(outraTrilha));
		var propria = criarSolicitacao(servidorId, trilha, "Pedido para a trilha do gestor");
		var alheia = criarSolicitacao(servidorId, outraTrilha, "Pedido para outra trilha");

		var fila = chamar("GET", BASE + "/pendentes", "gestor@cesaredu.local", "gestor", null);

		assertEquals(200, fila.getStatus(), fila.getContentAsString());
		assertTrue(fila.getContentAsString().contains("\"identificador\":\"" + propria + "\""),
				fila.getContentAsString());
		assertTrue(fila.getContentAsString().contains("\"servidorNome\":\"Servidor F3\""),
				fila.getContentAsString());
		assertTrue(fila.getContentAsString().contains("\"areasOrigem\":[\"" + outraTrilhaNome + "\"]"),
				fila.getContentAsString());
		assertTrue(fila.getContentAsString().contains("\"trilhaNome\":\"" + trilhaNome + "\""),
				fila.getContentAsString());
		assertFalse(fila.getContentAsString().contains("\"identificador\":\"" + alheia + "\""),
				fila.getContentAsString());
		assertEquals(403, chamar("GET", BASE + "/pendentes", servidorEmail, SENHA, null).getStatus());
		assertEquals(403, chamar("GET", BASE + "/pendentes", "u", "u", null).getStatus());
		assertEquals(401, chamarSemAutenticacao("GET", BASE + "/pendentes", null).getStatus());
	}

	@Test
	void gestorAprovaCriandoMatriculaEReaprovacaoEhRecusada() throws Exception {
		var solicitacao = criarSolicitacao(servidorId, trilha, "Pedido aprovado pelo gestor");

		var aprovada = chamar("POST", BASE + "/" + solicitacao + "/aprovar", "gestor@cesaredu.local", "gestor", "");

		assertEquals(200, aprovada.getStatus(), aprovada.getContentAsString());
		assertEquals("APROVADA", jdbc.queryForObject(
				"select SAT_SITUACAO from SAT_SOLICITACAO_ACESSO_TRILHA where SAT_ID = ?", String.class,
				Long.valueOf(solicitacao)));
		assertEquals(1, jdbc.queryForObject(
				"select count(*) from MTR_MATRICULA_TRILHA where USU_ID = ? and TDA_ID = ? and MTR_ATIVA = true",
				Integer.class, Long.valueOf(servidorId), Long.valueOf(trilha)));

		var repetida = chamar("POST", BASE + "/" + solicitacao + "/aprovar", "gestor@cesaredu.local", "gestor", "");
		assertTrue(repetida.getStatus() >= 400 && repetida.getStatus() < 500,
				repetida.getStatus() + " " + repetida.getContentAsString());
		assertEquals(1, jdbc.queryForObject(
				"select count(*) from MTR_MATRICULA_TRILHA where USU_ID = ? and TDA_ID = ?",
				Integer.class, Long.valueOf(servidorId), Long.valueOf(trilha)));
		assertEquals(403,
				chamar("POST", BASE + "/" + solicitacao + "/aprovar", outroGestorEmail, SENHA, "").getStatus());
	}

	@Test
	void rejeicaoExigeParecerMinimoERegistraDecisao() throws Exception {
		var solicitacao = criarSolicitacao(servidorId, trilha, "Pedido a ser rejeitado");

		var parecerCurto = chamar("POST", BASE + "/" + solicitacao + "/rejeitar", "gestor@cesaredu.local", "gestor",
				"{\"parecer\":\"Curto\"}");
		assertTrue(parecerCurto.getStatus() >= 400 && parecerCurto.getStatus() < 500,
				parecerCurto.getStatus() + " " + parecerCurto.getContentAsString());
		assertEquals("PENDENTE", jdbc.queryForObject(
				"select SAT_SITUACAO from SAT_SOLICITACAO_ACESSO_TRILHA where SAT_ID = ?", String.class,
				Long.valueOf(solicitacao)));

		var rejeitada = chamar("POST", BASE + "/" + solicitacao + "/rejeitar", "gestor@cesaredu.local", "gestor",
				"{\"parecer\":\"Motivo insuficiente para aprovar\"}");

		assertEquals(200, rejeitada.getStatus(), rejeitada.getContentAsString());
		assertEquals("REJEITADA", jdbc.queryForObject(
				"select SAT_SITUACAO from SAT_SOLICITACAO_ACESSO_TRILHA where SAT_ID = ?", String.class,
				Long.valueOf(solicitacao)));
		assertEquals("Motivo insuficiente para aprovar", jdbc.queryForObject(
				"select SAT_PARECER from SAT_SOLICITACAO_ACESSO_TRILHA where SAT_ID = ?", String.class,
				Long.valueOf(solicitacao)));
	}

	@Test
	void autenticacaoEOpenApiExibemAFuncionalidade() throws Exception {
		var autenticacao = chamar("GET", "/backend/autenticacao", "gestor@cesaredu.local", "gestor", null);
		assertEquals(200, autenticacao.getStatus(), autenticacao.getContentAsString());
		assertTrue(autenticacao.getContentAsString().contains("\"solicitacaoAcessoTrilha\":"),
				autenticacao.getContentAsString());

		var documentacao = chamar("GET", "/v3/api-docs", "gestor@cesaredu.local", "gestor", null);
		assertEquals(200, documentacao.getStatus(), documentacao.getContentAsString());
		for (var caminho : new String[] { BASE + "/solicitar", BASE + "/pendentes",
				BASE + "/{identificador}/aprovar", BASE + "/{identificador}/rejeitar" }) {
			assertTrue(documentacao.getContentAsString().contains("\"" + caminho + "\""),
					"Faltou documentar " + caminho);
		}
		assertTrue(documentacao.getContentAsString().contains("Solicitações de acesso a trilhas"),
				documentacao.getContentAsString());
	}

	private MockHttpServletResponse chamar(String metodo, String caminho, String usuario, String senha, String corpo)
			throws Exception {
		var requisicao = MockMvcRequestBuilders.request(
				org.springframework.http.HttpMethod.valueOf(metodo), caminho).with(httpBasic(usuario, senha));
		if (corpo != null) {
			requisicao = requisicao.with(csrf()).contentType(MediaType.APPLICATION_JSON).content(corpo);
		}
		return mvc.perform(requisicao).andReturn().getResponse();
	}

	private MockHttpServletResponse chamarSemAutenticacao(String metodo, String caminho, String corpo)
			throws Exception {
		MockHttpServletRequestBuilder requisicao = MockMvcRequestBuilders.request(
				org.springframework.http.HttpMethod.valueOf(metodo), caminho);
		if (corpo != null) {
			requisicao = requisicao.with(csrf()).contentType(MediaType.APPLICATION_JSON).content(corpo);
		}
		return mvc.perform(requisicao).andReturn().getResponse();
	}

	private UsuarioTeste criarUsuario(String nome, String perfil, String email) {
		var cpf = "%011d".formatted(1_000_000_000L + SEQUENCIA.incrementAndGet());
		jdbc.update("""
				insert into USU_USUARIO
					(USU_NOME, USU_CPF, USU_EMAIL_CONTATO, USU_PERFIL, USU_ATIVO,
					 USU_CREDENCIAL_CODIFICADA, USU_ALTERACAO_CREDENCIAL_PENDENTE)
				values (?, ?, ?, ?, true, ?, false)
				""", nome, cpf, email, perfil, codificadorSenha.encode(SENHA));
		var id = jdbc.queryForObject("select USU_ID from USU_USUARIO where USU_EMAIL_CONTATO = ?", Long.class,
				email);
		return new UsuarioTeste(id.toString(), email);
	}

	private String criarTrilha(long responsavelId, String nome) {
		jdbc.update("insert into TDA_TRILHA_APRENDIZAGEM (TDA_NOME, USU_ID) values (?, ?)", nome, responsavelId);
		return jdbc.queryForObject("select TDA_ID from TDA_TRILHA_APRENDIZAGEM where TDA_NOME = ?", Long.class, nome)
				.toString();
	}

	private String criarSolicitacao(String idServidor, String idTrilha, String justificativa) {
		jdbc.update("""
				insert into SAT_SOLICITACAO_ACESSO_TRILHA
					(USU_ID, TDA_ID, SAT_JUSTIFICATIVA, SAT_SITUACAO)
				values (?, ?, ?, 'PENDENTE')
				""", Long.valueOf(idServidor), Long.valueOf(idTrilha), justificativa);
		return jdbc.queryForObject("""
				select SAT_ID from SAT_SOLICITACAO_ACESSO_TRILHA
				 where USU_ID = ? and TDA_ID = ? and SAT_JUSTIFICATIVA = ?
				""", Long.class, Long.valueOf(idServidor), Long.valueOf(idTrilha), justificativa).toString();
	}

	private record UsuarioTeste(String id, String email) {
	}
}
