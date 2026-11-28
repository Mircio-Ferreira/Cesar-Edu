package cesar.edu.cesaredu.dominio.cesaredu.modulo;

import org.apache.commons.lang3.Validate;
import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class ModuloIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public ModuloIdentificador(String valor) { super(Validate.notBlank(valor, "Identificador do módulo em branco")); }
}
