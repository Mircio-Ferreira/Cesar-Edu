package cesar.edu.cesaredu.aplicacao.cesaredu.perfil.spi;

import cesar.edu.cesaredu.aplicacao.cesaredu.perfil.PerfilProjecao;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;

public interface IPerfilAplicacaoRepositorio {
	/** Nome da conta e trilha do vínculo de professor; vazio quando a conta não tem cadastro. */
	PerfilProjecao buscar(UsuarioIdentificador usuario);
}
