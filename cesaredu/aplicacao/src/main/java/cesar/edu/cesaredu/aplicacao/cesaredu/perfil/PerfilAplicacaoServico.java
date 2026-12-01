package cesar.edu.cesaredu.aplicacao.cesaredu.perfil;

import java.util.Objects;

import cesar.edu.cesaredu.aplicacao.cesaredu.perfil.spi.IPerfilAplicacaoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/** Consulta o perfil do próprio usuário autenticado; não há acesso ao perfil de outra pessoa. */
public final class PerfilAplicacaoServico {
	private final ISegurancaServico segurancaServico;
	private final IPerfilAplicacaoRepositorio repositorio;

	public PerfilAplicacaoServico(ISegurancaServico segurancaServico, IPerfilAplicacaoRepositorio repositorio) {
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
		this.repositorio = Objects.requireNonNull(repositorio);
	}

	public PerfilProjecao meuPerfil() {
		return repositorio.buscar(new UsuarioIdentificador(segurancaServico.getUsuario()));
	}
}
