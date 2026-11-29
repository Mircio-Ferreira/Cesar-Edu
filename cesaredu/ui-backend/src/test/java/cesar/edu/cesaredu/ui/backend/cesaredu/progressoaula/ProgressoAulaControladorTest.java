package cesar.edu.cesaredu.ui.backend.cesaredu.progressoaula;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import cesar.edu.cesaredu.ui.backend.AprendizagemControladorTesteBase;

/** Testa a API REST da conclusão de aulas, do percentual e da sequência de estudo (AMANDA-F2 RN1, RN2 e RN3). */
class ProgressoAulaControladorTest extends AprendizagemControladorTesteBase {
	private static final String SEQUENCIA = "/backend/cesaredu/progresso-aula/sequencia";

	private String aulasDoCurso(CursoDeTeste curso, org.springframework.test.web.servlet.request.RequestPostProcessor usuario)
			throws Exception {
		return get("/backend/cesaredu/progresso-aula/pesquisa?curso=" + curso.identificador(), usuario).corpo();
	}

	@Test
	void concluirUmaAulaAtualizaOPercentualOLogEAsAulas() throws Exception {
		var curso = criarCurso("PUBLICADO", 4);
		var aluno = aluno("aluno-progresso-1");
		assertEquals(200, matricular(curso, aluno).status());

		var conclusao = concluir(curso, 1, aluno);

		assertEquals(200, conclusao.status(), conclusao.corpo());
		var meusCursos = meusCursos(curso, aluno).corpo();
		assertTrue(meusCursos.contains("\"percentualConclusao\":25"), meusCursos);
		assertTrue(meusCursos.contains("\"situacao\":\"ATIVA\""), meusCursos);
		var aulas = aulasDoCurso(curso, aluno);
		assertTrue(aulas.contains("\"concluida\":true"), aulas);
		assertTrue(aulas.contains("\"concluida\":false"), aulas);
		assertTrue(aulas.contains("\"duracaoMinutos\":10"), aulas);
		assertTrue(aulas.contains("\"conteudo\":\"https://exemplo.com/aula\""), aulas);
		assertTrue(get(SEQUENCIA, aluno).corpo().contains("\"dias\":1"), get(SEQUENCIA, aluno).corpo());
	}

	@Test
	void concluirTodasAsAulasConcluiAMatricula() throws Exception {
		var curso = criarCurso("PUBLICADO", 2);
		var aluno = aluno("aluno-progresso-2");
		assertEquals(200, matricular(curso, aluno).status());

		assertEquals(200, concluir(curso, 1, aluno).status());
		assertEquals(200, concluir(curso, 2, aluno).status());

		var meusCursos = meusCursos(curso, aluno).corpo();
		assertTrue(meusCursos.contains("\"percentualConclusao\":100"), meusCursos);
		assertTrue(meusCursos.contains("\"situacao\":\"CONCLUIDA\""), meusCursos);
		// A matrícula concluída mantém o acesso às aulas (RN1).
		assertEquals(200, get("/backend/cesaredu/progresso-aula/pesquisa?curso=" + curso.identificador(), aluno).status());
		// A sequência continua em 1, porque as duas aulas foram concluídas no mesmo dia (RN3).
		assertTrue(get(SEQUENCIA, aluno).corpo().contains("\"dias\":1"));
	}

	@Test
	void naoConcluiAMesmaAulaDuasVezes() throws Exception {
		var curso = criarCurso("PUBLICADO", 4);
		var aluno = aluno("aluno-progresso-3");
		assertEquals(200, matricular(curso, aluno).status());
		assertEquals(200, concluir(curso, 1, aluno).status());

		var segunda = concluir(curso, 1, aluno);

		assertEquals(409, segunda.status(), segunda.corpo());
		assertTrue(segunda.corpo().contains("já foi concluída"), segunda.corpo());
		assertTrue(meusCursos(curso, aluno).corpo().contains("\"percentualConclusao\":25"));
	}

