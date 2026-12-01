package cesar.edu.cesaredu.infraestrutura.cesaredu.matriculacurso;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCurso;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCursoServico;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.SituacaoMatricula;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.spi.IMatriculaCursoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import cesar.edu.cesaredu.infraestrutura.cesaredu.integracao.MatriculaCursoJpa;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public final class MatriculaCursoRepositorio
		extends AgregadoRepositorioAbstrato<MatriculaCursoIdentificador, MatriculaCurso, Long, MatriculaCursoJpa>
		implements IMatriculaCursoRepositorio {
	public static final String MATRICULA_INEXISTENTE_MODELO = "Não existe matrícula do servidor no curso %s";

	private final MatriculaCursoJpaRepositorio repositorioJpa;

	public MatriculaCursoRepositorio(MatriculaCursoJpaRepositorio repositorioJpa) {
		super(repositorioJpa, MatriculaCursoServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected MatriculaCursoJpa paraJpa(MatriculaCurso agregado) {
		Objects.requireNonNull(agregado);
		var identificador = agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		var dataMatricula = identificador == null ? Instant.now()
				: repositorioJpa.findById(identificador).map(MatriculaCursoJpa::getDataMatricula)
						.orElseGet(Instant::now);
		return new MatriculaCursoJpa(identificador, Long.valueOf(agregado.getCurso().toString()),
				agregado.getServidor().toString(), agregado.getSituacao().name(), agregado.getPercentualConclusao(),
				dataMatricula);
	}

	@Override
	protected MatriculaCurso paraAgregado(MatriculaCursoJpa agregadoJpa) {
		Objects.requireNonNull(agregadoJpa);
		return new MatriculaCurso(
				Optional.of(new MatriculaCursoIdentificador(agregadoJpa.getIdentificador().toString())),
				new UsuarioIdentificador(agregadoJpa.getServidor()),
				new CursoIdentificador(agregadoJpa.getCurso().toString()),
				SituacaoMatricula.valueOf(agregadoJpa.getSituacao()), agregadoJpa.getPercentualConclusao());
	}

	@Override
	protected Long paraIdentificadorJpa(MatriculaCursoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).orElseThrow(() -> new AgregadoInexistenteExcecao(
				MatriculaCursoServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	private static Optional<Long> converter(String valor) {
		try {
			return Optional.of(Long.valueOf(valor));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	public boolean existePorIdentificador(MatriculaCursoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).isPresent() && super.existePorIdentificador(identificador);
	}

	@Override
	public boolean existePorServidorECurso(UsuarioIdentificador servidor, CursoIdentificador curso) {
		Objects.requireNonNull(servidor);
		Objects.requireNonNull(curso);
		return converter(curso.toString())
				.map(identificador -> repositorioJpa.existsByCursoAndServidor(identificador, servidor.toString()))
				.orElse(false);
	}

	@Override
	public MatriculaCurso buscarPorServidorECurso(UsuarioIdentificador servidor, CursoIdentificador curso) {
		Objects.requireNonNull(servidor);
		Objects.requireNonNull(curso);
		return converter(curso.toString())
				.flatMap(identificador -> repositorioJpa.findByCursoAndServidor(identificador, servidor.toString()))
				.map(this::paraAgregado)
				.orElseThrow(() -> new AgregadoInexistenteExcecao(MATRICULA_INEXISTENTE_MODELO.formatted(curso)));
	}
}
