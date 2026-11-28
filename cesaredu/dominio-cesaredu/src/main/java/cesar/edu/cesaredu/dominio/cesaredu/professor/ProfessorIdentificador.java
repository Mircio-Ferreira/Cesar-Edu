package cesar.edu.cesaredu.dominio.cesaredu.professor;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class ProfessorIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public ProfessorIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador do professor em branco"));
	}
}
