package cesar.edu.cesaredu.aplicacao.cesaredu.comentario;

import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

/**
 * Pesquisa de mensagens. A aula é obrigatória. Sem o comentário pai, lista os comentários da aula; com ele, lista as
 * respostas desse comentário.
 */
public final class ComentarioConsulta extends Consulta<ComentarioOrdenacao> {
	private final Optional<String> aula;
	private final Optional<String> pai;

	public ComentarioConsulta(Optional<ComentarioOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<String> aula,
			Optional<String> pai) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);

		this.aula = Objects.requireNonNull(aula);
		this.pai = Objects.requireNonNull(pai);
	}

	public Optional<String> getAula() {
		return aula;
	}

	public Optional<String> getPai() {
		return pai;
	}
}
