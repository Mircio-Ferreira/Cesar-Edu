package cesar.edu.cesaredu.infraestrutura.cesaredu.tentativaprova;

import java.util.Objects;
import java.util.Optional;

import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.prova.ProvaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.tentativaprova.TentativaProva;
import cesar.edu.cesaredu.dominio.cesaredu.tentativaprova.TentativaProvaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.tentativaprova.spi.ITentativaProvaRepositorio;
import cesar.edu.cesaredu.infraestrutura.cesaredu.prova.ProvaJpaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public final class TentativaProvaRepositorio
		extends AgregadoRepositorioAbstrato<TentativaProvaIdentificador, TentativaProva, Long, TentativaProvaJpa>
		implements ITentativaProvaRepositorio {
	private final ProvaJpaRepositorio provaRepositorioJpa;
	private final MatriculaReferenciaJpaRepositorio matriculaRepositorioJpa;

	public TentativaProvaRepositorio(TentativaProvaJpaRepositorio repositorioJpa,
			ProvaJpaRepositorio provaRepositorioJpa, MatriculaReferenciaJpaRepositorio matriculaRepositorioJpa) {
		super(repositorioJpa, TentativaProva.IDENTIFICADOR_INEXISTENTE_MODELO);

		this.provaRepositorioJpa = Objects.requireNonNull(provaRepositorioJpa);
		this.matriculaRepositorioJpa = Objects.requireNonNull(matriculaRepositorioJpa);
	}

	@Override
	protected TentativaProvaJpa paraJpa(TentativaProva agregado) {
		Objects.requireNonNull(agregado);

		var identificador = agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		var prova = provaRepositorioJpa.getReferenceById(Long.valueOf(agregado.getProva().toString()));
		var matricula = matriculaRepositorioJpa.getReferenceById(Long.valueOf(agregado.getMatricula().toString()));
		return new TentativaProvaJpa(identificador, prova, matricula, agregado.getNumero(), agregado.getNota(),
				agregado.getNotaCorteAplicada());
	}

	@Override
	protected TentativaProva paraAgregado(TentativaProvaJpa agregadoJpa) {
		Objects.requireNonNull(agregadoJpa);

		var identificador = new TentativaProvaIdentificador(
				Objects.requireNonNull(agregadoJpa.getIdentificador()).toString());
		var prova = new ProvaIdentificador(
				Objects.requireNonNull(agregadoJpa.getProva().getIdentificador()).toString());
		var matricula = new MatriculaCursoIdentificador(agregadoJpa.getMatricula().getIdentificador().toString());
		return new TentativaProva(Optional.of(identificador), prova, matricula, agregadoJpa.getNumero(),
				agregadoJpa.getNota(), agregadoJpa.getNotaCorteAplicada());
	}

	@Override
	protected Long paraIdentificadorJpa(TentativaProvaIdentificador identificador) {
		Objects.requireNonNull(identificador);

		return converter(identificador).orElseThrow(() -> {
			var mensagem = TentativaProva.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador);
			return new AgregadoInexistenteExcecao(mensagem);
		});
	}

	private static Optional<Long> converter(TentativaProvaIdentificador identificador) {
		try {
			return Optional.of(Long.valueOf(identificador.toString()));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	public boolean existePorIdentificador(TentativaProvaIdentificador identificador) {
		Objects.requireNonNull(identificador);

		return converter(identificador).isPresent() && super.existePorIdentificador(identificador);
	}
}
