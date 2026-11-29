package cesar.edu.cesaredu.aplicacao.cesaredu.progressoaula;

import java.util.Objects;
import java.util.Optional;

import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

/** Consulta das aulas de um curso. O curso é obrigatório, o que o repositório confere. */
public final class ProgressoAulaConsulta extends Consulta<ProgressoAulaOrdenacao> {
	private final Optional<CursoIdentificador> curso;

	public ProgressoAulaConsulta(Optional<ProgressoAulaOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<CursoIdentificador> curso) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
		this.curso = Objects.requireNonNull(curso);
	}

	public Optional<CursoIdentificador> getCurso() {
		return curso;
	}
}
