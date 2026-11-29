package cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso;

import java.util.Objects;

import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCurso;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.SituacaoMatricula;
import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

/**
 * Linha da tela "Meus cursos": a matrícula do aluno com o título do curso, o professor, o total de aulas ativas e
 * o percentual de conclusão.
 */
public final class MatriculaCursoProjecao implements IProjecao<MatriculaCurso> {
	private final MatriculaCursoIdentificador identificador;
	private final CursoIdentificador curso;
	private final String cursoTitulo;
	private final String professor;
	private final SituacaoMatricula situacao;
	private final int percentualConclusao;
	private final int totalAulas;

	public MatriculaCursoProjecao(MatriculaCursoIdentificador identificador, CursoIdentificador curso,
			String cursoTitulo, String professor, SituacaoMatricula situacao, int percentualConclusao,
			int totalAulas) {
		this.identificador = Objects.requireNonNull(identificador);
		this.curso = Objects.requireNonNull(curso);
		this.cursoTitulo = Objects.requireNonNull(cursoTitulo);
		this.professor = Objects.requireNonNull(professor);
		this.situacao = Objects.requireNonNull(situacao);
		this.percentualConclusao = percentualConclusao;
		this.totalAulas = totalAulas;
	}

	/** Construtor chamado pela consulta JPQL com select new. */
	public MatriculaCursoProjecao(Long identificador, Long curso, String cursoTitulo, String professor,
			String situacao, int percentualConclusao, Long totalAulas) {
		this(new MatriculaCursoIdentificador(identificador.toString()), new CursoIdentificador(curso.toString()),
				cursoTitulo, professor, SituacaoMatricula.valueOf(situacao), percentualConclusao,
				totalAulas.intValue());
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

	public String getProfessor() {
		return professor;
	}

	public SituacaoMatricula getSituacao() {
		return situacao;
	}

	public int getPercentualConclusao() {
		return percentualConclusao;
	}

	public int getTotalAulas() {
		return totalAulas;
	}
}
