package cesar.edu.cesaredu.dominio.cesaredu.usuario;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

/**
 * Identificador do usuário, igual ao login autenticado. O agregado Usuario pertence às funcionalidades do Eric;
 * por enquanto existe apenas o identificador, usado como referência pela matrícula e pelo log de estudo.
 */
public final class UsuarioIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public static final int TAMANHO = 100;

	public UsuarioIdentificador(String valor) {
		super(validar(valor));
	}

	private static String validar(String valor) {
		Validate.notBlank(valor, "Identificador do usuário em branco");
		Validate.isTrue(valor.length() <= TAMANHO, "Identificador do usuário deve possuir no máximo %d caracteres",
				TAMANHO);
		return valor;
	}
}
