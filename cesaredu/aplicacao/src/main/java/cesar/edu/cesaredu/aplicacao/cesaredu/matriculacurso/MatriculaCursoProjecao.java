package cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso;

import java.util.Objects;

import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCurso;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.SituacaoMatricula;
import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

/** Linha da tela "Meus cursos": a matrícula do aluno com o título do curso e o percentual de conclusão. */
public final class MatriculaCursoProjecao implements IProjecao<MatriculaCurso> {
	private final MatriculaCursoIdentificador identificador;
	private final CursoIdentificador curso;
	private final String cursoTitulo;
	private final SituacaoMatricula situacao;
	private final int percentualConclusao;

	public MatriculaCursoProjecao(MatriculaCursoIdentificador identificador, CursoIdentificador curso,
			String cursoTitulo, SituacaoMatricula situacao, int percentualConclusao) {
		this.identificador = Objects.requireNonNull(identificador);
		this.curso = Objects.requireNonNull(curso);
		this.cursoTitulo = Objects.requireNonNull(cursoTitulo);
		this.situacao = Objects.requireNonNull(situacao);
		this.percentualConclusao = percentualConclusao;
	}

	/** Construtor chamado pela consulta JPQL com select new. */
	public MatriculaCursoProjecao(Long identificador, Long curso, String cursoTitulo, String situacao,
			int percentualConclusao) {
		this(new MatriculaCursoIdentificador(identificador.toString()), new CursoIdentificador(curso.toString()),
				cursoTitulo, SituacaoMatricula.valueOf(situacao), percentualConclusao);
	}

	public MatriculaCursoIdentificador getIdentificador() {
		return identificador;
	}

	public CursoIdentificador getCurso() {
		return curso;
	}

	public String getCursoTitulo() {
		return cursoTitulo;
	}

	public SituacaoMatricula getSituacao() {
		return situacao;
	}

	public int getPercentualConclusao() {
		return percentualConclusao;
	}
}
