package cesar.edu.cesaredu.infraestrutura.cesaredu.matriculatrilha;

import java.util.Objects;
import java.util.Optional;

import cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha.MatriculaTrilha;
import cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha.MatriculaTrilhaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha.MatriculaTrilhaServico;
import cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha.spi.IMatriculaTrilhaRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import cesar.edu.cesaredu.infraestrutura.cesaredu.trilha.TrilhaDeAprendizagemJpaRepositorio;
import cesar.edu.cesaredu.infraestrutura.cesaredu.usuario.UsuarioJpaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public final class MatriculaTrilhaRepositorio extends
		AgregadoRepositorioAbstrato<MatriculaTrilhaIdentificador, MatriculaTrilha, Long, MatriculaTrilhaJpa>
		implements IMatriculaTrilhaRepositorio {
	private final MatriculaTrilhaJpaRepositorio repositorioJpa;
	private final UsuarioJpaRepositorio usuarioRepositorioJpa;
	private final TrilhaDeAprendizagemJpaRepositorio trilhaRepositorioJpa;

	public MatriculaTrilhaRepositorio(MatriculaTrilhaJpaRepositorio repositorioJpa,
			UsuarioJpaRepositorio usuarioRepositorioJpa, TrilhaDeAprendizagemJpaRepositorio trilhaRepositorioJpa) {
		super(repositorioJpa, MatriculaTrilhaServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.usuarioRepositorioJpa = Objects.requireNonNull(usuarioRepositorioJpa);
		this.trilhaRepositorioJpa = Objects.requireNonNull(trilhaRepositorioJpa);
	}

	@Override
	protected MatriculaTrilhaJpa paraJpa(MatriculaTrilha matricula) {
		Objects.requireNonNull(matricula);
		var servidor = usuarioRepositorioJpa.getReferenceById(Long.valueOf(matricula.getServidor().toString()));
		var trilha = trilhaRepositorioJpa.getReferenceById(Long.valueOf(matricula.getTrilha().toString()));
		return new MatriculaTrilhaJpa(matricula.getIdentificador().map(this::paraIdentificadorJpa).orElse(null),
				servidor, trilha, matricula.isAtiva());
	}

	@Override
	protected MatriculaTrilha paraAgregado(MatriculaTrilhaJpa jpa) {
		Objects.requireNonNull(jpa);
		return new MatriculaTrilha(
				Optional.of(new MatriculaTrilhaIdentificador(jpa.getIdentificador().toString())),
				new UsuarioIdentificador(jpa.getServidor().getIdentificador().toString()),
				new TrilhaDeAprendizagemIdentificador(jpa.getTrilha().getIdentificador().toString()),
				jpa.isAtiva());
	}

	@Override
	protected Long paraIdentificadorJpa(MatriculaTrilhaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).orElseThrow(() -> inexistente(identificador));
	}

	@Override
	public boolean existePorIdentificador(MatriculaTrilhaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).isPresent() && super.existePorIdentificador(identificador);
	}

	@Override
	public boolean existeAtivaPorServidorETrilha(UsuarioIdentificador servidor,
			TrilhaDeAprendizagemIdentificador trilha) {
		Objects.requireNonNull(servidor);
		Objects.requireNonNull(trilha);
		var servidorJpa = converter(servidor.toString());
		var trilhaJpa = converter(trilha.toString());
		return servidorJpa.isPresent() && trilhaJpa.isPresent()
				&& repositorioJpa.existeAtivaPorServidorETrilha(servidorJpa.get(), trilhaJpa.get());
	}

	private static Optional<Long> converter(String valor) {
		try {
			return Optional.of(Long.valueOf(valor));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	private static AgregadoInexistenteExcecao inexistente(MatriculaTrilhaIdentificador identificador) {
		return new AgregadoInexistenteExcecao(
				MatriculaTrilhaServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador));
	}
}
