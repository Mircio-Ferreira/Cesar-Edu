package cesar.edu.cesaredu.dominio.cesaredu.trilha;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class TrilhaDeAprendizagemIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public TrilhaDeAprendizagemIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador da trilha em branco"));
	}
}
