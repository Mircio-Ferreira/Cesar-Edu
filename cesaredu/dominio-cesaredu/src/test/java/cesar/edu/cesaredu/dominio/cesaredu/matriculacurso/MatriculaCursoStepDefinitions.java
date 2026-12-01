package cesar.edu.cesaredu.dominio.cesaredu.matriculacurso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.text.Normalizer;
import java.util.Locale;

import cesar.edu.cesaredu.dominio.cesaredu.curso.SituacaoCurso;
import dev.sauloaraujo.d5.framework.dominio.AgregadoExistenteExcecao;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

/** Steps da matrícula no curso (AMANDA-F2 RN4 e RN1) e frases comuns aos cenários do aluno. */
public class MatriculaCursoStepDefinitions {
	private final ContextoAluno contexto;
	private MatriculaCurso matriculaIncluida;
	private MatriculaCurso matriculaConsultada;

	public MatriculaCursoStepDefinitions(ContextoAluno contexto) {
		this.contexto = contexto;
	}

	private static SituacaoMatricula situacao(String texto) {
		var semAcento = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
		return SituacaoMatricula.valueOf(semAcento.toUpperCase(Locale.ROOT));
	}

	// ----- contexto -----

	@Dado("que existe o curso publicado {string} com {int} aulas")
	public void existeCursoPublicado(String titulo, int totalAulas) {
		contexto.cadastrarCurso(titulo, SituacaoCurso.PUBLICADO, totalAulas);
	}

	@Dado("que existe o curso em rascunho {string} com {int} aulas")
	public void existeCursoEmRascunho(String titulo, int totalAulas) {
		contexto.cadastrarCurso(titulo, SituacaoCurso.RASCUNHO, totalAulas);
	}

	@Dado("que o curso {string} é publicado e seu professor pertence à trilha {string}")
	public void cursoPublicadoDeProfessorDaTrilha(String titulo, String trilha) {
		var professor = "professor-" + trilha;
		contexto.trilhaDoProfessor.put(professor, trilha);
		contexto.cadastrarCurso(titulo, SituacaoCurso.PUBLICADO, 2, professor);
	}

	@Dado("que o curso {string} é publicado e seu professor não pertence a nenhuma trilha")
	public void cursoPublicadoDeProfessorSemTrilha(String titulo) {
		contexto.cadastrarCurso(titulo, SituacaoCurso.PUBLICADO, 2, "professor-sem-trilha");
	}

	@Dado("que tenho matrícula ativa na trilha {string}")
	public void tenhoMatriculaNaTrilha(String trilha) {
		contexto.trilhasAtivas.add(contexto.usuario + "|" + trilha);
	}

	@Dado("que tenho matrícula ativa na trilha {string} além da trilha do curso {string}")
	public void tenhoMatriculaNaTrilhaAlemDaDoCurso(String trilha, String titulo) {
		contexto.trilhasAtivas.add(contexto.usuario + "|" + trilha);
	}

	@Dado("que minha matrícula na trilha {string} está desativada")
	public void minhaMatriculaNaTrilhaDesativada(String trilha) {
		contexto.trilhasAtivas.remove(contexto.usuario + "|" + trilha);
	}

	@Dado("que sou o aluno {string}")
	public void souOAluno(String login) {
		contexto.usuario = login;
	}

	// ----- situação da matrícula -----

	@Dado("que possuo matrícula {word} no curso {string}")
	public void possuoMatricula(String situacao, String titulo) {
		var curso = contexto.curso(titulo);
		var situacaoMatricula = situacao(situacao);
		contexto.criarMatricula(contexto.usuario, curso, situacaoMatricula,
				situacaoMatricula == SituacaoMatricula.CONCLUIDA ? 100 : 0);
	}

	@Dado("que não possuo matrícula no curso {string}")
	public void naoPossuoMatricula(String titulo) {
		var curso = contexto.curso(titulo);
		assertNull(contexto.matriculaDe(contexto.usuario, curso));
	}

