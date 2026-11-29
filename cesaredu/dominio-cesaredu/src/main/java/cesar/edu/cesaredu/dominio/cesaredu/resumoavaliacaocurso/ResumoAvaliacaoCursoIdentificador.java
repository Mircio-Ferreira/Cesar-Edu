package cesar.edu.cesaredu.dominio.cesaredu.resumoavaliacaocurso;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class ResumoAvaliacaoCursoIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public ResumoAvaliacaoCursoIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador do resumo das avaliações do curso em branco"));
	}
}
