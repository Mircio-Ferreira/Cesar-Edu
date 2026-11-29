package cesar.edu.cesaredu.dominio.cesaredu.aviso.spi;

import java.util.List;

import cesar.edu.cesaredu.dominio.cesaredu.aviso.Aviso;
import cesar.edu.cesaredu.dominio.cesaredu.aviso.AvisoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IAvisoRepositorio extends IAgregadoRepositorio<AvisoIdentificador, Aviso> {
	/** Avisos da trilha, em qualquer ordem. */
	List<Aviso> listarPorTrilha(TrilhaDeAprendizagemIdentificador trilha);
}
