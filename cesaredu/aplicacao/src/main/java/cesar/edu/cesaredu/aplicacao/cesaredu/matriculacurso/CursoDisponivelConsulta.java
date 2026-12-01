package cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso;

import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

public final class CursoDisponivelConsulta extends Consulta<CursoDisponivelOrdenacao> {
	private final Optional<String> titulo;

	public CursoDisponivelConsulta(Optional<CursoDisponivelOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<String> titulo) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
		this.titulo = Objects.requireNonNull(titulo);
	}

	public Optional<String> getTitulo() {
		return titulo;
	}
}
