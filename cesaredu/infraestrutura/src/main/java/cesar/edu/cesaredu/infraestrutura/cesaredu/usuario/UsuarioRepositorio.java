package cesar.edu.cesaredu.infraestrutura.cesaredu.usuario;

import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import cesar.edu.cesaredu.dominio.cesaredu.usuario.Usuario;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioServico;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.spi.IUsuarioRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public final class UsuarioRepositorio
		extends AgregadoRepositorioAbstrato<UsuarioIdentificador, Usuario, Long, UsuarioJpa>
		implements IUsuarioRepositorio {
	private final UsuarioJpaRepositorio repositorioJpa;

	public UsuarioRepositorio(UsuarioJpaRepositorio repositorioJpa) {
		super(repositorioJpa, UsuarioServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected UsuarioJpa paraJpa(Usuario usuario) {
		Objects.requireNonNull(usuario);
		return new UsuarioJpa(usuario.getIdentificador().map(this::paraIdentificadorJpa).orElse(null),
				usuario.getNome(), usuario.getCpf(), usuario.getEmailContato(), usuario.getPerfil(), usuario.isAtivo(),
				usuario.credencialCodificada(), usuario.isAlteracaoCredencialPendente());
	}

	@Override
	protected Usuario paraAgregado(UsuarioJpa jpa) {
		Objects.requireNonNull(jpa);
		return new Usuario(Optional.of(new UsuarioIdentificador(jpa.getIdentificador().toString())), jpa.getNome(),
				jpa.getCpf(), jpa.getEmailContato(), jpa.getPerfil(), jpa.isAtivo(), jpa.getCredencialCodificada(),
				jpa.isAlteracaoCredencialPendente());
	}

	@Override
	protected Long paraIdentificadorJpa(UsuarioIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).orElseThrow(() -> inexistente(identificador));
	}

	@Override
	public boolean existePorIdentificador(UsuarioIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).isPresent() && super.existePorIdentificador(identificador);
	}

	@Override
	public boolean existePorCpf(String cpf, Optional<UsuarioIdentificador> identificadorIgnorado) {
		Objects.requireNonNull(cpf);
		Objects.requireNonNull(identificadorIgnorado);
		return repositorioJpa.existePorCpf(cpf, identificadorIgnorado.map(this::paraIdentificadorJpa).orElse(null));
	}

	@Override
	public Optional<Usuario> buscarPorEmailContato(String emailContato) {
		Objects.requireNonNull(emailContato);
		var normalizado = emailContato.trim().toLowerCase(Locale.ROOT);
		return repositorioJpa.findByEmailContato(normalizado).map(this::paraAgregado);
	}

	@Override
	public boolean existePorEmail(String emailContato, Optional<UsuarioIdentificador> identificadorIgnorado) {
		Objects.requireNonNull(emailContato);
		Objects.requireNonNull(identificadorIgnorado);
		return repositorioJpa.existePorEmail(emailContato,
				identificadorIgnorado.map(this::paraIdentificadorJpa).orElse(null));
	}

	private static Optional<Long> converter(String valor) {
		try {
			return Optional.of(Long.valueOf(valor));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	private static AgregadoInexistenteExcecao inexistente(UsuarioIdentificador identificador) {
		return new AgregadoInexistenteExcecao(UsuarioServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador));
	}
}
