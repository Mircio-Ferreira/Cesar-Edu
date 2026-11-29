package cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class SolicitacaoAcessoTrilhaIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public SolicitacaoAcessoTrilhaIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador da solicitação de acesso em branco"));
	}
}
