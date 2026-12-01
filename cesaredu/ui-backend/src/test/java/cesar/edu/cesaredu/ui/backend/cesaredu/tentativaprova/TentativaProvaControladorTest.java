package cesar.edu.cesaredu.ui.backend.cesaredu.tentativaprova;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import cesar.edu.cesaredu.ui.backend.AprendizagemControladorTesteBase;

/** Testa a API REST da realização da prova pelo servidor (MIRCIO-F1 RN7 a RN9). */
class TentativaProvaControladorTest extends AprendizagemControladorTesteBase {
	private static final String BASE = "/backend/cesaredu/tentativa-prova";

	@Autowired
	private JdbcTemplate jdbc;

	/** Prova de duas questões em que a alternativa 1 é sempre a correta, com nota de corte 60. */
	private void criarProva(CursoDeTeste curso) {
		jdbc.update("insert into PRO_PROVA (CUR_ID, PRO_NOTA_CORTE) values (?, 60)", Long.valueOf(curso.identificador()));
		var prova = jdbc.queryForObject("select max(PRO_ID) from PRO_PROVA", Long.class);
		for (var indice = 0; indice < 2; indice++) {
			jdbc.update("insert into QUE_QUESTAO (PRO_ID, QUE_INDICE, QUE_ENUNCIADO) values (?, ?, ?)", prova, indice,
					"Pergunta " + (indice + 1));
			var questao = jdbc.queryForObject("select max(QUE_ID) from QUE_QUESTAO", Long.class);
			jdbc.update("insert into ALT_ALTERNATIVA (QUE_ID, ALT_INDICE, ALT_TEXTO, ALT_CORRETA) values (?, 0, 'Certa', true)",
					questao);
			jdbc.update("insert into ALT_ALTERNATIVA (QUE_ID, ALT_INDICE, ALT_TEXTO, ALT_CORRETA) values (?, 1, 'Errada', false)",
					questao);
		}
	}

	private static String corpo(CursoDeTeste curso, String alternativas) {
		return "{\"curso\":\"%s\",\"alternativas\":[%s]}".formatted(curso.identificador(), alternativas);
	}

	@Test
	void servidorMatriculadoLeAProvaSemGabaritoEFazVariasTentativas() throws Exception {
		var curso = criarCurso("PUBLICADO", 1);
		criarProva(curso);
		var servidor = basico("servidor");
		assertEquals(200, matricular(curso, servidor).status());

		var prova = get(BASE + "/prova?curso=" + curso.identificador(), servidor);
		assertEquals(200, prova.status(), prova.corpo());
		assertTrue(prova.corpo().contains("\"proximaTentativa\":1") && prova.corpo().contains("Pergunta 1"), prova.corpo());
		assertFalse(prova.corpo().contains("correta"), "o gabarito não pode sair na prova: " + prova.corpo());

		var errada = postJson(BASE + "/realizar", corpo(curso, "2,1"), servidor);
		assertEquals(200, errada.status(), errada.corpo());
		assertTrue(errada.corpo().contains("\"numero\":1") && errada.corpo().contains("\"nota\":50"), errada.corpo());
		assertTrue(errada.corpo().contains("\"aprovada\":false") && errada.corpo().contains("\"acertos\":1"), errada.corpo());
		assertTrue(errada.corpo().contains("\"marcada\":\"Errada\"") && errada.corpo().contains("\"correta\":\"Certa\""),
				errada.corpo());

		var certa = postJson(BASE + "/realizar", corpo(curso, "1,1"), servidor);
		assertEquals(200, certa.status(), certa.corpo());
		assertTrue(certa.corpo().contains("\"numero\":2") && certa.corpo().contains("\"nota\":100")
				&& certa.corpo().contains("\"aprovada\":true"), certa.corpo());

		var tentativas = get(BASE + "/pesquisa?curso=" + curso.identificador(), servidor);
		assertEquals(200, tentativas.status(), tentativas.corpo());
		assertTrue(tentativas.corpo().indexOf("\"numero\":1") < tentativas.corpo().indexOf("\"numero\":2"),
				tentativas.corpo());
		assertTrue(get(BASE + "/prova?curso=" + curso.identificador(), servidor).corpo().contains("\"proximaTentativa\":3"));
	}

	@Test
	void tentativaIncompletaOuComAlternativaInexistenteERecusada() throws Exception {
		var curso = criarCurso("PUBLICADO", 1);
		criarProva(curso);
		var servidor = basico("servidor");
		assertEquals(200, matricular(curso, servidor).status());

		assertEquals(422, postJson(BASE + "/realizar", corpo(curso, "1"), servidor).status(), "questão sem resposta");
		assertEquals(422, postJson(BASE + "/realizar", corpo(curso, "1,3"), servidor).status(), "alternativa inexistente");
		assertEquals(400, postJson(BASE + "/realizar", corpo(curso, "1,0"), servidor).status(), "alternativa abaixo de 1");
		assertTrue(get(BASE + "/pesquisa?curso=" + curso.identificador(), servidor).corpo().equals("[]"));
	}

	@Test
	void semMatriculaSemProvaOuForaDoPapelDeServidorERecusado() throws Exception {
		var curso = criarCurso("PUBLICADO", 1);
		criarProva(curso);
		var semProva = criarCurso("PUBLICADO", 1);
		var servidor = basico("servidor");
		assertEquals(200, matricular(semProva, servidor).status());

		assertEquals(409, get(BASE + "/prova?curso=" + curso.identificador(), servidor).status(), "sem matrícula");
		assertEquals(409, postJson(BASE + "/realizar", corpo(curso, "1,1"), servidor).status(), "sem matrícula");
		assertEquals(409, get(BASE + "/prova?curso=" + semProva.identificador(), servidor).status(), "curso sem prova");
		assertEquals(403, get(BASE + "/prova?curso=" + curso.identificador(), basico("professor")).status(), "professor");
		assertEquals(403, postJson(BASE + "/realizar", corpo(curso, "1,1"), basico("a")).status(), "administrador");
	}

	@Test
	void soOAutorConsultaATentativa() throws Exception {
		var curso = criarCurso("PUBLICADO", 1);
		criarProva(curso);
		var autor = aluno("autor-da-tentativa");
		var outro = aluno("outro-servidor");
		assertEquals(200, matricular(curso, autor).status());
		var realizada = postJson(BASE + "/realizar", corpo(curso, "1,1"), autor);
		var identificador = realizada.corpo().replaceAll(".*\"identificador\":\"(\\d+)\".*", "$1");

		var propria = get(BASE + "/" + identificador, autor);
		assertEquals(200, propria.status(), propria.corpo());
		assertTrue(propria.corpo().contains("Pergunta 1"), propria.corpo());
		assertEquals(403, get(BASE + "/" + identificador, outro).status());
	}
}
