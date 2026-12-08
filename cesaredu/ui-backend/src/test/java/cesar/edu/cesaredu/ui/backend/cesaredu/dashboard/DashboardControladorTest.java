package cesar.edu.cesaredu.ui.backend.cesaredu.dashboard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import cesar.edu.cesaredu.BackendAplicacao;

@SpringBootTest(classes = BackendAplicacao.class)
class DashboardControladorTest {
	private static final AtomicInteger SEQUENCIA = new AtomicInteger();
	private static final String BASE = "/backend/cesaredu/dashboard";

	@Autowired
	private WebApplicationContext contexto;

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private PasswordEncoder codificadorSenha;

	private MockMvc mvc;
	private String trilha;
	private String outraTrilha;
	private String trilhaComparativa;
	private long matriculaId;

	@BeforeEach
	void prepararDados() {
		mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
		var sequencia = SEQUENCIA.incrementAndGet();
		var gestorId = jdbc.queryForObject("select USU_ID from USU_USUARIO where USU_EMAIL_CONTATO = ?", Long.class,
				"gestor@cesaredu.local");
		var outroGestor = criarUsuario("Gestor de outra trilha " + sequencia, "GESTOR",
				"gestor-dashboard-" + sequencia + "@cesaredu.local");
		trilha = criarTrilha(gestorId, "Trilha do dashboard " + sequencia);
		trilhaComparativa = criarTrilha(gestorId, "Trilha comparativa " + sequencia);
		outraTrilha = criarTrilha(Long.valueOf(outroGestor), "Trilha alheia " + sequencia);

		var professor = criarUsuario("Professor dashboard " + sequencia, "PROFESSOR",
				"professor-dashboard-" + sequencia + "@cesaredu.local");
		var servidor = criarUsuario("Servidor visível " + sequencia, "SERVIDOR",
				"servidor-dashboard-" + sequencia + "@cesaredu.local");
		jdbc.update("insert into VPT_VINCULO_PROFESSOR_TRILHA (USU_ID, TDA_ID) values (?, ?)",
				Long.valueOf(professor), Long.valueOf(trilha));
		jdbc.update("insert into MTR_MATRICULA_TRILHA (USU_ID, TDA_ID, MTR_ATIVA) values (?, ?, true)",
				Long.valueOf(servidor), Long.valueOf(trilha));

		var cursoId = criarCurso(professor, "Curso analítico " + sequencia);
		matriculaId = criarMatricula(cursoId, servidor);
		var aulaId = criarAula(cursoId, "Aula analítica " + sequencia);
		jdbc.update("""
				insert into PRA_PROGRESSO_AULA
					(MTC_ID, AUL_ID, PRA_CONCLUIDA, PRA_DATA_CONCLUSAO)
				values (?, ?, true, ?)
				""", matriculaId, aulaId, LocalDate.now());
		jdbc.update("insert into LES_LOG_ESTUDO (LES_SERVIDOR, LES_DATA) values (?, ?)", servidor,
				LocalDate.now());
		var provaId = criarProva(cursoId);
		jdbc.update("""
				insert into TEN_TENTATIVA_PROVA
					(PRO_ID, MTC_ID, TEN_NUMERO, TEN_NOTA, TEN_NOTA_CORTE_APLICADA, TEN_ENVIADA_EM)
				values (?, ?, 1, 80, 70, ?)
				""", provaId, matriculaId, Timestamp.from(Instant.now()));
		jdbc.update("insert into AVC_AVALIACAO_CURSO (MTC_ID, AVC_NOTA, AVC_ATUALIZADO_EM) values (?, 4, ?)",
				matriculaId, Timestamp.from(Instant.now()));
	}

	@Test
	void mostraIndicadoresDaTrilhaEIsolaConsultasDoGestor() throws Exception {
		var resposta = get(BASE + "?trilha=" + trilha, "gestor@cesaredu.local", "gestor");
		assertEquals(200, resposta.getStatus(), resposta.getContentAsString());
		var corpo = resposta.getContentAsString(StandardCharsets.UTF_8);
		assertTrue(corpo.contains("Servidor visível"), corpo);
		assertTrue(corpo.contains("Curso analítico"), corpo);
		assertTrue(corpo.contains("\"servidoresAtivos\":1"), corpo);
		assertTrue(corpo.contains("\"taxaConclusao\":100.0"), corpo);
		assertTrue(corpo.contains("\"aprovacaoPrimeiraTentativa\":100.0"), corpo);
		assertTrue(corpo.contains("\"horasConcluidasMes\":1"), corpo);
		assertTrue(corpo.contains("\"matriculasNovas\":1"), corpo);
		assertTrue(corpo.contains("\"concluidas\":1"), corpo);
		assertTrue(corpo.contains("\"notasFinais\":[80]"), corpo);
		assertTrue(corpo.contains("Trilha comparativa"), corpo);
		assertFalse(corpo.contains("Trilha alheia"), corpo);
		assertEquals(403, get(BASE + "?trilha=" + outraTrilha, "gestor@cesaredu.local", "gestor").getStatus());
		assertEquals(401, get(BASE, "a", "a").getStatus());
	}

	@Test
	void filtrosTemporaisIgnoramTentativasSemInstante() throws Exception {
		jdbc.update("update TEN_TENTATIVA_PROVA set TEN_ENVIADA_EM = null where MTC_ID = ?", matriculaId);
		jdbc.update("update AVC_AVALIACAO_CURSO set AVC_ATUALIZADO_EM = null where MTC_ID = ?", matriculaId);

		var resposta = get(BASE + "?trilha=" + trilha + "&periodo=30", "gestor@cesaredu.local", "gestor");
		assertEquals(200, resposta.getStatus(), resposta.getContentAsString());
		assertTrue(resposta.getContentAsString().contains("\"aprovacaoPrimeiraTentativa\":0.0"),
				resposta.getContentAsString());
	}

