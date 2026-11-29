package cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso;

import java.util.Objects;

import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCurso;
import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

/** Curso publicado em que o aluno ainda não está matriculado, oferecido na tela "Meus cursos". */
public final class CursoDisponivelProjecao implements IProjecao<MatriculaCurso> {
	private final CursoIdentificador curso;
	private final String titulo;
	private final String descricao;
	private final String professor;
	private final int totalAulas;

	public CursoDisponivelProjecao(CursoIdentificador curso, String titulo, String descricao, String professor,
			int totalAulas) {
		this.curso = Objects.requireNonNull(curso);
		this.titulo = Objects.requireNonNull(titulo);
		this.descricao = Objects.requireNonNull(descricao);
		this.professor = Objects.requireNonNull(professor);
		this.totalAulas = totalAulas;
	}

	/** Construtor chamado pela consulta JPQL com select new. */
	public CursoDisponivelProjecao(Long curso, String titulo, String descricao, String professor, Long totalAulas) {
		this(new CursoIdentificador(curso.toString()), titulo, descricao, professor, totalAulas.intValue());
	}

	public CursoIdentificador getCurso() {
		return curso;
	}

	public String getTitulo() {
		return titulo;
	}

	public String getDescricao() {
		return descricao;
	}

	public String getProfessor() {
		return professor;
	}

	public int getTotalAulas() {
		return totalAulas;
	}
}
