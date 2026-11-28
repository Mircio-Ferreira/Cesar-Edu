package cesar.edu.cesaredu.aplicacao.cesaredu.aula;

import cesar.edu.cesaredu.dominio.cesaredu.aula.Aula;
import cesar.edu.cesaredu.dominio.cesaredu.aula.SituacaoAula;
import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

public interface AulaProjecao extends IProjecao<Aula> {
	Long getIdentificador();
	Long getModulo();
	String getTitulo();
	String getDescricao();
	Integer getDuracaoMinutos();
	String getConteudo();
	Integer getPosicao();
	SituacaoAula getSituacao();
}
