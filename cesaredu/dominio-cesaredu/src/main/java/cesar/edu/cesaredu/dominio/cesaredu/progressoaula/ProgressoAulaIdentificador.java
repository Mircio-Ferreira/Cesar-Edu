package cesar.edu.cesaredu.dominio.cesaredu.progressoaula;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class ProgressoAulaIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public ProgressoAulaIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador do progresso da aula em branco"));
	}
}
