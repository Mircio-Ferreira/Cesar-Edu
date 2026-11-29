package cesar.edu.cesaredu.dominio.cesaredu.trilha;

import java.util.Objects;
import java.util.Optional;

import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.spi.ITrilhaDeAprendizagemRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

public final class AcessoGestorTrilha {
	private final ISegurancaServico segurancaServico;
	private final ITrilhaDeAprendizagemRepositorio repositorio;

	public AcessoGestorTrilha(ISegurancaServico segurancaServico, ITrilhaDeAprendizagemRepositorio repositorio) {
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
		this.repositorio = Objects.requireNonNull(repositorio);
	}

	public boolean gestorAtivo() {
		return segurancaServico.possuiAutorizacao(Autorizacao.GESTOR.name());
	}

	public boolean responsavel(TrilhaDeAprendizagemIdentificador trilha) {
		Objects.requireNonNull(trilha);
		if (!gestorAtivo()) {
			return false;
		}
		var gestor = new UsuarioIdentificador(segurancaServico.getUsuario());
		return repositorio.pertenceAoGestor(trilha, gestor);
	}

	public Optional<UsuarioIdentificador> gestorAutenticado() {
		if (!gestorAtivo()) {
			return Optional.empty();
		}
		return Optional.of(new UsuarioIdentificador(segurancaServico.getUsuario()));
	}
}
