package cesar.edu.cesaredu.ui.backend.cesaredu.matriculacurso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import cesar.edu.cesaredu.ui.backend.AprendizagemControladorTesteBase;

/** Testa a API REST da matrícula no curso e da lista "Meus cursos" (AMANDA-F2 RN4 e RN1). */
class MatriculaCursoControladorTest extends AprendizagemControladorTesteBase {
	@Test
	void alunoSeMatriculaEVeOCursoEmMeusCursos() throws Exception {
		var curso = criarCurso("PUBLICADO", 4);

		var matricula = matricular(curso, basico("servidor"));
		assertEquals(200, matricula.status(), matricula.corpo());

		var pesquisa = meusCursos(curso, basico("servidor"));
		assertEquals(200, pesquisa.status(), pesquisa.corpo());
		assertTrue(pesquisa.corpo().contains(curso.titulo()), pesquisa.corpo());
		assertTrue(pesquisa.corpo().contains("\"percentualConclusao\":0"), pesquisa.corpo());
		assertTrue(pesquisa.corpo().contains("\"situacao\":\"ATIVA\""), pesquisa.corpo());
		assertTrue(pesquisa.corpo().contains("\"professor\":\"" + professorDeTeste() + "\""), pesquisa.corpo());
		assertTrue(pesquisa.corpo().contains("\"totalAulas\":4"), pesquisa.corpo());
	}

	@Test
	void alunoDeOutraTrilhaNaoVeNemSeMatriculaNoCurso() throws Exception {
		var curso = criarCurso("PUBLICADO", 2);
		var outroAluno = alunoDeOutraTrilha();

		var disponiveis = get("/backend/cesaredu/matricula-curso/disponiveis?titulo=" + curso.titulo(), outroAluno);
		assertEquals(200, disponiveis.status(), disponiveis.corpo());
		assertTrue(disponiveis.corpo().contains("\"projecoes\":[]"), disponiveis.corpo());

		var matricula = matricular(curso, outroAluno);
		assertEquals(409, matricula.status(), matricula.corpo());
		assertTrue(matricula.corpo().contains("não pertence a uma das trilhas do servidor"), matricula.corpo());
	}

	@Test
	void cursosDisponiveisTrazOsPublicadosEOCursoSaiDaListaAoMatricular() throws Exception {
		var curso = criarCurso("PUBLICADO", 2);
		var rascunho = criarCurso("RASCUNHO", 2);
		var aluno = aluno("aluno-disponiveis-1");

		var antes = get("/backend/cesaredu/matricula-curso/disponiveis?titulo=" + curso.titulo(), aluno);
		assertEquals(200, antes.status(), antes.corpo());
		assertTrue(antes.corpo().contains("\"titulo\":\"" + curso.titulo() + "\""), antes.corpo());
		assertTrue(antes.corpo().contains("\"totalAulas\":2"), antes.corpo());
		assertTrue(get("/backend/cesaredu/matricula-curso/disponiveis?titulo=" + rascunho.titulo(), aluno).corpo()
				.contains("\"projecoes\":[]"));

		assertEquals(200, matricular(curso, aluno).status());

		var depois = get("/backend/cesaredu/matricula-curso/disponiveis?titulo=" + curso.titulo(), aluno);
		assertTrue(depois.corpo().contains("\"projecoes\":[]"), depois.corpo());
	}

	@Test
	void cursosDisponiveisSaoNegadosAProfessorEAdministrador() throws Exception {
		for (var usuario : new String[] { "professor", "a" }) {
			assertEquals(403, get("/backend/cesaredu/matricula-curso/disponiveis", basico(usuario)).status(), usuario);
		}
	}

