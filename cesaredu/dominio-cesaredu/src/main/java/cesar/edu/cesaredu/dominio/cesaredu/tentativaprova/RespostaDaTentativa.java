package cesar.edu.cesaredu.dominio.cesaredu.tentativaprova;

import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * Resposta de uma questão numa tentativa. Copia o enunciado, a alternativa marcada e a correta no momento do envio,
 * de modo que a revisão não muda se o professor editar a prova depois (MIRCIO-F1 RN9).
 */
public final class RespostaDaTentativa implements IObjetoValor {
	private final String enunciado;
	private final String textoMarcada;
	private final String textoCorreta;
	private final boolean acertou;

	public RespostaDaTentativa(String enunciado, String textoMarcada, String textoCorreta, boolean acertou) {
		Validate.notBlank(enunciado, "Enunciado da resposta em branco");
		Validate.notBlank(textoMarcada, "Alternativa marcada em branco");
		Validate.notBlank(textoCorreta, "Alternativa correta em branco");
		this.enunciado = enunciado;
		this.textoMarcada = textoMarcada;
		this.textoCorreta = textoCorreta;
		this.acertou = acertou;
	}

	public String getEnunciado() {
		return enunciado;
	}

	public String getTextoMarcada() {
		return textoMarcada;
	}

	public String getTextoCorreta() {
		return textoCorreta;
	}

	public boolean isAcertou() {
		return acertou;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outra = (RespostaDaTentativa) objeto;
		return acertou == outra.acertou && enunciado.equals(outra.enunciado)
				&& textoMarcada.equals(outra.textoMarcada) && textoCorreta.equals(outra.textoCorreta);
	}

	@Override
	public int hashCode() {
		return Objects.hash(enunciado, textoMarcada, textoCorreta, acertou);
	}
}
