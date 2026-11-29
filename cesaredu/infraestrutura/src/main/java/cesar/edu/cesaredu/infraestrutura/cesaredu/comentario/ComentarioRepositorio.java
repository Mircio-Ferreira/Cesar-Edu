package cesar.edu.cesaredu.infraestrutura.cesaredu.comentario;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.comentario.Comentario;
import cesar.edu.cesaredu.dominio.cesaredu.comentario.ComentarioIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.comentario.ComentarioServico;
import cesar.edu.cesaredu.dominio.cesaredu.comentario.spi.IComentarioRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import cesar.edu.cesaredu.infraestrutura.cesaredu.aula.AulaJpaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public final class ComentarioRepositorio
		extends AgregadoRepositorioAbstrato<ComentarioIdentificador, Comentario, Long, ComentarioJpa>
		implements IComentarioRepositorio {
	private final ComentarioJpaRepositorio repositorioJpa;
	private final AulaJpaRepositorio aulaRepositorioJpa;

	public ComentarioRepositorio(ComentarioJpaRepositorio repositorioJpa, AulaJpaRepositorio aulaRepositorioJpa) {
		super(repositorioJpa, ComentarioServico.IDENTIFICADOR_INEXISTENTE_MODELO);

		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.aulaRepositorioJpa = Objects.requireNonNull(aulaRepositorioJpa);
	}

	@Override
	protected ComentarioJpa paraJpa(Comentario agregado) {
		Objects.requireNonNull(agregado);

		var identificador = agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		var aula = aulaRepositorioJpa.getReferenceById(Long.valueOf(agregado.getAula().toString()));
		var pai = agregado.getComentarioPai().map(this::paraIdentificadorJpa).map(repositorioJpa::getReferenceById)
				.orElse(null);
		return new ComentarioJpa(identificador, aula, agregado.getAutor().toString(), pai, agregado.getConteudo(),
				agregado.isEditado(), agregado.getInstante().orElseThrow());
	}

	@Override
	protected Comentario paraAgregado(ComentarioJpa agregadoJpa) {
		Objects.requireNonNull(agregadoJpa);

		var identificador = new ComentarioIdentificador(agregadoJpa.getIdentificador().toString());
		var aula = new AulaIdentificador(agregadoJpa.getAula().getIdentificador().toString());
		var pai = Optional.ofNullable(agregadoJpa.getPai())
				.map(jpa -> new ComentarioIdentificador(jpa.getIdentificador().toString()));
		return new Comentario(Optional.of(identificador), aula, new UsuarioIdentificador(agregadoJpa.getAutor()), pai,
				agregadoJpa.getConteudo(), agregadoJpa.isEditado(), Optional.of(agregadoJpa.getInstante()));
	}

	@Override
	protected Long paraIdentificadorJpa(ComentarioIdentificador identificador) {
		Objects.requireNonNull(identificador);

		return converter(identificador).orElseThrow(() -> {
			var mensagem = ComentarioServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador);
			return new AgregadoInexistenteExcecao(mensagem);
		});
	}

	private static Optional<Long> converter(ComentarioIdentificador identificador) {
		try {
			return Optional.of(Long.valueOf(identificador.toString()));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	public boolean existePorIdentificador(ComentarioIdentificador identificador) {
		Objects.requireNonNull(identificador);

		return converter(identificador).isPresent() && super.existePorIdentificador(identificador);
	}

	@Override
	public List<Comentario> listarRespostas(ComentarioIdentificador pai) {
		Objects.requireNonNull(pai);

		return converter(pai).map(id -> repositorioJpa.listarRespostas(id).stream().map(this::paraAgregado).toList())
				.orElseGet(List::of);
	}
}