	@Test
	void outroAlunoNaoVeAsMatriculasAlheias() throws Exception {
		var curso = criarCurso("PUBLICADO", 4);
		assertEquals(200, matricular(curso, basico("servidor")).status());

		var doOutro = meusCursos(curso, aluno("aluno2"));

		assertEquals(200, doOutro.status(), doOutro.corpo());
		// A resposta repete o filtro enviado, então a conferência é pela lista vazia, e não pelo título.
		assertTrue(doOutro.corpo().contains("\"projecoes\":[]"), doOutro.corpo());
		assertTrue(doOutro.corpo().contains("\"total\":0"), doOutro.corpo());
	}

	@Test
	void doisAlunosPodemSeMatricularNoMesmoCurso() throws Exception {
		var curso = criarCurso("PUBLICADO", 4);

		assertEquals(200, matricular(curso, basico("servidor")).status());
		assertEquals(200, matricular(curso, aluno("aluno2")).status());
		assertTrue(meusCursos(curso, aluno("aluno2")).corpo().contains(curso.titulo()));
	}

	@Test
	void naoSeMatriculaDuasVezesNoMesmoCurso() throws Exception {
		var curso = criarCurso("PUBLICADO", 4);
		assertEquals(200, matricular(curso, basico("servidor")).status());

		var segunda = matricular(curso, basico("servidor"));

		assertEquals(409, segunda.status(), segunda.corpo());
		assertTrue(segunda.corpo().contains("Já existe matrícula no curso"), segunda.corpo());
	}

	@Test
	void naoSeMatriculaEmCursoNaoPublicado() throws Exception {
		var curso = criarCurso("RASCUNHO", 2);

		var resposta = matricular(curso, basico("servidor"));

		assertEquals(409, resposta.status(), resposta.corpo());
		assertTrue(resposta.corpo().contains("não está publicado"), resposta.corpo());
		assertTrue(meusCursos(curso, basico("servidor")).corpo().contains("\"total\":0"));
	}

	@Test
	void cursoInexistenteERecusado() throws Exception {
		var resposta = post("/backend/cesaredu/matricula-curso/cursos/999999/matricular", basico("servidor"));

		assertTrue(resposta.status() >= 400 && resposta.status() < 500, resposta.status() + " " + resposta.corpo());
	}

	@Test
	void professorEAdministradorNaoSeMatriculam() throws Exception {
		var curso = criarCurso("PUBLICADO", 4);

		for (var usuario : new String[] { "professor", "a" }) {
			assertEquals(403, matricular(curso, basico(usuario)).status(), usuario);
			assertEquals(403, get("/backend/cesaredu/matricula-curso/pesquisa", basico(usuario)).status(), usuario);
		}
	}

	@Test
	void autenticacaoInformaAsAutorizacoesDaMatricula() throws Exception {
		var servidor = get("/backend/autenticacao", basico("servidor")).corpo();
		var professor = get("/backend/autenticacao", basico("professor")).corpo();

		assertTrue(Pattern.compile("\"matriculaCurso\":\\{[^}]*\"incluir\":true").matcher(servidor).find(), servidor);
		assertTrue(Pattern.compile("\"matriculaCurso\":\\{[^}]*\"alterar\":false").matcher(servidor).find(), servidor);
		assertTrue(Pattern.compile("\"matriculaCurso\":\\{[^}]*\"incluir\":false").matcher(professor).find(), professor);
	}

	@Test
	void documentacaoOpenApiDescreveOsEndpointsDaMatricula() throws Exception {
		var documentacao = mvc.perform(MockMvcRequestBuilders.get("/v3/api-docs")).andReturn().getResponse();
		var json = documentacao.getContentAsString(StandardCharsets.UTF_8);

		assertEquals(200, documentacao.getStatus(), json);
		assertTrue(json.contains("\"/backend/cesaredu/matricula-curso/cursos/{curso}/matricular\""), json);
		assertTrue(json.contains("\"/backend/cesaredu/matricula-curso/pesquisa\""), json);
		assertTrue(json.contains("\"/backend/cesaredu/matricula-curso/disponiveis\""), json);
		assertTrue(json.contains("Matricula o aluno autenticado em um curso"), json);
		assertTrue(json.contains("\"tags\":[\"Matrícula no curso\"]"), json);
	}
}
