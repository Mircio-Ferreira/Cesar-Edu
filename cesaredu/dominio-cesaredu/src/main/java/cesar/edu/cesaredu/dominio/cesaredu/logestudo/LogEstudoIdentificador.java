package cesar.edu.cesaredu.dominio.cesaredu.logestudo;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class LogEstudoIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public LogEstudoIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador do log de estudo em branco"));
	}
}
