package cesar.edu.cesaredu.ui.backend.cesaredu.outratrilha;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import cesar.edu.cesaredu.BackendAplicacao;

/**
 * Testa a solicitação de acesso a trilhas pela API, de ponta a ponta (AMANDA-F1): segurança real, o `solicitar` da
 * ERIC-F3 com a justificativa validada e o evento publicado, a notificação ao gestor e as listagens de leitura.
 */
@SpringBootTest(classes = BackendAplicacao.class)
class SolicitacaoTrilhaControladorTest {
	private static final AtomicInteger SEQUENCIA = new AtomicInteger();
	private static final String SOLICITAR = "/backend/cesaredu/solicitacao-acesso-trilha/solicitar";
	private static final String OUTRAS_TRILHAS = "/backend/cesaredu/outra-trilha";
	private static final String NOTIFICACOES = "/backend/cesaredu/notificacao/minhas";
	private static final String SENHA = "senha-de-teste";
	private static final String JUSTIFICATIVA = "Preciso aprender gestão de contratos";

	@Autowired
	private WebApplicationContext contexto;

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private PasswordEncoder codificadorSenha;

	private MockMvc mvc;
	private long gestorId;
	private String trilha;
	private String nomeDaTrilha;
	private String servidorId;
	private String servidorEmail;
	private String outroGestorEmail;

	@BeforeEach
	void prepararDados() {
		mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
		gestorId = jdbc.queryForObject("select USU_ID from USU_USUARIO where USU_EMAIL_CONTATO = ?", Long.class,
				"gestor@cesaredu.local");
		var sequencia = SEQUENCIA.incrementAndGet();
		nomeDaTrilha = "Trilha F1 " + sequencia;
		trilha = criarTrilha(gestorId, nomeDaTrilha);
		var servidor = criarUsuario("Servidor F1 " + sequencia, "SERVIDOR", "servidor-f1-" + sequencia + "@cesaredu.local");
		servidorId = servidor.id();
		servidorEmail = servidor.email();
		outroGestorEmail = criarUsuario("Gestor F1 " + sequencia, "GESTOR", "gestor-f1-" + sequencia + "@cesaredu.local")
				.email();
	}

	// ----- RN1: o pedido e a situação dele nas outras trilhas -----

	@Test
	void servidorVeATrilhaComoDisponivelEDepoisDeSolicitarComoPendente() throws Exception {
		assertEquals("DISPONIVEL", situacaoDaTrilha(chamar("GET", OUTRAS_TRILHAS, servidorEmail, null).getContentAsString()));

		var pedido = solicitar(servidorEmail, trilha, JUSTIFICATIVA);

		assertEquals(200, pedido.getStatus(), pedido.getContentAsString());
		assertEquals("PENDENTE", situacaoDaTrilha(chamar("GET", OUTRAS_TRILHAS, servidorEmail, null).getContentAsString()));
	}

	@Test
	void trilhaComMatriculaAtivaSaiDaListaMasComMatriculaInativaContinua() throws Exception {
		jdbc.update("insert into MTR_MATRICULA_TRILHA (USU_ID, TDA_ID, MTR_ATIVA) values (?, ?, true)",
				Long.valueOf(servidorId), Long.valueOf(trilha));
		assertFalse(chamar("GET", OUTRAS_TRILHAS, servidorEmail, null).getContentAsString().contains(nomeDaTrilha));

		jdbc.update("update MTR_MATRICULA_TRILHA set MTR_ATIVA = false where USU_ID = ? and TDA_ID = ?",
				Long.valueOf(servidorId), Long.valueOf(trilha));
		assertEquals("DISPONIVEL", situacaoDaTrilha(chamar("GET", OUTRAS_TRILHAS, servidorEmail, null).getContentAsString()));
	}

	@Test
	void pedidoRejeitadoApareceComoRejeitadaENaoImpedeUmNovoPedido() throws Exception {
		jdbc.update("""
				insert into SAT_SOLICITACAO_ACESSO_TRILHA (USU_ID, TDA_ID, SAT_JUSTIFICATIVA, SAT_SITUACAO, SAT_PARECER)
				values (?, ?, 'Pedido antigo', 'REJEITADA', 'Parecer com mais de dez caracteres')
				""", Long.valueOf(servidorId), Long.valueOf(trilha));
		assertEquals("REJEITADA", situacaoDaTrilha(chamar("GET", OUTRAS_TRILHAS, servidorEmail, null).getContentAsString()));

		var novo = solicitar(servidorEmail, trilha, JUSTIFICATIVA);

		assertEquals(200, novo.getStatus(), novo.getContentAsString());
		assertEquals("PENDENTE", situacaoDaTrilha(chamar("GET", OUTRAS_TRILHAS, servidorEmail, null).getContentAsString()));
	}

