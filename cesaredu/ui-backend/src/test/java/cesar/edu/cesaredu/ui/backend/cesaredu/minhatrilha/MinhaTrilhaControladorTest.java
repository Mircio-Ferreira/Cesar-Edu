package cesar.edu.cesaredu.ui.backend.cesaredu.minhatrilha;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import cesar.edu.cesaredu.ui.backend.AprendizagemControladorTesteBase;

/** Testa a lista das trilhas do servidor e o feed de avisos dela, com o nome do gestor (MIRCIO-F3 RN3). */
class MinhaTrilhaControladorTest extends AprendizagemControladorTesteBase {
	private static final String BASE = "/backend/cesaredu/minha-trilha";

	@Autowired
	private JdbcTemplate jdbc;

	@Test
	void servidorVeSomenteAsTrilhasComMatriculaAtivaEOFeedComONomeDoGestor() throws Exception {
		var servidor = basico("servidor");
		criarCurso("PUBLICADO", 1);

		var minhas = get(BASE, servidor);
		assertEquals(200, minhas.status(), minhas.corpo());
		assertTrue(minhas.corpo().contains("\"nome\":\"Trilha de teste\""), minhas.corpo());
		assertTrue(minhas.corpo().contains("\"gestorNome\":\"Usuário de teste "), minhas.corpo());
		var trilha = minhas.corpo().replaceAll(".*\"trilha\":\"?(\\d+)\"?.*", "$1");

		var gestor = jdbc.queryForObject("select USU_ID from TDA_TRILHA_APRENDIZAGEM where TDA_ID = ?", Long.class,
				Long.valueOf(trilha));
		jdbc.update("insert into AVI_AVISO (TDA_ID, USU_ID, AVI_CONTEUDO, AVI_INSTANTE) values (?, ?, 'Aviso da trilha', current_timestamp)",
				Long.valueOf(trilha), gestor);
		var feed = get("/backend/cesaredu/aviso/feed?trilha=" + trilha, servidor);
		assertEquals(200, feed.status(), feed.corpo());
		assertTrue(feed.corpo().contains("Aviso da trilha") && feed.corpo().contains("\"gestorNome\":\"Usuário de teste "),
				feed.corpo());

		var deOutraTrilha = get("/backend/cesaredu/aviso/feed?trilha=" + trilha, alunoDeOutraTrilha());
		assertEquals(403, deOutraTrilha.status(), "aluno de outra trilha não lê o feed");
		assertEquals("[]", get(BASE, alunoSemTrilha()).corpo());
	}

	@Test
	void gestorVeSomenteAsTrilhasDeQueEResponsavel() throws Exception {
		var trilha = trilhaDeTesteId();

		var minhas = get(BASE, gestorDaTrilha());
		assertEquals(200, minhas.status(), minhas.corpo());
		assertTrue(minhas.corpo().contains("\"nome\":\"Trilha de teste\"") && minhas.corpo().contains("\"trilha\":\"" + trilha + "\""),
				minhas.corpo());
		assertEquals(1, minhas.corpo().split("\"trilha\"", -1).length - 1, "só a trilha dele");

		assertEquals("[]", get(BASE, alunoSemTrilha()).corpo());
	}

	@Test
	void soOServidorOuOGestorConsultaAsPropriasTrilhas() throws Exception {
		assertEquals(403, get(BASE, basico("professor")).status());
		assertEquals(403, get(BASE, basico("u")).status());
	}
}
