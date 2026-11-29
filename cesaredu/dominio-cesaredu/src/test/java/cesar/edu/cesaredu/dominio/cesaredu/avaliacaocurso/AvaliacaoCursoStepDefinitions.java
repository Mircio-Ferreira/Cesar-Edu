package cesar.edu.cesaredu.dominio.cesaredu.avaliacaocurso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cesar.edu.cesaredu.dominio.cesaredu.curso.SituacaoCurso;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.ContextoAluno;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.SituacaoMatricula;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

/** Passos da avaliação do curso (AMANDA-F3 RN1, RN2 e RN3). O estado vem do ContextoAluno, compartilhado com a F2. */
public class AvaliacaoCursoStepDefinitions {
	private static final double TOLERANCIA = 1e-9;

	private final ContextoAluno contexto;
	private AvaliacaoCurso avaliacaoRegistrada;

	public AvaliacaoCursoStepDefinitions(ContextoAluno contexto) {
		this.contexto = contexto;
	}

	private void avaliar(String titulo, int nota, String comentario) {
		avaliacaoRegistrada = contexto.avaliacaoServico.avaliar(contexto.curso(titulo), nota, comentario);
	}

	// ----- Dado -----

	@Dado("que existe o curso {string} sem avaliações")
	public void existeCursoSemAvaliacoes(String titulo) {
		contexto.cadastrarCurso(titulo, SituacaoCurso.PUBLICADO, 1);
	}

	@Dado("que possuo matrícula ativa no curso {string} sem tê-lo concluído")
	public void possuoMatriculaAtivaSemConcluir(String titulo) {
		contexto.criarMatricula(contexto.usuario, contexto.curso(titulo), SituacaoMatricula.ATIVA, 0);
	}

	@Dado("que concluí o curso {string}")
	public void concluiOCurso(String titulo) {
		contexto.criarMatricula(contexto.usuario, contexto.curso(titulo), SituacaoMatricula.CONCLUIDA, 100);
	}

	@Dado("que possuo matrícula ativa nos cursos {string} e {string}")
	public void possuoMatriculaAtivaEmDoisCursos(String primeiro, String segundo) {
		contexto.criarMatricula(contexto.usuario, contexto.curso(primeiro), SituacaoMatricula.ATIVA, 0);
		contexto.criarMatricula(contexto.usuario, contexto.curso(segundo), SituacaoMatricula.ATIVA, 0);
	}

	@Dado("que avaliei o curso {string} com nota {int} e o comentário {string}")
	public void jaAvaliei(String titulo, int nota, String comentario) {
		avaliar(titulo, nota, comentario);
	}

	/** Outro aluno avalia pelo serviço de verdade: o contexto troca o usuário autenticado só durante a chamada. */
	@Dado("que o aluno {string} avaliou o curso {string} com nota {int} e o comentário {string}")
	public void outroAlunoAvaliou(String aluno, String titulo, int nota, String comentario) {
		var meuLogin = contexto.usuario;
		var curso = contexto.curso(titulo);
		if (contexto.matriculaDe(aluno, curso) == null) {
			contexto.criarMatricula(aluno, curso, SituacaoMatricula.ATIVA, 0);
		}
		contexto.usuario = aluno;
		try {
			contexto.avaliacaoServico.avaliar(curso, nota, comentario);
		} finally {
			contexto.usuario = meuLogin;
		}
	}

	// ----- Quando -----

	@Quando("eu avalio o curso {string} com nota {int} e o comentário {string}")
	public void euAvalio(String titulo, int nota, String comentario) {
		avaliar(titulo, nota, comentario);
	}

	@Quando("eu tento avaliar o curso {string} com nota {int} e o comentário {string}")
	public void euTentoAvaliar(String titulo, int nota, String comentario) {
		contexto.tentar(() -> avaliar(titulo, nota, comentario));
	}

	@Quando("eu tento avaliar o curso {string} com nota {int} e um comentário de {int} caracteres")
	public void euTentoAvaliarComComentarioLongo(String titulo, int nota, int tamanho) {
		contexto.tentar(() -> avaliar(titulo, nota, "c".repeat(tamanho)));
	}

	// ----- Então -----

	@Entao("a avaliação é registrada com sucesso")
	public void avaliacaoRegistrada() {
		assertNotNull(avaliacaoRegistrada);
		assertNotNull(contexto.avaliacaoDe(contexto.usuario, contexto.cursoAtual));
	}

	@Entao("o curso {string} continua sem avaliações")
	public void continuaSemAvaliacoes(String titulo) {
		var curso = contexto.curso(titulo);
		assertEquals(0, contexto.avaliacaoRepositorio.contarDoCurso(curso));
		assertTrue(!contexto.resumoRepositorio.existePorCurso(curso)
				|| contexto.resumoRepositorio.buscarPorCurso(curso).getTotal() == 0);
	}

	@Entao("a minha avaliação do curso {string} tem nota {int} e o comentário {string}")
	public void minhaAvaliacaoTem(String titulo, int nota, String comentario) {
		var avaliacao = contexto.avaliacaoDe(contexto.usuario, contexto.curso(titulo));
		assertNotNull(avaliacao);
		assertEquals(nota, avaliacao.getNota());
		assertEquals(comentario, avaliacao.getComentario().orElse(""));
	}

	@Entao("o curso {string} possui {int} avaliação")
	public void possuiUmaAvaliacao(String titulo, int quantidade) {
		possuiAvaliacoes(titulo, quantidade);
	}

	@Entao("o curso {string} possui {int} avaliações")
	public void possuiAvaliacoes(String titulo, int quantidade) {
		var curso = contexto.curso(titulo);
		assertEquals(quantidade, contexto.resumoRepositorio.buscarPorCurso(curso).getTotal());
		assertEquals(quantidade, contexto.avaliacaoRepositorio.contarDoCurso(curso));
	}

	@Entao("a nota média do curso {string} é {double}")
	public void notaMedia(String titulo, double media) {
		assertEquals(media, contexto.resumoRepositorio.buscarPorCurso(contexto.curso(titulo)).getMedia(), TOLERANCIA);
	}

	@Entao("a operação é rejeitada porque a nota deve estar entre {int} e {int}")
	public void rejeitadaPorNota(int minima, int maxima) {
		assertEquals(AvaliacaoCurso.NOTA_MINIMA, minima);
		assertEquals(AvaliacaoCurso.NOTA_MAXIMA, maxima);
		assertInstanceOf(IllegalArgumentException.class, contexto.excecao);
		assertEquals(AvaliacaoCurso.NOTA_INVALIDA, contexto.excecao.getMessage());
	}

	@Entao("a operação é rejeitada porque o comentário deve ter no máximo {int} caracteres")
	public void rejeitadaPorComentario(int maximo) {
		assertEquals(AvaliacaoCurso.TAMANHO_COMENTARIO, maximo);
		assertInstanceOf(IllegalArgumentException.class, contexto.excecao);
		assertEquals(AvaliacaoCurso.COMENTARIO_LONGO, contexto.excecao.getMessage());
	}
}
