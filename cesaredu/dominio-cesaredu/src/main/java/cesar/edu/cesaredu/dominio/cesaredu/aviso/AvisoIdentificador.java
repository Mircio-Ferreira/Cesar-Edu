package cesar.edu.cesaredu.dominio.cesaredu.aviso;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class AvisoIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public AvisoIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador do aviso em branco"));
	}
}
