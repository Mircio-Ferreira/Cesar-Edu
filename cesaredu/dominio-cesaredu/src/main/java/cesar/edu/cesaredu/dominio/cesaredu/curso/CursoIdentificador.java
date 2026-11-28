package cesar.edu.cesaredu.dominio.cesaredu.curso;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class CursoIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public CursoIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador do curso em branco"));
	}
}
