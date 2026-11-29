package cesar.edu.cesaredu.dominio.cesaredu.avaliacaocurso;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class AvaliacaoCursoIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public AvaliacaoCursoIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador da avaliação do curso em branco"));
	}
}
