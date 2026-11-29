package cesar.edu.cesaredu.dominio.cesaredu.comentario.spi;

import java.util.List;

import cesar.edu.cesaredu.dominio.cesaredu.comentario.Comentario;
import cesar.edu.cesaredu.dominio.cesaredu.comentario.ComentarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IComentarioRepositorio extends IAgregadoRepositorio<ComentarioIdentificador, Comentario> {
	/** Respostas do comentário pai, em qualquer ordem. */
	List<Comentario> listarRespostas(ComentarioIdentificador pai);
}