	@Test
	void semMatriculaNaoConcluiAulaNemVeAsAulas() throws Exception {
		var curso = criarCurso("PUBLICADO", 4);
		var aluno = aluno("aluno-progresso-4");

		var conclusao = concluir(curso, 1, aluno);
		var aulas = get("/backend/cesaredu/progresso-aula/pesquisa?curso=" + curso.identificador(), aluno);

		assertEquals(409, conclusao.status(), conclusao.corpo());
		assertTrue(conclusao.corpo().contains("É necessária matrícula ativa no curso"), conclusao.corpo());
		assertEquals(409, aulas.status(), aulas.corpo());
	}

	@Test
	void aulaDeOutroCursoERecusada() throws Exception {
		var curso = criarCurso("PUBLICADO", 2);
		var outroCurso = criarCurso("PUBLICADO", 2);
		var aluno = aluno("aluno-progresso-5");
		assertEquals(200, matricular(curso, aluno).status());

		var resposta = post("/backend/cesaredu/progresso-aula/cursos/" + curso.identificador() + "/aulas/"
				+ outroCurso.aulas().get(0) + "/concluir", aluno);

		assertEquals(422, resposta.status(), resposta.corpo());
		assertFalse(meusCursos(curso, aluno).corpo().contains("\"percentualConclusao\":50"));
	}

	@Test
	void progressoDeUmAlunoNaoApareceParaOutro() throws Exception {
		var curso = criarCurso("PUBLICADO", 4);
		var primeiro = aluno("aluno-progresso-6");
		var segundo = aluno("aluno-progresso-7");
		assertEquals(200, matricular(curso, primeiro).status());
		assertEquals(200, matricular(curso, segundo).status());

		assertEquals(200, concluir(curso, 1, primeiro).status());

		assertTrue(meusCursos(curso, segundo).corpo().contains("\"percentualConclusao\":0"));
		assertFalse(aulasDoCurso(curso, segundo).contains("\"concluida\":true"));
		assertTrue(aulasDoCurso(curso, primeiro).contains("\"concluida\":true"));
	}

	@Test
	void pesquisaDeAulasExigeOCurso() throws Exception {
		var resposta = get("/backend/cesaredu/progresso-aula/pesquisa", aluno("aluno-progresso-8"));

		assertEquals(422, resposta.status(), resposta.corpo());
	}

	@Test
	void professorEAdministradorNaoConcluemAulas() throws Exception {
		var curso = criarCurso("PUBLICADO", 4);

		for (var usuario : new String[] { "professor", "a" }) {
			assertEquals(403, concluir(curso, 1, basico(usuario)).status(), usuario);
		}
	}

	@Test
	void alunoSemEstudoTemSequenciaZero() throws Exception {
		var resposta = get(SEQUENCIA, aluno("aluno-sem-estudo"));

		assertEquals(200, resposta.status(), resposta.corpo());
		assertTrue(resposta.corpo().contains("\"dias\":0"), resposta.corpo());
	}

	@Test
	void autenticacaoInformaAAutorizacaoDeConcluirAula() throws Exception {
		var servidor = get("/backend/autenticacao", basico("servidor")).corpo();
		var professor = get("/backend/autenticacao", basico("professor")).corpo();

		assertTrue(servidor.contains("\"progressoAula\":{"), servidor);
		assertTrue(java.util.regex.Pattern.compile("\"progressoAula\":\\{[^}]*\"concluirAula\":true").matcher(servidor).find(), servidor);
		assertTrue(java.util.regex.Pattern.compile("\"progressoAula\":\\{[^}]*\"concluirAula\":false").matcher(professor).find(), professor);
	}

	@Test
	void documentacaoOpenApiDescreveOsEndpointsDoProgresso() throws Exception {
		var documentacao = mvc.perform(MockMvcRequestBuilders.get("/v3/api-docs")).andReturn().getResponse();
		var json = documentacao.getContentAsString(StandardCharsets.UTF_8);

		assertEquals(200, documentacao.getStatus(), json);
		for (var caminho : new String[] { "/backend/cesaredu/progresso-aula/cursos/{curso}/aulas/{aula}/concluir",
				"/backend/cesaredu/progresso-aula/pesquisa", "/backend/cesaredu/progresso-aula/sequencia" }) {
			assertTrue(json.contains("\"" + caminho + "\""), "Faltou documentar " + caminho);
		}
		assertTrue(json.contains("Conclui uma aula do curso"), json);
		assertTrue(json.contains("\"tags\":[\"Progresso das aulas\"]"), json);
	}
}
