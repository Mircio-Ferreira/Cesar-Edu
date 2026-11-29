package cesar.edu.cesaredu.infraestrutura.cesaredu.resumoavaliacaocurso;

import java.util.Objects;
import java.util.Optional;

import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.resumoavaliacaocurso.ResumoAvaliacaoCurso;
import cesar.edu.cesaredu.dominio.cesaredu.resumoavaliacaocurso.ResumoAvaliacaoCursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.resumoavaliacaocurso.spi.IResumoAvaliacaoCursoRepositorio;
import cesar.edu.cesaredu.infraestrutura.cesaredu.integracao.ResumoAvaliacaoCursoJpa;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public final class ResumoAvaliacaoCursoRepositorio extends
		AgregadoRepositorioAbstrato<ResumoAvaliacaoCursoIdentificador, ResumoAvaliacaoCurso, Long, ResumoAvaliacaoCursoJpa>
		implements IResumoAvaliacaoCursoRepositorio {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe resumo de avaliação de curso com o identificador %s";
	public static final String CURSO_SEM_RESUMO_MODELO = "Não existe resumo de avaliação para o curso %s";

	private final ResumoAvaliacaoCursoJpaRepositorio repositorioJpa;

	public ResumoAvaliacaoCursoRepositorio(ResumoAvaliacaoCursoJpaRepositorio repositorioJpa) {
		super(repositorioJpa, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected ResumoAvaliacaoCursoJpa paraJpa(ResumoAvaliacaoCurso agregado) {
		Objects.requireNonNull(agregado);
		var identificador = agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		return new ResumoAvaliacaoCursoJpa(identificador, Long.valueOf(agregado.getCurso().toString()),
				agregado.getMedia(), agregado.getTotal());
	}

	@Override
	protected ResumoAvaliacaoCurso paraAgregado(ResumoAvaliacaoCursoJpa agregadoJpa) {
		Objects.requireNonNull(agregadoJpa);
		return new ResumoAvaliacaoCurso(
				Optional.of(new ResumoAvaliacaoCursoIdentificador(agregadoJpa.getIdentificador().toString())),
				new CursoIdentificador(agregadoJpa.getCurso().toString()), agregadoJpa.getMedia(),
				agregadoJpa.getTotal());
	}

	@Override
	protected Long paraIdentificadorJpa(ResumoAvaliacaoCursoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).orElseThrow(
				() -> new AgregadoInexistenteExcecao(IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	private static Optional<Long> converter(String valor) {
		try {
			return Optional.of(Long.valueOf(valor));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	public boolean existePorIdentificador(ResumoAvaliacaoCursoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).isPresent() && super.existePorIdentificador(identificador);
	}

	@Override
	public boolean existePorCurso(CursoIdentificador curso) {
		Objects.requireNonNull(curso);
		return converter(curso.toString()).map(repositorioJpa::existsByCurso).orElse(false);
	}

	@Override
	public ResumoAvaliacaoCurso buscarPorCurso(CursoIdentificador curso) throws AgregadoInexistenteExcecao {
		Objects.requireNonNull(curso);
		return converter(curso.toString()).flatMap(repositorioJpa::findByCurso).map(this::paraAgregado)
				.orElseThrow(() -> new AgregadoInexistenteExcecao(CURSO_SEM_RESUMO_MODELO.formatted(curso)));
	}
}
