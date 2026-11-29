package cesar.edu.cesaredu.infraestrutura.cesaredu.avaliacaocurso;

import java.util.Objects;
import java.util.Optional;

import cesar.edu.cesaredu.dominio.cesaredu.avaliacaocurso.AvaliacaoCurso;
import cesar.edu.cesaredu.dominio.cesaredu.avaliacaocurso.AvaliacaoCursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.avaliacaocurso.AvaliacaoCursoServico;
import cesar.edu.cesaredu.dominio.cesaredu.avaliacaocurso.spi.IAvaliacaoCursoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCursoIdentificador;
import cesar.edu.cesaredu.infraestrutura.cesaredu.integracao.AvaliacaoCursoJpa;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public final class AvaliacaoCursoRepositorio
		extends AgregadoRepositorioAbstrato<AvaliacaoCursoIdentificador, AvaliacaoCurso, Long, AvaliacaoCursoJpa>
		implements IAvaliacaoCursoRepositorio {
	private final AvaliacaoCursoJpaRepositorio repositorioJpa;

	public AvaliacaoCursoRepositorio(AvaliacaoCursoJpaRepositorio repositorioJpa) {
		super(repositorioJpa, AvaliacaoCursoServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected AvaliacaoCursoJpa paraJpa(AvaliacaoCurso agregado) {
		Objects.requireNonNull(agregado);
		var identificador = agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		return new AvaliacaoCursoJpa(identificador, Long.valueOf(agregado.getMatricula().toString()),
				agregado.getNota(), agregado.getComentario().orElse(null));
	}

	@Override
	protected AvaliacaoCurso paraAgregado(AvaliacaoCursoJpa agregadoJpa) {
		Objects.requireNonNull(agregadoJpa);
		return new AvaliacaoCurso(Optional.of(new AvaliacaoCursoIdentificador(agregadoJpa.getIdentificador().toString())),
				new MatriculaCursoIdentificador(agregadoJpa.getMatricula().toString()), agregadoJpa.getNota(),
				Optional.ofNullable(agregadoJpa.getComentario()));
	}

	@Override
	protected Long paraIdentificadorJpa(AvaliacaoCursoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).orElseThrow(() -> new AgregadoInexistenteExcecao(
				AvaliacaoCursoServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	private static Optional<Long> converter(String valor) {
		try {
			return Optional.of(Long.valueOf(valor));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	public boolean existePorIdentificador(AvaliacaoCursoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).isPresent() && super.existePorIdentificador(identificador);
	}

	@Override
	public boolean existePorMatricula(MatriculaCursoIdentificador matricula) {
		Objects.requireNonNull(matricula);
		return converter(matricula.toString()).map(repositorioJpa::existsByMatricula).orElse(false);
	}

	@Override
	public AvaliacaoCurso buscarPorMatricula(MatriculaCursoIdentificador matricula) throws AgregadoInexistenteExcecao {
		Objects.requireNonNull(matricula);
		return converter(matricula.toString()).flatMap(repositorioJpa::findByMatricula).map(this::paraAgregado)
				.orElseThrow(() -> new AgregadoInexistenteExcecao(
						"Não existe avaliação de curso para a matrícula %s".formatted(matricula)));
	}

	@Override
	public int somarNotasDoCurso(CursoIdentificador curso) {
		Objects.requireNonNull(curso);
		return converter(curso.toString()).map(repositorioJpa::somarNotasDoCurso).orElse(0L).intValue();
	}

	@Override
	public int contarDoCurso(CursoIdentificador curso) {
		Objects.requireNonNull(curso);
		return converter(curso.toString()).map(repositorioJpa::contarDoCurso).orElse(0L).intValue();
	}
}
