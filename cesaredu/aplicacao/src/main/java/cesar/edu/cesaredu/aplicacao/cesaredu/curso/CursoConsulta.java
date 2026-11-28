package cesar.edu.cesaredu.aplicacao.cesaredu.curso;

import java.util.Objects;
import java.util.Optional;

import cesar.edu.cesaredu.dominio.cesaredu.curso.SituacaoCurso;
import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

public final class CursoConsulta extends Consulta<CursoOrdenacao> {
	private final Optional<String> titulo;
	private final Optional<SituacaoCurso> situacao;
	private final Optional<String> professorResponsavel;

	public CursoConsulta(Optional<CursoOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<String> titulo,
			Optional<SituacaoCurso> situacao, Optional<String> professorResponsavel) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
		this.titulo = Objects.requireNonNull(titulo);
		this.situacao = Objects.requireNonNull(situacao);
		this.professorResponsavel = Objects.requireNonNull(professorResponsavel);
	}

	public Optional<String> getTitulo() { return titulo; }
	public Optional<SituacaoCurso> getSituacao() { return situacao; }
	public Optional<String> getProfessorResponsavel() { return professorResponsavel; }
}
