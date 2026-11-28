package cesar.edu.cesaredu.aplicacao.cesaredu.modulo;

import java.util.Objects;
import java.util.Optional;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

public final class ModuloConsulta extends Consulta<ModuloOrdenacao> {
	private final Optional<CursoIdentificador> curso;
	private final Optional<String> titulo;
	public ModuloConsulta(Optional<ModuloOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina,
			Optional<CursoIdentificador> curso, Optional<String> titulo) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
		this.curso = Objects.requireNonNull(curso); this.titulo = Objects.requireNonNull(titulo);
	}
	public Optional<CursoIdentificador> getCurso() { return curso; }
	public Optional<String> getTitulo() { return titulo; }
}