	@Dado("que o aluno {string} possui matrícula ativa no curso {string}")
	public void outroAlunoPossuiMatricula(String login, String titulo) {
		contexto.criarMatricula(login, contexto.curso(titulo), SituacaoMatricula.ATIVA, 0);
	}

	// ----- RN4: matricular -----

	@Quando("eu me matriculo no curso {string}")
	public void euMeMatriculo(String titulo) {
		matriculaIncluida = contexto.matriculaServico
				.incluir(MatriculaCurso.nova(contexto.usuarioAtual(), contexto.curso(titulo)));
	}

	@Quando("eu tento me matricular no curso {string}")
	public void euTentoMeMatricular(String titulo) {
		contexto.tentar(() -> euMeMatriculo(titulo));
	}

	@Entao("a matrícula é registrada com sucesso")
	public void matriculaRegistrada() {
		assertNotNull(matriculaIncluida);
		assertNotNull(contexto.matriculaDe(contexto.usuario, contexto.cursoAtual));
	}

	@Entao("a matrícula fica com a situação {string}")
	public void matriculaFicaComSituacao(String situacao) {
		assertEquals(situacao(situacao), contexto.matriculaDe(contexto.usuario, contexto.cursoAtual).getSituacao());
	}

	@Entao("a matrícula continua ativa")
	public void matriculaContinuaAtiva() {
		matriculaFicaComSituacao("ativa");
	}

	@Entao("a matrícula passa a {string}")
	public void matriculaPassaA(String situacao) {
		matriculaFicaComSituacao(situacao);
	}

	@Entao("o percentual de conclusão do curso é {int}")
	public void percentualDeConclusao(int percentual) {
		assertEquals(percentual, contexto.matriculaDe(contexto.usuario, contexto.cursoAtual).getPercentualConclusao());
	}

	@Entao("a operação é rejeitada porque o curso não pertence a uma das minhas trilhas")
	public void rejeitadaCursoForaDasTrilhas() {
		assertInstanceOf(IllegalStateException.class, contexto.excecao);
		assertEquals(String.format(MatriculaCursoServico.CURSO_FORA_DAS_TRILHAS_MODELO, contexto.cursoAtual),
				contexto.excecao.getMessage());
	}

	@Entao("a operação é rejeitada porque o curso não está publicado")
	public void rejeitadaCursoNaoPublicado() {
		assertInstanceOf(IllegalStateException.class, contexto.excecao);
		assertEquals(String.format(MatriculaCursoServico.CURSO_NAO_PUBLICADO_MODELO, contexto.cursoAtual),
				contexto.excecao.getMessage());
	}

	@Entao("a operação é rejeitada porque já existe matrícula no curso")
	public void rejeitadaMatriculaExistente() {
		assertInstanceOf(AgregadoExistenteExcecao.class, contexto.excecao);
		assertEquals(String.format(MatriculaCursoServico.MATRICULA_EXISTENTE_MODELO, contexto.cursoAtual),
				contexto.excecao.getMessage());
	}

	// ----- RN1: consultar o progresso do curso -----

	@Quando("eu consulto o progresso do curso {string}")
	public void euConsultoOProgresso(String titulo) {
		matriculaConsultada = contexto.matriculaServico.buscarPorCurso(contexto.curso(titulo));
	}

	@Quando("eu tento consultar o progresso do curso {string}")
	public void euTentoConsultarOProgresso(String titulo) {
		contexto.tentar(() -> euConsultoOProgresso(titulo));
	}

	@Entao("o progresso do curso é exibido")
	public void progressoExibido() {
		assertNotNull(matriculaConsultada);
	}

	@Entao("a operação é rejeitada porque é necessária matrícula ativa no curso")
	public void rejeitadaSemMatriculaAtiva() {
		assertInstanceOf(IllegalStateException.class, contexto.excecao);
		assertEquals(MatriculaCurso.ACESSO_NEGADO, contexto.excecao.getMessage());
	}
}
