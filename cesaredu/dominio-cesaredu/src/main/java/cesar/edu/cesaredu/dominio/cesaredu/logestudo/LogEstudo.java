package cesar.edu.cesaredu.dominio.cesaredu.logestudo;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/** Registro de que o servidor estudou em um dia: no máximo um por servidor e data (AMANDA-F2 RN3). */
public final class LogEstudo implements IAgregado<LogEstudoIdentificador> {
	private final Optional<LogEstudoIdentificador> identificador;
	private final UsuarioIdentificador servidor;
	private final LocalDate data;

	public LogEstudo(Optional<LogEstudoIdentificador> identificador, UsuarioIdentificador servidor, LocalDate data) {
		this.identificador = Objects.requireNonNull(identificador);
		this.servidor = Objects.requireNonNull(servidor);
		this.data = Objects.requireNonNull(data);
	}

	public static LogEstudo registrar(UsuarioIdentificador servidor, LocalDate data) {
		return new LogEstudo(Optional.empty(), servidor, data);
	}

	@Override
	public Optional<LogEstudoIdentificador> getIdentificador() {
		return identificador;
	}

	public UsuarioIdentificador getServidor() {
		return servidor;
	}

	public LocalDate getData() {
		return data;
	}
}
