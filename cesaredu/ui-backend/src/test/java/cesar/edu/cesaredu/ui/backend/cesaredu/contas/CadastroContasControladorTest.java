package cesar.edu.cesaredu.ui.backend.cesaredu.contas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import cesar.edu.cesaredu.BackendAplicacao;

@SpringBootTest(classes = BackendAplicacao.class)
class CadastroContasControladorTest {
	private static final AtomicInteger SEQUENCIA = new AtomicInteger();

	@Autowired
	private WebApplicationContext contexto;

	@Autowired
	private JdbcTemplate jdbc;

	private MockMvc mvc;
	private String trilha;

	@BeforeEach
	void prepararTrilha() {
		mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
		var gestorId = jdbc.queryForObject(
				"select USU_ID from USU_USUARIO where USU_EMAIL_CONTATO = ?", Long.class, "gestor@cesaredu.local");
		var nome = "Trilha-de-teste-" + SEQUENCIA.incrementAndGet();
		jdbc.update("insert into TDA_TRILHA_APRENDIZAGEM (TDA_NOME, USU_ID) values (?, ?)", nome, gestorId);
		trilha = jdbc.queryForObject("select max(TDA_ID) from TDA_TRILHA_APRENDIZAGEM", Long.class).toString();
	}

	private MockHttpServletResponse chamar(String metodo, String caminho, String usuario, String senha, String corpo)
			throws Exception {
		MockHttpServletRequestBuilder requisicao = MockMvcRequestBuilders.request(
				org.springframework.http.HttpMethod.valueOf(metodo), caminho).with(httpBasic(usuario, senha));
		if (corpo != null) {
			requisicao = requisicao.with(csrf()).contentType(MediaType.APPLICATION_JSON).content(corpo);
		}
		return mvc.perform(requisicao).andReturn().getResponse();
	}

	@Test
	void gestorCadastraServidorEExigeTrocaDaCredencialNoPrimeiroAcesso() throws Exception {
		var inclusao = chamar("POST", "/backend/cesaredu/matricula-trilha/cadastrar-servidor", "gestor@cesaredu.local",
				"gestor", """
						{"nome":"Servidor de teste","cpf":"12345678901","email":"servidor.teste@cesaredu.local","trilha":"%s"}
						""".formatted(trilha));
		var corpo = inclusao.getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
		assertEquals(200, inclusao.getStatus(), corpo);
		assertTrue(corpo.contains("\"senhaProvisoria\""), corpo);

		var usuarioId = campo(corpo, "usuarioId");
		var senhaProvisoria = campo(corpo, "senhaProvisoria");
		var credencialArmazenada = jdbc.queryForObject(
				"select USU_CREDENCIAL_CODIFICADA from USU_USUARIO where USU_ID = ?", String.class,
				Long.valueOf(usuarioId));
		assertNotEquals(senhaProvisoria, credencialArmazenada);
		assertEquals(Boolean.TRUE, jdbc.queryForObject(
				"select USU_ALTERACAO_CREDENCIAL_PENDENTE from USU_USUARIO where USU_ID = ?", Boolean.class,
				Long.valueOf(usuarioId)));
		assertEquals(1, jdbc.queryForObject("select count(*) from MTR_MATRICULA_TRILHA where USU_ID = ? and TDA_ID = ?",
				Integer.class, Long.valueOf(usuarioId), Long.valueOf(trilha)));

		var autenticacaoInicial = chamar("GET", "/backend/autenticacao", "servidor.teste@cesaredu.local",
				senhaProvisoria, null);
		assertEquals(200, autenticacaoInicial.getStatus());
		assertTrue(autenticacaoInicial.getContentAsString().contains("\"alteracaoCredencialPendente\":true"));
		assertEquals(403, chamar("GET", "/backend/cesaredu/professor/cadastrar",
				"servidor.teste@cesaredu.local", senhaProvisoria, null).getStatus());

		var troca = chamar("POST", "/backend/cesaredu/usuario/trocar-credencial",
				"servidor.teste@cesaredu.local", senhaProvisoria, """
						{"novaCredencial":"credencial-nova-segura"}
						""");
		assertEquals(200, troca.getStatus(), troca.getContentAsString());
		assertEquals(Boolean.FALSE, jdbc.queryForObject(
				"select USU_ALTERACAO_CREDENCIAL_PENDENTE from USU_USUARIO where USU_ID = ?", Boolean.class,
				Long.valueOf(usuarioId)));
		var autenticacaoFinal = chamar("GET", "/backend/autenticacao", "servidor.teste@cesaredu.local",
				"credencial-nova-segura", null);
		assertEquals(200, autenticacaoFinal.getStatus());
		assertTrue(autenticacaoFinal.getContentAsString().contains("\"alteracaoCredencialPendente\":false"));
	}

	@Test
	void apenasGestorPodeCadastrarProfessorNaTrilha() throws Exception {
		var negada = chamar("POST", "/backend/cesaredu/professor/cadastrar", "professor", "professor", """
				{"nome":"Professor de teste","cpf":"10987654321","email":"professor.teste@cesaredu.local","trilha":"%s"}
				""".formatted(trilha));
		assertEquals(403, negada.getStatus(), negada.getContentAsString());

		var inclusao = chamar("POST", "/backend/cesaredu/professor/cadastrar", "gestor@cesaredu.local", "gestor", """
				{"nome":"Professor de teste","cpf":"10987654321","email":"professor.teste@cesaredu.local","trilha":"%s"}
				""".formatted(trilha));
		var corpo = inclusao.getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
		assertEquals(200, inclusao.getStatus(), corpo);
		assertTrue(corpo.contains("\"senhaProvisoria\""), corpo);
		var usuarioId = campo(corpo, "usuarioId");
		assertEquals(1, jdbc.queryForObject(
				"select count(*) from VPT_VINCULO_PROFESSOR_TRILHA where USU_ID = ?", Integer.class,
				Long.valueOf(usuarioId)));
	}

	private static String campo(String json, String nome) {
		var padrao = java.util.regex.Pattern.compile("\"" + nome + "\":\"([^\"]+)\"");
		var encontrado = padrao.matcher(json);
		assertTrue(encontrado.find(), json);
		return encontrado.group(1);
	}
}
