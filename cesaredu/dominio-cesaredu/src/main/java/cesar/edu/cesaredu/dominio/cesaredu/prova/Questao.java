package cesar.edu.cesaredu.dominio.cesaredu.prova;

import java.util.Iterator;
import java.util.List;
import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public final class Questao implements IObjetoValor, Iterable<Alternativa> {
	public static final int TAMANHO_ENUNCIADO = 1000;
	public static final int MINIMO_ALTERNATIVAS = 2;
	public static final String MINIMO_ALTERNATIVAS_MENSAGEM = "Cada questão deve possuir ao menos 2 alternativas";
	public static final String UMA_CORRETA_MENSAGEM = "Cada questão deve possuir exatamente uma alternativa correta";

	private final String enunciado;
	private final List<Alternativa> alternativas;

	public Questao(String enunciado, List<Alternativa> alternativas) {
		Validate.notBlank(enunciado, "Enunciado da questão em branco");
		Validate.isTrue(enunciado.length() <= TAMANHO_ENUNCIADO,
				"Enunciado da questão deve possuir no máximo %d caracteres", TAMANHO_ENUNCIADO);
		Objects.requireNonNull(alternativas);
		Validate.isTrue(alternativas.size() >= MINIMO_ALTERNATIVAS, MINIMO_ALTERNATIVAS_MENSAGEM);
		Validate.isTrue(alternativas.stream().filter(Alternativa::isCorreta).count() == 1, UMA_CORRETA_MENSAGEM);

		this.enunciado = enunciado.trim();
		this.alternativas = List.copyOf(alternativas);
	}

	public String getEnunciado() {
		return enunciado;
	}

	public List<Alternativa> getAlternativas() {
		return alternativas;
	}

	/** Posição, a partir de zero, da alternativa correta: o gabarito da questão. */
	public int indiceDaAlternativaCorreta() {
		var indice = 0;
		for (var alternativa : this) {
			if (alternativa.isCorreta()) {
				return indice;
			}
			indice++;
		}
		throw new IllegalStateException(UMA_CORRETA_MENSAGEM);
	}

	@Override
	public Iterator<Alternativa> iterator() {
		return alternativas.iterator();
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outra = (Questao) objeto;
		return enunciado.equals(outra.enunciado) && alternativas.equals(outra.alternativas);
	}

	@Override
	public int hashCode() {
		return Objects.hash(enunciado, alternativas);
	}
}
