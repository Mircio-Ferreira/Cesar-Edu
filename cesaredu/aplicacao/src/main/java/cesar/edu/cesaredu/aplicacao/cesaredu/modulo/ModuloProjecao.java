package cesar.edu.cesaredu.aplicacao.cesaredu.modulo;

import cesar.edu.cesaredu.dominio.cesaredu.modulo.Modulo;
import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

public interface ModuloProjecao extends IProjecao<Modulo> {
	Long getIdentificador();
	Long getCurso();
	String getTitulo();
	String getDescricao();
	Integer getPosicao();
	/** Quantidade de aulas ativas do módulo. */
	Long getQuantidadeAulas();
	/** Soma da duração, em minutos, das aulas ativas. */
	Long getDuracaoMinutos();
}
