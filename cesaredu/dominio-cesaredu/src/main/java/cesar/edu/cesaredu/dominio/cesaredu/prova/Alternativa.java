package cesar.edu.cesaredu.dominio.cesaredu.prova;

import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public final class Alternativa implements IObjetoValor {
	public static final int TAMANHO_TEXTO = 500;

	private final String texto;
	private final boolean correta;

	public Alternativa(String texto, boolean correta) {
		Validate.notBlank(texto, "Texto da alternativa em branco");
		Validate.isTrue(texto.length() <= TAMANHO_TEXTO, "Texto da alternativa deve possuir no máximo %d caracteres",
				TAMANHO_TEXTO);

		this.texto = texto.trim();
		this.correta = correta;
	}

	public String getTexto() {
		return texto;
	}

	public boolean isCorreta() {
		return correta;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outra = (Alternativa) objeto;
		return correta == outra.correta && texto.equals(outra.texto);
	}

	@Override
	public int hashCode() {
		return Objects.hash(texto, correta);
	}
}
