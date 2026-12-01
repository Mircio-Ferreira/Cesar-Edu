package cesar.edu.cesaredu.aplicacao.cesaredu.minhatrilha.spi;

import java.util.List;

import cesar.edu.cesaredu.aplicacao.cesaredu.minhatrilha.MinhaTrilhaProjecao;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;

public interface IMinhaTrilhaAplicacaoRepositorio {
	/** Trilhas com matrícula ativa do servidor, por nome. */
	List<MinhaTrilhaProjecao> listarDoServidor(UsuarioIdentificador servidor);

	/** Trilhas de que o gestor é responsável, por nome. */
	List<MinhaTrilhaProjecao> listarDoGestor(UsuarioIdentificador gestor);
}
