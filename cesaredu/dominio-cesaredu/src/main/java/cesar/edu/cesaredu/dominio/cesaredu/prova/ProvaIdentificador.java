package cesar.edu.cesaredu.dominio.cesaredu.prova;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class ProvaIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public ProvaIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador da prova em branco"));
	}
}
