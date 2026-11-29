package cesar.edu.cesaredu.infraestrutura.cesaredu.logestudo;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import cesar.edu.cesaredu.dominio.cesaredu.logestudo.LogEstudo;
import cesar.edu.cesaredu.dominio.cesaredu.logestudo.LogEstudoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.logestudo.spi.ILogEstudoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public final class LogEstudoRepositorio
		extends AgregadoRepositorioAbstrato<LogEstudoIdentificador, LogEstudo, Long, LogEstudoJpa>
		implements ILogEstudoRepositorio {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe log de estudo com o identificador %s";

	private final LogEstudoJpaRepositorio repositorioJpa;

	public LogEstudoRepositorio(LogEstudoJpaRepositorio repositorioJpa) {
		super(repositorioJpa, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected LogEstudoJpa paraJpa(LogEstudo agregado) {
		Objects.requireNonNull(agregado);
		var identificador = agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		return new LogEstudoJpa(identificador, agregado.getServidor().toString(), agregado.getData());
	}

	@Override
	protected LogEstudo paraAgregado(LogEstudoJpa agregadoJpa) {
		Objects.requireNonNull(agregadoJpa);
		return new LogEstudo(Optional.of(new LogEstudoIdentificador(agregadoJpa.getIdentificador().toString())),
				new UsuarioIdentificador(agregadoJpa.getServidor()), agregadoJpa.getData());
	}

	@Override
	protected Long paraIdentificadorJpa(LogEstudoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador).orElseThrow(
				() -> new AgregadoInexistenteExcecao(IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	private static Optional<Long> converter(LogEstudoIdentificador identificador) {
		try {
			return Optional.of(Long.valueOf(identificador.toString()));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	public boolean existePorIdentificador(LogEstudoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador).isPresent() && super.existePorIdentificador(identificador);
	}

	@Override
	public boolean existePorServidorEData(UsuarioIdentificador servidor, LocalDate data) {
		Objects.requireNonNull(servidor);
		Objects.requireNonNull(data);
		return repositorioJpa.existsByServidorAndData(servidor.toString(), data);
	}

	@Override
	public List<LocalDate> listarDatas(UsuarioIdentificador servidor) {
		Objects.requireNonNull(servidor);
		return repositorioJpa.listarDatas(servidor.toString());
	}
}
