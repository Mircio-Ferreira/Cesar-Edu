package cesar.edu.cesaredu.infraestrutura.cesaredu.progressoaula;

import java.util.Objects;
import java.util.Optional;

import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.aula.SituacaoAula;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.ProgressoAula;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.ProgressoAulaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.ProgressoAulaServico;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.spi.IProgressoAulaRepositorio;
import cesar.edu.cesaredu.infraestrutura.cesaredu.integracao.ProgressoAulaJpa;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public final class ProgressoAulaRepositorio
		extends AgregadoRepositorioAbstrato<ProgressoAulaIdentificador, ProgressoAula, Long, ProgressoAulaJpa>
		implements IProgressoAulaRepositorio {
	private final ProgressoAulaJpaRepositorio repositorioJpa;

	public ProgressoAulaRepositorio(ProgressoAulaJpaRepositorio repositorioJpa) {
		super(repositorioJpa, ProgressoAulaServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected ProgressoAulaJpa paraJpa(ProgressoAula agregado) {
		Objects.requireNonNull(agregado);
		var identificador = agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		return new ProgressoAulaJpa(identificador, Long.valueOf(agregado.getMatricula().toString()),
				Long.valueOf(agregado.getAula().toString()), agregado.isConcluida(),
				agregado.getDataConclusao().orElse(null));
	}

	@Override
	protected ProgressoAula paraAgregado(ProgressoAulaJpa agregadoJpa) {
		Objects.requireNonNull(agregadoJpa);
		return new ProgressoAula(
				Optional.of(new ProgressoAulaIdentificador(agregadoJpa.getIdentificador().toString())),
				new MatriculaCursoIdentificador(agregadoJpa.getMatricula().toString()),
				new AulaIdentificador(agregadoJpa.getAula().toString()), agregadoJpa.isConcluida(),
				agregadoJpa.getDataConclusao());
	}

	@Override
	protected Long paraIdentificadorJpa(ProgressoAulaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).orElseThrow(() -> new AgregadoInexistenteExcecao(
				ProgressoAulaServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	private static Optional<Long> converter(String valor) {
		try {
			return Optional.of(Long.valueOf(valor));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	public boolean existePorIdentificador(ProgressoAulaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).isPresent() && super.existePorIdentificador(identificador);
	}

	@Override
	public boolean existeConcluida(MatriculaCursoIdentificador matricula, AulaIdentificador aula) {
		Objects.requireNonNull(matricula);
		Objects.requireNonNull(aula);
		var matriculaJpa = converter(matricula.toString());
		var aulaJpa = converter(aula.toString());
		return matriculaJpa.isPresent() && aulaJpa.isPresent()
				&& repositorioJpa.existeConcluida(matriculaJpa.get(), aulaJpa.get());
	}

	@Override
	public int contarConcluidas(MatriculaCursoIdentificador matricula) {
		Objects.requireNonNull(matricula);
		return converter(matricula.toString()).map(repositorioJpa::contarConcluidas).orElse(0L).intValue();
	}

	@Override
	public int contarAulasDoCurso(CursoIdentificador curso) {
		Objects.requireNonNull(curso);
		return converter(curso.toString()).map(c -> repositorioJpa.contarAulasDoCurso(c, SituacaoAula.ATIVA))
				.orElse(0L).intValue();
	}

	@Override
	public boolean aulaPertenceAoCurso(AulaIdentificador aula, CursoIdentificador curso) {
		Objects.requireNonNull(aula);
		Objects.requireNonNull(curso);
		var aulaJpa = converter(aula.toString());
		var cursoJpa = converter(curso.toString());
		return aulaJpa.isPresent() && cursoJpa.isPresent()
				&& repositorioJpa.aulaPertenceAoCurso(aulaJpa.get(), cursoJpa.get(), SituacaoAula.ATIVA);
	}
}
