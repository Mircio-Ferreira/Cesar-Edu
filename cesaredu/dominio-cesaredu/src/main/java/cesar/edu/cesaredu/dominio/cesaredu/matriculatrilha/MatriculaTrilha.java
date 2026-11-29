package cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha;

import java.util.Objects;
import java.util.Optional;

import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

public final class MatriculaTrilha implements IAgregado<MatriculaTrilhaIdentificador> {
	private final Optional<MatriculaTrilhaIdentificador> identificador;
	private final UsuarioIdentificador servidor;
	private final TrilhaDeAprendizagemIdentificador trilha;
	private final boolean ativa;

	public MatriculaTrilha(Optional<MatriculaTrilhaIdentificador> identificador, UsuarioIdentificador servidor,
			TrilhaDeAprendizagemIdentificador trilha, boolean ativa) {
		this.identificador = Objects.requireNonNull(identificador);
		this.servidor = Objects.requireNonNull(servidor);
		this.trilha = Objects.requireNonNull(trilha);
		this.ativa = ativa;
	}

	@Override
	public Optional<MatriculaTrilhaIdentificador> getIdentificador() {
		return identificador;
	}

	public UsuarioIdentificador getServidor() {
		return servidor;
	}

	public TrilhaDeAprendizagemIdentificador getTrilha() {
		return trilha;
	}

	public boolean isAtiva() {
		return ativa;
	}
}