	@Test
	void persisteVisualizacaoEConsultaAuditoriaNoEscopoDoGestor() throws Exception {
		var salvar = mvc.perform(MockMvcRequestBuilders.post(BASE + "/visualizacoes")
				.with(httpBasic("gestor@cesaredu.local", "gestor")).with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"nome":"Minha trilha","trilha":"%s","periodo":"30","metaHorasMensais":12,
						 "layout":"{\\"coluna\\":\\"nota\\",\\"direcao\\":\\"desc\\"}"}
						""".formatted(trilha)))
				.andReturn().getResponse();
		assertEquals(200, salvar.getStatus(), salvar.getContentAsString());

		var visualizacoes = get(BASE + "/visualizacoes", "gestor@cesaredu.local", "gestor");
		assertEquals(200, visualizacoes.getStatus(), visualizacoes.getContentAsString());
		assertTrue(visualizacoes.getContentAsString().contains("\"nome\":\"Minha trilha\""),
				visualizacoes.getContentAsString());
		assertTrue(visualizacoes.getContentAsString().contains("\"metaHorasMensais\":12"),
				visualizacoes.getContentAsString());
		assertTrue(visualizacoes.getContentAsString().contains("\\\"coluna\\\":\\\"nota\\\""),
				visualizacoes.getContentAsString());

		var auditoria = get(BASE + "/auditoria", "gestor@cesaredu.local", "gestor");
		assertEquals(200, auditoria.getStatus(), auditoria.getContentAsString());
		assertTrue(auditoria.getContentAsString().contains("salvar_visualizacao"), auditoria.getContentAsString());
		assertFalse(get(BASE + "/visualizacoes", "a", "a").getContentAsString().contains("Minha trilha"));
	}

	@Test
	void rejeitaAcessoSemAutenticacao() throws Exception {
		assertEquals(401, mvc.perform(MockMvcRequestBuilders.get(BASE)).andReturn().getResponse().getStatus());
	}

	private org.springframework.mock.web.MockHttpServletResponse get(String caminho, String usuario, String senha)
			throws Exception {
		return mvc.perform(MockMvcRequestBuilders.get(caminho).with(httpBasic(usuario, senha))).andReturn()
				.getResponse();
	}

	private String criarUsuario(String nome, String perfil, String email) {
		var cpf = "%011d".formatted(8_000_000_000L + SEQUENCIA.incrementAndGet());
		jdbc.update("""
				insert into USU_USUARIO
					(USU_NOME, USU_CPF, USU_EMAIL_CONTATO, USU_PERFIL, USU_ATIVO,
					 USU_CREDENCIAL_CODIFICADA, USU_ALTERACAO_CREDENCIAL_PENDENTE)
				values (?, ?, ?, ?, true, ?, false)
				""", nome, cpf, email, perfil, codificadorSenha.encode("dashboard"));
		return jdbc.queryForObject("select USU_ID from USU_USUARIO where USU_EMAIL_CONTATO = ?", Long.class, email)
				.toString();
	}

	private String criarTrilha(Long gestor, String nome) {
		jdbc.update("insert into TDA_TRILHA_APRENDIZAGEM (TDA_NOME, USU_ID) values (?, ?)", nome, gestor);
		return jdbc.queryForObject("select TDA_ID from TDA_TRILHA_APRENDIZAGEM where TDA_NOME = ?", Long.class, nome)
				.toString();
	}

	private Long criarCurso(String professor, String titulo) {
		jdbc.update("""
				insert into CUR_CURSO (CUR_TITULO, CUR_DESCRICAO, CUR_SITUACAO, CUR_PROFESSOR)
				values (?, 'Descrição de teste', 'PUBLICADO', ?)
				""", titulo, professor);
		return jdbc.queryForObject("select CUR_ID from CUR_CURSO where CUR_TITULO = ?", Long.class, titulo);
	}

	private Long criarMatricula(Long curso, String servidor) {
		jdbc.update("""
				insert into MTC_MATRICULA_CURSO
					(CUR_ID, MTC_SERVIDOR, MTC_SITUACAO, MTC_PERCENTUAL_CONCLUSAO)
				values (?, ?, 'CONCLUIDA', 100)
				""", curso, servidor);
		return jdbc.queryForObject("select MTC_ID from MTC_MATRICULA_CURSO where CUR_ID = ? and MTC_SERVIDOR = ?",
				Long.class, curso, servidor);
	}

	private Long criarAula(Long curso, String titulo) {
		jdbc.update("insert into MOD_MODULO (CUR_ID, MOD_TITULO, MOD_DESCRICAO, MOD_POSICAO) values (?, ?, '', 1)",
				curso, "Módulo " + titulo);
		var modulo = jdbc.queryForObject("select MOD_ID from MOD_MODULO where CUR_ID = ?", Long.class, curso);
		jdbc.update("""
				insert into AUL_AULA
					(MOD_ID, AUL_TITULO, AUL_DESCRICAO, AUL_DURACAO_MINUTOS, AUL_CONTEUDO, AUL_POSICAO, AUL_SITUACAO)
				values (?, ?, '', 60, '', 1, 'ATIVA')
				""", modulo, titulo);
		return jdbc.queryForObject("select AUL_ID from AUL_AULA where MOD_ID = ?", Long.class, modulo);
	}

	private Long criarProva(Long curso) {
		jdbc.update("insert into PRO_PROVA (CUR_ID, PRO_NOTA_CORTE) values (?, 70)", curso);
		return jdbc.queryForObject("select PRO_ID from PRO_PROVA where CUR_ID = ?", Long.class, curso);
	}
}
