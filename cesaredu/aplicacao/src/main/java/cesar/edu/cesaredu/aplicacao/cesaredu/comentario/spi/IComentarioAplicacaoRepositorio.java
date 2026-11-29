package cesar.edu.cesaredu.aplicacao.cesaredu.comentario.spi;

import cesar.edu.cesaredu.aplicacao.cesaredu.comentario.ComentarioConsulta;
import cesar.edu.cesaredu.aplicacao.cesaredu.comentario.ComentarioProjecao;
import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;

public interface IComentarioAplicacaoRepositorio
		extends IAgregadoAplicacaoRepositorio<ComentarioProjecao, ComentarioConsulta> {
}
