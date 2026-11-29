package cesar.edu.cesaredu.dominio.cesaredu.matriculacurso;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class MatriculaCursoIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public MatriculaCursoIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador da matrícula no curso em branco"));
	}
}
