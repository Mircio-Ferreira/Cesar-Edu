package cesar.edu.cesaredu.aplicacao.cesaredu.aviso;

import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

/** Pesquisa de avisos de uma trilha, que é obrigatória. Sem ordenação, lista do mais recente ao mais antigo. */
public final class AvisoConsulta extends Consulta<AvisoOrdenacao> {
	private final Optional<String> trilha;

	public AvisoConsulta(Optional<AvisoOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<String> trilha) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);

		this.trilha = Objects.requireNonNull(trilha);
	}

	public Optional<String> getTrilha() {
		return trilha;
	}
}
