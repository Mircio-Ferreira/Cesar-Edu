package cesar.edu.cesaredu.dominio.cesaredu.usuario.spi;

import java.util.Optional;

import cesar.edu.cesaredu.dominio.cesaredu.usuario.Usuario;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IUsuarioRepositorio extends IAgregadoRepositorio<UsuarioIdentificador, Usuario> {
	Optional<Usuario> buscarPorEmailContato(String emailContato);

	boolean existePorCpf(String cpf, Optional<UsuarioIdentificador> identificadorIgnorado);

	boolean existePorEmail(String emailContato, Optional<UsuarioIdentificador> identificadorIgnorado);
}
