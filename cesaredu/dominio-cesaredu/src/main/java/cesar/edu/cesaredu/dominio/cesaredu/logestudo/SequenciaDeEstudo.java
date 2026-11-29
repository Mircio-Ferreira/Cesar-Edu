package cesar.edu.cesaredu.dominio.cesaredu.logestudo;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Objects;
import java.util.TreeSet;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * Sequência de dias consecutivos de estudo (streak), calculada a partir das datas dos logs de estudo: conta os
 * dias seguidos que terminam no último dia estudado (AMANDA-F2 RN3).
 */
public final class SequenciaDeEstudo implements IObjetoValor {
	public static final String DIAS_INVALIDOS = "A sequência de estudo não pode ser negativa";

	private final int dias;

	public SequenciaDeEstudo(int dias) {
		Validate.isTrue(dias >= 0, DIAS_INVALIDOS);
		this.dias = dias;
	}

	public static SequenciaDeEstudo de(Collection<LocalDate> datas) {
		Objects.requireNonNull(datas);
		var ordenadas = new TreeSet<LocalDate>(datas);
		if (ordenadas.isEmpty()) {
			return new SequenciaDeEstudo(0);
		}
		var dias = 1;
		var atual = ordenadas.last();
		while (ordenadas.contains(atual.minusDays(1))) {
			atual = atual.minusDays(1);
			dias++;
		}
		return new SequenciaDeEstudo(dias);
	}

	public int getDias() {
		return dias;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		return objeto instanceof SequenciaDeEstudo outra && dias == outra.dias;
	}

	@Override
	public int hashCode() {
		return Integer.hashCode(dias);
	}

	@Override
	public String toString() {
		return String.valueOf(dias);
	}
}
