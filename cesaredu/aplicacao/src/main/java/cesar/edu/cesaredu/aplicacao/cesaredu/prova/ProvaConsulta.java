package cesar.edu.cesaredu.aplicacao.cesaredu.prova;

import java.util.Objects;
import java.util.Optional;

import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;

import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

public final class ProvaConsulta extends Consulta<ProvaOrdenacao> {
	private final Optional<String> cursoTitulo;
	private final Optional<CursoIdentificador> curso;

	public ProvaConsulta(Optional<ProvaOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<String> cursoTitulo, Optional<CursoIdentificador> curso) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);

		this.cursoTitulo = Objects.requireNonNull(cursoTitulo);
		this.curso = Objects.requireNonNull(curso);
	}

	public Optional<String> getCursoTitulo() {
		return cursoTitulo;
	}

	/** Filtro pelo curso da prova; como cada curso tem no máximo uma prova, o resultado tem no máximo uma. */
	public Optional<CursoIdentificador> getCurso() {
		return curso;
	}
}
