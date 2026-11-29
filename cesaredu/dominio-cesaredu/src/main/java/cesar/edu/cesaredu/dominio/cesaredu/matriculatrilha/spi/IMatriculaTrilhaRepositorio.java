package cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha.spi;

import cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha.MatriculaTrilha;
import cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha.MatriculaTrilhaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IMatriculaTrilhaRepositorio
		extends IAgregadoRepositorio<MatriculaTrilhaIdentificador, MatriculaTrilha> {
	boolean existeAtivaPorServidorETrilha(UsuarioIdentificador servidor, TrilhaDeAprendizagemIdentificador trilha);
}
