package cesar.edu.cesaredu.aplicacao.cesaredu.curso;

import java.util.Objects;
import java.util.Optional;

import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.curso.SituacaoCurso;
import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

public final class CursoConsulta extends Consulta<CursoOrdenacao> {
	private final Optional<String> titulo;
	private final Optional<SituacaoCurso> situacao;
	private final Optional<String> professorResponsavel;
	private final Optional<CursoIdentificador> identificador;

	public CursoConsulta(Optional<CursoOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<String> titulo,
			Optional<SituacaoCurso> situacao, Optional<String> professorResponsavel,
			Optional<CursoIdentificador> identificador) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
		this.titulo = Objects.requireNonNull(titulo);
		this.situacao = Objects.requireNonNull(situacao);
		this.professorResponsavel = Objects.requireNonNull(professorResponsavel);
		this.identificador = Objects.requireNonNull(identificador);
	}

	public Optional<String> getTitulo() { return titulo; }
	public Optional<SituacaoCurso> getSituacao() { return situacao; }
	public Optional<String> getProfessorResponsavel() { return professorResponsavel; }
	public Optional<CursoIdentificador> getIdentificador() { return identificador; }
}
