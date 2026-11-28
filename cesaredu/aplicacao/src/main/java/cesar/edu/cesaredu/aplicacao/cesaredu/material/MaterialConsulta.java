package cesar.edu.cesaredu.aplicacao.cesaredu.material;

import java.util.Objects;
import java.util.Optional;
import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.material.TipoMaterial;
import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

public final class MaterialConsulta extends Consulta<MaterialOrdenacao> {
	private final Optional<AulaIdentificador> aula;
	private final Optional<String> titulo;
	private final Optional<TipoMaterial> tipo;
	public MaterialConsulta(Optional<MaterialOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina,
			Optional<AulaIdentificador> aula, Optional<String> titulo, Optional<TipoMaterial> tipo) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
		this.aula = Objects.requireNonNull(aula); this.titulo = Objects.requireNonNull(titulo); this.tipo = Objects.requireNonNull(tipo);
	}
	public Optional<AulaIdentificador> getAula() { return aula; }
	public Optional<String> getTitulo() { return titulo; }
	public Optional<TipoMaterial> getTipo() { return tipo; }
}
