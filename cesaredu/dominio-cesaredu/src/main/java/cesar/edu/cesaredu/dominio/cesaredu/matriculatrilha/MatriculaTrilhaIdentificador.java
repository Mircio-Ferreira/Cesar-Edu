package cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class MatriculaTrilhaIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public MatriculaTrilhaIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador da matrícula da trilha em branco"));
	}
}
