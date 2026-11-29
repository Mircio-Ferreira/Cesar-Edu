package cesar.edu.cesaredu.infraestrutura.cesaredu.aviso;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import cesar.edu.cesaredu.dominio.cesaredu.aviso.Aviso;
import cesar.edu.cesaredu.dominio.cesaredu.aviso.AvisoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.aviso.AvisoServico;
import cesar.edu.cesaredu.dominio.cesaredu.aviso.spi.IAvisoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import cesar.edu.cesaredu.infraestrutura.cesaredu.trilha.TrilhaDeAprendizagemJpaRepositorio;
import cesar.edu.cesaredu.infraestrutura.cesaredu.usuario.UsuarioJpaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public final class AvisoRepositorio extends AgregadoRepositorioAbstrato<AvisoIdentificador, Aviso, Long, AvisoJpa>
		implements IAvisoRepositorio {
	private final AvisoJpaRepositorio repositorioJpa;
	private final TrilhaDeAprendizagemJpaRepositorio trilhaRepositorioJpa;
	private final UsuarioJpaRepositorio usuarioRepositorioJpa;

	public AvisoRepositorio(AvisoJpaRepositorio repositorioJpa, TrilhaDeAprendizagemJpaRepositorio trilhaRepositorioJpa,
			UsuarioJpaRepositorio usuarioRepositorioJpa) {
		super(repositorioJpa, AvisoServico.IDENTIFICADOR_INEXISTENTE_MODELO);

		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.trilhaRepositorioJpa = Objects.requireNonNull(trilhaRepositorioJpa);
		this.usuarioRepositorioJpa = Objects.requireNonNull(usuarioRepositorioJpa);
	}

	@Override
	protected AvisoJpa paraJpa(Aviso agregado) {
		Objects.requireNonNull(agregado);

		var identificador = agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		var trilha = trilhaRepositorioJpa.getReferenceById(Long.valueOf(agregado.getTrilha().toString()));
		var gestor = usuarioRepositorioJpa.getReferenceById(Long.valueOf(agregado.getGestor().toString()));
		return new AvisoJpa(identificador, trilha, gestor, agregado.getConteudo(), agregado.getInstante().orElseThrow(),
				agregado.getAtualizadoEm().orElse(null));
	}

	@Override
	protected Aviso paraAgregado(AvisoJpa agregadoJpa) {
		Objects.requireNonNull(agregadoJpa);

		var identificador = new AvisoIdentificador(agregadoJpa.getIdentificador().toString());
		var trilha = new TrilhaDeAprendizagemIdentificador(agregadoJpa.getTrilha().getIdentificador().toString());
		var gestor = new UsuarioIdentificador(agregadoJpa.getGestor().getIdentificador().toString());
		return new Aviso(Optional.of(identificador), trilha, gestor, agregadoJpa.getConteudo(),
				Optional.of(agregadoJpa.getInstante()), Optional.ofNullable(agregadoJpa.getAtualizadoEm()));
	}

	@Override
	protected Long paraIdentificadorJpa(AvisoIdentificador identificador) {
		Objects.requireNonNull(identificador);

		return converter(identificador.toString()).orElseThrow(() -> {
			var mensagem = AvisoServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador);
			return new AgregadoInexistenteExcecao(mensagem);
		});
	}

	private static Optional<Long> converter(String valor) {
		try {
			return Optional.of(Long.valueOf(valor));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	public boolean existePorIdentificador(AvisoIdentificador identificador) {
		Objects.requireNonNull(identificador);

		return converter(identificador.toString()).isPresent() && super.existePorIdentificador(identificador);
	}

	@Override
	public List<Aviso> listarPorTrilha(TrilhaDeAprendizagemIdentificador trilha) {
		Objects.requireNonNull(trilha);

		return converter(trilha.toString())
				.map(id -> repositorioJpa.listarPorTrilha(id).stream().map(this::paraAgregado).toList())
				.orElseGet(List::of);
	}
}
