package cesar.edu.cesaredu.dominio.cesaredu.comentario;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class ComentarioIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public ComentarioIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador do comentário em branco"));
	}
}
