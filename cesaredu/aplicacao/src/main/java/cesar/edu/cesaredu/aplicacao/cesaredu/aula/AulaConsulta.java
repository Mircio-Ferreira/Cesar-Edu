package cesar.edu.cesaredu.aplicacao.cesaredu.aula;

import java.util.Objects;
import java.util.Optional;
import cesar.edu.cesaredu.dominio.cesaredu.aula.SituacaoAula;
import cesar.edu.cesaredu.dominio.cesaredu.modulo.ModuloIdentificador;
import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

public final class AulaConsulta extends Consulta<AulaOrdenacao> {
	private final Optional<ModuloIdentificador> modulo;
	private final Optional<String> titulo;
	private final Optional<SituacaoAula> situacao;
	public AulaConsulta(Optional<AulaOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina,
			Optional<ModuloIdentificador> modulo, Optional<String> titulo, Optional<SituacaoAula> situacao) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
		this.modulo = Objects.requireNonNull(modulo); this.titulo = Objects.requireNonNull(titulo); this.situacao = Objects.requireNonNull(situacao);
	}
	public Optional<ModuloIdentificador> getModulo() { return modulo; }
	public Optional<String> getTitulo() { return titulo; }
	public Optional<SituacaoAula> getSituacao() { return situacao; }
}
