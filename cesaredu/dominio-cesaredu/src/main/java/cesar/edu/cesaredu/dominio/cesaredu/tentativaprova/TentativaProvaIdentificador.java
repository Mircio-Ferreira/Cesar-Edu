package cesar.edu.cesaredu.dominio.cesaredu.tentativaprova;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class TentativaProvaIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public TentativaProvaIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador da tentativa de prova em branco"));
	}
}
