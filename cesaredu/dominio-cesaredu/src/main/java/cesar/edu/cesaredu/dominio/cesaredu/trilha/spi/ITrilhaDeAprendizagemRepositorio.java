package cesar.edu.cesaredu.dominio.cesaredu.trilha.spi;

import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagem;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface ITrilhaDeAprendizagemRepositorio
		extends IAgregadoRepositorio<TrilhaDeAprendizagemIdentificador, TrilhaDeAprendizagem> {
	boolean pertenceAoGestor(TrilhaDeAprendizagemIdentificador trilha, UsuarioIdentificador gestor);
}
