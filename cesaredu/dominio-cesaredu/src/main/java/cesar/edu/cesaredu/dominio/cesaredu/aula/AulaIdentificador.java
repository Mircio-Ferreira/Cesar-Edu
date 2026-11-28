package cesar.edu.cesaredu.dominio.cesaredu.aula;

import org.apache.commons.lang3.Validate;
import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class AulaIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public AulaIdentificador(String valor) { super(Validate.notBlank(valor, "Identificador da aula em branco")); }
}
