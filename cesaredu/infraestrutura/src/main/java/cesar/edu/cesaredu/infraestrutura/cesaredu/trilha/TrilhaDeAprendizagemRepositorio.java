package cesar.edu.cesaredu.infraestrutura.cesaredu.trilha;

import java.util.Objects;
import java.util.Optional;

import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagem;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemServico;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.spi.ITrilhaDeAprendizagemRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import cesar.edu.cesaredu.infraestrutura.cesaredu.usuario.UsuarioJpaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public final class TrilhaDeAprendizagemRepositorio extends
		AgregadoRepositorioAbstrato<TrilhaDeAprendizagemIdentificador, TrilhaDeAprendizagem, Long, TrilhaDeAprendizagemJpa>
		implements ITrilhaDeAprendizagemRepositorio {
	private final TrilhaDeAprendizagemJpaRepositorio repositorioJpa;
	private final UsuarioJpaRepositorio usuarioRepositorioJpa;

	public TrilhaDeAprendizagemRepositorio(TrilhaDeAprendizagemJpaRepositorio repositorioJpa,
			UsuarioJpaRepositorio usuarioRepositorioJpa) {
		super(repositorioJpa, TrilhaDeAprendizagemServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.usuarioRepositorioJpa = Objects.requireNonNull(usuarioRepositorioJpa);
	}

	@Override
	protected TrilhaDeAprendizagemJpa paraJpa(TrilhaDeAprendizagem trilha) {
		Objects.requireNonNull(trilha);
		var gestorId = Long.valueOf(trilha.getGestor().toString());
		var gestor = usuarioRepositorioJpa.getReferenceById(gestorId);
		return new TrilhaDeAprendizagemJpa(trilha.getIdentificador().map(this::paraIdentificadorJpa).orElse(null),
				trilha.getNome(), gestor);
	}

	@Override
	protected TrilhaDeAprendizagem paraAgregado(TrilhaDeAprendizagemJpa jpa) {
		Objects.requireNonNull(jpa);
		var gestor = new UsuarioIdentificador(jpa.getGestor().getIdentificador().toString());
		return new TrilhaDeAprendizagem(Optional.of(new TrilhaDeAprendizagemIdentificador(jpa.getIdentificador().toString())),
				jpa.getNome(), gestor);
	}

	@Override
	protected Long paraIdentificadorJpa(TrilhaDeAprendizagemIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).orElseThrow(() -> inexistente(identificador));
	}

	@Override
	public boolean existePorIdentificador(TrilhaDeAprendizagemIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).isPresent() && super.existePorIdentificador(identificador);
	}

	@Override
	public boolean pertenceAoGestor(TrilhaDeAprendizagemIdentificador trilha, UsuarioIdentificador gestor) {
		Objects.requireNonNull(trilha);
		Objects.requireNonNull(gestor);
		var trilhaJpa = converter(trilha.toString());
		var gestorJpa = converter(gestor.toString());
		return trilhaJpa.isPresent() && gestorJpa.isPresent()
				&& repositorioJpa.pertenceAoGestor(trilhaJpa.get(), gestorJpa.get());
	}

	private static Optional<Long> converter(String valor) {
		try {
			return Optional.of(Long.valueOf(valor));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	private static AgregadoInexistenteExcecao inexistente(TrilhaDeAprendizagemIdentificador identificador) {
		return new AgregadoInexistenteExcecao(
				TrilhaDeAprendizagemServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador));
	}
}
