package cesar.edu.cesaredu.ui.backend.cesaredu.avaliacaocurso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import cesar.edu.cesaredu.ui.backend.AprendizagemControladorTesteBase;

/** Testa a API REST da avaliação do curso (AMANDA-F3 RN1, RN2 e RN3), de ponta a ponta. */
class AvaliacaoCursoControladorTest extends AprendizagemControladorTesteBase {
	private static final String BASE = "/backend/cesaredu/avaliacao-curso/cursos/";

	private Resposta avaliar(CursoDeTeste curso, String json, RequestPostProcessor autenticacao) throws Exception {
		return postJson(BASE + curso.identificador() + "/avaliar", json, autenticacao);
	}

	private Resposta avaliar(CursoDeTeste curso, int nota, String comentario, RequestPostProcessor autenticacao)
			throws Exception {
		return avaliar(curso, "{\"nota\":" + nota + ",\"comentario\":\"" + comentario + "\"}", autenticacao);
	}

	private Resposta resumo(CursoDeTeste curso) throws Exception {
		return get(BASE + curso.identificador() + "/resumo", basico("servidor"));
	}

	private Resposta minha(CursoDeTeste curso, RequestPostProcessor autenticacao) throws Exception {
		return get(BASE + curso.identificador() + "/minha", autenticacao);
	}

	@Test
	void alunoMatriculadoAvaliaOCursoSemTerloConcluido() throws Exception {
		var curso = criarCurso("PUBLICADO", 3);
		assertEquals(200, matricular(curso, basico("servidor")).status());

		var resposta = avaliar(curso, 4, "Conteúdo claro", basico("servidor"));

		assertEquals(200, resposta.status(), resposta.corpo());
		assertTrue(resposta.corpo().contains("\"nota\":4"), resposta.corpo());
		assertTrue(resposta.corpo().contains("Conteúdo claro"), resposta.corpo());
		var minha = minha(curso, basico("servidor"));
		assertTrue(minha.corpo().contains("\"avaliada\":true"), minha.corpo());
	}

	@Test
	void alunoSemMatriculaNaoAvalia() throws Exception {
		var curso = criarCurso("PUBLICADO", 3);

		var resposta = avaliar(curso, 4, "Bom", basico("servidor"));

		assertEquals(409, resposta.status(), resposta.corpo());
		assertTrue(resposta.corpo().contains("matrícula ativa"), resposta.corpo());
		assertTrue(resumo(curso).corpo().contains("\"total\":0"));
	}

	@Test
	void reavaliarAtualizaAAvaliacaoSemDuplicar() throws Exception {
		var curso = criarCurso("PUBLICADO", 3);
		matricular(curso, basico("servidor"));
		assertEquals(200, avaliar(curso, 3, "Regular", basico("servidor")).status());

		var segunda = avaliar(curso, 5, "Melhorou muito", basico("servidor"));

		assertEquals(200, segunda.status(), segunda.corpo());
		var minha = minha(curso, basico("servidor"));
		assertTrue(minha.corpo().contains("\"nota\":5"), minha.corpo());
		assertTrue(minha.corpo().contains("Melhorou muito"), minha.corpo());
		var resumo = resumo(curso);
		assertTrue(resumo.corpo().contains("\"total\":1"), resumo.corpo());
		assertTrue(resumo.corpo().contains("\"media\":5.0"), resumo.corpo());
	}

	@Test
	void mediaEOTotalSaoRecalculadosAoLongoDasAvaliacoes() throws Exception {
		var curso = criarCurso("PUBLICADO", 3);
		matricular(curso, basico("servidor"));
		matricular(curso, aluno("aluno2"));

		assertEquals(200, avaliar(curso, 5, "Ótimo", aluno("aluno2")).status());
		assertTrue(resumo(curso).corpo().contains("\"media\":5.0"));

		assertEquals(200, avaliar(curso, 2, "Fraco", basico("servidor")).status());
		var resumo = resumo(curso);
		assertTrue(resumo.corpo().contains("\"media\":3.5"), resumo.corpo());
		assertTrue(resumo.corpo().contains("\"total\":2"), resumo.corpo());

		assertEquals(200, avaliar(curso, 3, "Regular", basico("servidor")).status());
		var alterada = resumo(curso);
		assertTrue(alterada.corpo().contains("\"media\":4.0"), alterada.corpo());
		assertTrue(alterada.corpo().contains("\"total\":2"), alterada.corpo());
	}

	@Test
	void cadaAlunoVeSomenteAPropriaAvaliacao() throws Exception {
		var curso = criarCurso("PUBLICADO", 3);
		matricular(curso, basico("servidor"));
		matricular(curso, aluno("aluno2"));
		avaliar(curso, 5, "Ótimo", aluno("aluno2"));

		var doServidor = minha(curso, basico("servidor"));

		assertTrue(doServidor.corpo().contains("\"avaliada\":false"), doServidor.corpo());
		assertTrue(!doServidor.corpo().contains("Ótimo"), doServidor.corpo());
	}

	@Test
	void notaForaDoIntervaloEComentarioLongoSaoRecusados() throws Exception {
		var curso = criarCurso("PUBLICADO", 3);
		matricular(curso, basico("servidor"));

		var zero = avaliar(curso, 0, "Ruim", basico("servidor"));
		var seis = avaliar(curso, 6, "Ótimo", basico("servidor"));
		var longo = avaliar(curso, 3, "a".repeat(1001), basico("servidor"));

		assertEquals(422, zero.status(), zero.corpo());
		assertEquals(422, seis.status(), seis.corpo());
		assertTrue(zero.corpo().contains("entre 1 e 5"), zero.corpo());
		assertEquals(422, longo.status(), longo.corpo());
		assertTrue(longo.corpo().contains("1000 caracteres"), longo.corpo());
		assertTrue(resumo(curso).corpo().contains("\"total\":0"));
	}

	@Test
	void comentarioEOpcional() throws Exception {
		var curso = criarCurso("PUBLICADO", 3);
		matricular(curso, basico("servidor"));

		var semComentario = avaliar(curso, "{\"nota\":3}", basico("servidor"));

		assertEquals(200, semComentario.status(), semComentario.corpo());
		assertTrue(semComentario.corpo().contains("\"nota\":3"), semComentario.corpo());
	}

	@Test
	void semAutenticacaoERecusado() throws Exception {
		var curso = criarCurso("PUBLICADO", 3);

		var resposta = mvc.perform(MockMvcRequestBuilders.post(BASE + curso.identificador() + "/avaliar")
				.contentType(MediaType.APPLICATION_JSON).content("{\"nota\":4}").with(csrf())).andReturn().getResponse();

		assertEquals(401, resposta.getStatus());
	}
}