	@Test
	void soServidorConsultaAsOutrasTrilhas() throws Exception {
		assertEquals(403, chamar("GET", OUTRAS_TRILHAS, "gestor@cesaredu.local", "gestor", null).getStatus());
		assertEquals(403, chamar("GET", OUTRAS_TRILHAS, "gestor", "gestor", null).getStatus());
		assertEquals(401, mvc.perform(MockMvcRequestBuilders.get(OUTRAS_TRILHAS)).andReturn().getResponse().getStatus());
	}

	// ----- RN2: justificativa de 10 a 500 caracteres -----

	@Test
	void justificativaForaDoTamanhoEhRecusadaENaoGravaNemNotifica() throws Exception {
		// Texto curto ou longo demais chega ao domínio, que responde 422 com a mensagem da RN2.
		for (var justificativa : new String[] { "curta", "a".repeat(501) }) {
			var resposta = solicitar(servidorEmail, trilha, justificativa);

			assertEquals(422, resposta.getStatus(), resposta.getContentAsString());
			assertTrue(resposta.getContentAsString().contains("entre 10 e 500 caracteres"), resposta.getContentAsString());
		}
		// Texto só com espaços é barrado antes, pela validação @NotBlank da requisição da ERIC-F3 (400).
		var emBranco = solicitar(servidorEmail, trilha, "         ");
		assertTrue(emBranco.getStatus() == 400 || emBranco.getStatus() == 422,
				emBranco.getStatus() + " " + emBranco.getContentAsString());

		assertEquals(0, pedidosDoServidor());
		assertEquals(0, notificacoesSobreATrilha());
	}

	@Test
	void justificativaNosLimitesEhAceita() throws Exception {
		assertEquals(200, solicitar(servidorEmail, trilha, "a".repeat(10)).getStatus());

		var outraTrilha = criarTrilha(gestorId, nomeDaTrilha + " B");
		assertEquals(200, solicitar(servidorEmail, outraTrilha, "a".repeat(500)).getStatus());
		assertEquals(2, pedidosDoServidor());
	}

	// ----- RN3: notificação ao gestor da trilha -----

	@Test
	void gestorDaTrilhaRecebeANotificacaoEOutrosUsuariosNao() throws Exception {
		assertEquals(200, solicitar(servidorEmail, trilha, JUSTIFICATIVA).getStatus());

		var doGestor = chamar("GET", NOTIFICACOES, "gestor@cesaredu.local", "gestor", null);
		assertEquals(200, doGestor.getStatus(), doGestor.getContentAsString());
		assertTrue(doGestor.getContentAsString().contains("solicitou acesso à trilha " + nomeDaTrilha),
				doGestor.getContentAsString());
		assertTrue(doGestor.getContentAsString().contains("Servidor F1"), doGestor.getContentAsString());
		assertTrue(doGestor.getContentAsString().contains("\"lida\":false"), doGestor.getContentAsString());

		assertEquals("[]", chamar("GET", NOTIFICACOES, outroGestorEmail, null).getContentAsString());
		assertEquals("[]", chamar("GET", NOTIFICACOES, servidorEmail, null).getContentAsString());
		assertEquals(1, notificacoesSobreATrilha());
	}

	@Test
	void pedidoDuplicadoEhRecusadoENaoGeraNovaNotificacao() throws Exception {
		assertEquals(200, solicitar(servidorEmail, trilha, JUSTIFICATIVA).getStatus());

		var repetido = solicitar(servidorEmail, trilha, JUSTIFICATIVA);

		assertTrue(repetido.getStatus() >= 400 && repetido.getStatus() < 500,
				repetido.getStatus() + " " + repetido.getContentAsString());
		assertEquals(1, pedidosDoServidor());
		assertEquals(1, notificacoesSobreATrilha());
	}

