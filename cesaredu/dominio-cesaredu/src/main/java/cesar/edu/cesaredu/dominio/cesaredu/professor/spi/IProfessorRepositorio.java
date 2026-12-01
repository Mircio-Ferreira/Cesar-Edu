package cesar.edu.cesaredu.dominio.cesaredu.professor.spi;

import java.util.Optional;

import cesar.edu.cesaredu.dominio.cesaredu.professor.Professor;
import cesar.edu.cesaredu.dominio.cesaredu.professor.ProfessorIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IProfessorRepositorio extends IAgregadoRepositorio<ProfessorIdentificador, Professor> {
	boolean existePorUsuario(UsuarioIdentificador usuario, Optional<ProfessorIdentificador> identificadorIgnorado);

	/** O vínculo do professor com a trilha, para saber a trilha de um curso (AMANDA-F2 RN5). */
	Professor buscarPorUsuario(UsuarioIdentificador usuario) throws AgregadoInexistenteExcecao;
}
