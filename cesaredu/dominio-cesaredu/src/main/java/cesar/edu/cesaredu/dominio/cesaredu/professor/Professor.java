package cesar.edu.cesaredu.dominio.cesaredu.professor;

import java.util.Objects;
import java.util.Optional;

import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

public final class Professor implements IAgregado<ProfessorIdentificador> {
	private final Optional<ProfessorIdentificador> identificador;
	private final UsuarioIdentificador usuario;
	private final TrilhaDeAprendizagemIdentificador trilha;

	public Professor(Optional<ProfessorIdentificador> identificador, UsuarioIdentificador usuario,
			TrilhaDeAprendizagemIdentificador trilha) {
		this.identificador = Objects.requireNonNull(identificador);
		this.usuario = Objects.requireNonNull(usuario);
		this.trilha = Objects.requireNonNull(trilha);
	}

	@Override
	public Optional<ProfessorIdentificador> getIdentificador() {
		return identificador;
	}

	public UsuarioIdentificador getUsuario() {
		return usuario;
	}

	public TrilhaDeAprendizagemIdentificador getTrilha() {
		return trilha;
	}
}
