package cesar.edu.cesaredu.dominio.cesaredu.trilha;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

public final class TrilhaDeAprendizagem implements IAgregado<TrilhaDeAprendizagemIdentificador> {
	private final Optional<TrilhaDeAprendizagemIdentificador> identificador;
	private final String nome;
	private final UsuarioIdentificador gestor;

	public TrilhaDeAprendizagem(Optional<TrilhaDeAprendizagemIdentificador> identificador, String nome,
			UsuarioIdentificador gestor) {
		this.identificador = Objects.requireNonNull(identificador);
		Validate.notBlank(nome, "Nome da trilha em branco");
		this.nome = nome.trim();
		this.gestor = Objects.requireNonNull(gestor);
	}

	@Override
	public Optional<TrilhaDeAprendizagemIdentificador> getIdentificador() {
		return identificador;
	}

	public String getNome() {
		return nome;
	}

	public UsuarioIdentificador getGestor() {
		return gestor;
	}
}
