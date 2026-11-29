package cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

/**
 * Justificativa do pedido de acesso a uma trilha (AMANDA-F1 RN2): de 10 a 500 caracteres válidos. Os espaços nas
 * extremidades são descartados antes de contar, então texto em branco ou só com espaços é recusado.
 */
public final class Justificativa extends ObjetoValorStringAbstrato {
	public static final int TAMANHO_MINIMO = 10;
	public static final int TAMANHO_MAXIMO = 500;
	public static final String TAMANHO_INVALIDO = "A justificativa deve ter entre 10 e 500 caracteres";

	public Justificativa(String valor) {
		super(validar(valor));
	}

	private static String validar(String valor) {
		Validate.notNull(valor, TAMANHO_INVALIDO);
		var texto = valor.trim();
		Validate.isTrue(texto.length() >= TAMANHO_MINIMO && texto.length() <= TAMANHO_MAXIMO, TAMANHO_INVALIDO);
		return texto;
	}
}
