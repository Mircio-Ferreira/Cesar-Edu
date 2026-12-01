package cesar.edu.cesaredu.infraestrutura.cesaredu.professor;

import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

import cesar.edu.cesaredu.dominio.cesaredu.professor.Professor;
import cesar.edu.cesaredu.dominio.cesaredu.professor.ProfessorIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.professor.ProfessorServico;
import cesar.edu.cesaredu.dominio.cesaredu.professor.spi.IProfessorRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import cesar.edu.cesaredu.infraestrutura.cesaredu.trilha.TrilhaDeAprendizagemJpaRepositorio;
import cesar.edu.cesaredu.infraestrutura.cesaredu.usuario.UsuarioJpaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

@Component
public final class ProfessorRepositorio
		extends AgregadoRepositorioAbstrato<ProfessorIdentificador, Professor, Long, ProfessorJpa>
		implements IProfessorRepositorio {
	private final ProfessorJpaRepositorio repositorioJpa;
	private final UsuarioJpaRepositorio usuarioRepositorioJpa;
	private final TrilhaDeAprendizagemJpaRepositorio trilhaRepositorioJpa;

	public ProfessorRepositorio(ProfessorJpaRepositorio repositorioJpa, UsuarioJpaRepositorio usuarioRepositorioJpa,
			TrilhaDeAprendizagemJpaRepositorio trilhaRepositorioJpa) {
		super(repositorioJpa, ProfessorServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.usuarioRepositorioJpa = Objects.requireNonNull(usuarioRepositorioJpa);
		this.trilhaRepositorioJpa = Objects.requireNonNull(trilhaRepositorioJpa);
	}

	@Override
	protected ProfessorJpa paraJpa(Professor professor) {
		Objects.requireNonNull(professor);
		var usuario = usuarioRepositorioJpa.getReferenceById(Long.valueOf(professor.getUsuario().toString()));
		var trilha = trilhaRepositorioJpa
				.getReferenceById(Long.valueOf(professor.getTrilha().toString()));
		return new ProfessorJpa(professor.getIdentificador().map(this::paraIdentificadorJpa).orElse(null), usuario,
				trilha);
	}

	@Override
	protected Professor paraAgregado(ProfessorJpa jpa) {
		Objects.requireNonNull(jpa);
		return new Professor(Optional.of(new ProfessorIdentificador(jpa.getIdentificador().toString())),
				new UsuarioIdentificador(jpa.getUsuario().getIdentificador().toString()),
				new TrilhaDeAprendizagemIdentificador(jpa.getTrilha().getIdentificador().toString()));
	}

	@Override
	protected Long paraIdentificadorJpa(ProfessorIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).orElseThrow(() -> inexistente(identificador));
	}

	@Override
	public boolean existePorIdentificador(ProfessorIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).isPresent() && super.existePorIdentificador(identificador);
	}

	@Override
	public boolean existePorUsuario(UsuarioIdentificador usuario,
			Optional<ProfessorIdentificador> identificadorIgnorado) {
		Objects.requireNonNull(usuario);
		Objects.requireNonNull(identificadorIgnorado);
		var usuarioJpa = converter(usuario.toString());
		if (usuarioJpa.isEmpty()) {
			return false;
		}
		var identificadorIgnoradoJpa = identificadorIgnorado.map(this::paraIdentificadorJpa).orElse(null);
		return repositorioJpa.existePorUsuario(usuarioJpa.get(), identificadorIgnoradoJpa);
	}

	@Override
	public Professor buscarPorUsuario(UsuarioIdentificador usuario) {
		Objects.requireNonNull(usuario);
		return converter(usuario.toString()).flatMap(repositorioJpa::buscarPorUsuario).map(this::paraAgregado)
				.orElseThrow(() -> new AgregadoInexistenteExcecao(
						"Não existe professor para o usuário %s".formatted(usuario)));
	}

	private static Optional<Long> converter(String valor) {
		try {
			return Optional.of(Long.valueOf(valor));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	private static AgregadoInexistenteExcecao inexistente(ProfessorIdentificador identificador) {
		return new AgregadoInexistenteExcecao(ProfessorServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador));
	}
}
