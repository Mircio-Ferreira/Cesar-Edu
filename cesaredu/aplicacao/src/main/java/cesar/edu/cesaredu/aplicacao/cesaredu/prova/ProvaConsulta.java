package cesar.edu.cesaredu.aplicacao.cesaredu.prova;

import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

public final class ProvaConsulta extends Consulta<ProvaOrdenacao> {
	private final Optional<String> cursoTitulo;

	public ProvaConsulta(Optional<ProvaOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<String> cursoTitulo) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);

		this.cursoTitulo = Objects.requireNonNull(cursoTitulo);
	}

	public Optional<String> getCursoTitulo() {
		return cursoTitulo;
	}
}