	@Test
	void notificacoesExigemAutenticacao() throws Exception {
		assertEquals(401, mvc.perform(MockMvcRequestBuilders.get(NOTIFICACOES)).andReturn().getResponse().getStatus());
	}

	@Test
	void documentacaoOpenApiDescreveOsEndpointsDaF1() throws Exception {
		var documentacao = mvc.perform(MockMvcRequestBuilders.get("/v3/api-docs")).andReturn().getResponse();
		var json = documentacao.getContentAsString(StandardCharsets.UTF_8);

		assertEquals(200, documentacao.getStatus(), json);
		assertTrue(json.contains("\"" + OUTRAS_TRILHAS + "\""), json);
		assertTrue(json.contains("\"" + NOTIFICACOES + "\""), json);
		assertTrue(json.contains("Trilhas que o aluno pode solicitar"), json);
		assertTrue(json.contains("Minhas notificações"), json);
	}

	// ----- apoio -----

	private int pedidosDoServidor() {
		return jdbc.queryForObject("select count(*) from SAT_SOLICITACAO_ACESSO_TRILHA where USU_ID = ?", Integer.class,
				Long.valueOf(servidorId));
	}

	private int notificacoesSobreATrilha() {
		return jdbc.queryForObject("select count(*) from NOT_NOTIFICACAO where NOT_MENSAGEM like ?", Integer.class,
				"%trilha " + nomeDaTrilha + ".");
	}

	/** Situação do pedido da trilha deste teste, lida do objeto JSON que tem o nome dela. */
	private String situacaoDaTrilha(String corpo) {
		var objeto = Pattern.compile("\\{[^{}]*\"nome\":\"" + Pattern.quote(nomeDaTrilha) + "\"[^{}]*\\}").matcher(corpo);
		assertTrue(objeto.find(), "A trilha " + nomeDaTrilha + " não está na lista: " + corpo);
		var situacao = Pattern.compile("\"situacaoDoPedido\":\"(\\w+)\"").matcher(objeto.group());
		assertTrue(situacao.find(), objeto.group());
		return situacao.group(1);
	}

	private MockHttpServletResponse solicitar(String email, String idTrilha, String justificativa) throws Exception {
		return chamar("POST", SOLICITAR, email, "{\"trilha\":\"%s\",\"justificativa\":\"%s\"}".formatted(idTrilha, justificativa));
	}

	private MockHttpServletResponse chamar(String metodo, String caminho, String email, String corpo) throws Exception {
		return chamar(metodo, caminho, email, SENHA, corpo);
	}

	private MockHttpServletResponse chamar(String metodo, String caminho, String usuario, String senha, String corpo)
			throws Exception {
		var requisicao = MockMvcRequestBuilders.request(HttpMethod.valueOf(metodo), caminho).with(httpBasic(usuario, senha));
		if (corpo != null) {
			requisicao = requisicao.with(csrf()).contentType(MediaType.APPLICATION_JSON).content(corpo);
		}
		return mvc.perform(requisicao).andReturn().getResponse();
	}

	private UsuarioTeste criarUsuario(String nome, String perfil, String email) {
		var cpf = "%011d".formatted(2_000_000_000L + SEQUENCIA.incrementAndGet());
		jdbc.update("""
				insert into USU_USUARIO
					(USU_NOME, USU_CPF, USU_EMAIL_CONTATO, USU_PERFIL, USU_ATIVO,
					 USU_CREDENCIAL_CODIFICADA, USU_ALTERACAO_CREDENCIAL_PENDENTE)
				values (?, ?, ?, ?, true, ?, false)
				""", nome, cpf, email, perfil, codificadorSenha.encode(SENHA));
		var id = jdbc.queryForObject("select USU_ID from USU_USUARIO where USU_EMAIL_CONTATO = ?", Long.class, email);
		return new UsuarioTeste(id.toString(), email);
	}

	private String criarTrilha(long responsavelId, String nome) {
		jdbc.update("insert into TDA_TRILHA_APRENDIZAGEM (TDA_NOME, USU_ID) values (?, ?)", nome, responsavelId);
		return jdbc.queryForObject("select TDA_ID from TDA_TRILHA_APRENDIZAGEM where TDA_NOME = ?", Long.class, nome)
				.toString();
	}

	private record UsuarioTeste(String id, String email) {
	}
}
