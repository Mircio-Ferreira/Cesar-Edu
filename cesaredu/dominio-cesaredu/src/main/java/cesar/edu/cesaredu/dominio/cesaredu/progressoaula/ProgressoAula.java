package cesar.edu.cesaredu.dominio.cesaredu.progressoaula;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCursoIdentificador;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/** Progresso de uma matrícula em uma aula (AMANDA-F2 RN2). */
public final class ProgressoAula implements IAgregado<ProgressoAulaIdentificador> {
	public static final String CONCLUSAO_INCONSISTENTE = "A aula concluída deve possuir data de conclusão, e só ela";

	private final Optional<ProgressoAulaIdentificador> identificador;
	private final MatriculaCursoIdentificador matricula;
	private final AulaIdentificador aula;
	private final boolean concluida;
	private final @Nullable LocalDate dataConclusao;

	public ProgressoAula(Optional<ProgressoAulaIdentificador> identificador, MatriculaCursoIdentificador matricula,
			AulaIdentificador aula, boolean concluida, @Nullable LocalDate dataConclusao) {
		this.identificador = Objects.requireNonNull(identificador);
		this.matricula = Objects.requireNonNull(matricula);
		this.aula = Objects.requireNonNull(aula);
		Validate.isTrue(concluida == (dataConclusao != null), CONCLUSAO_INCONSISTENTE);
		this.concluida = concluida;
		this.dataConclusao = dataConclusao;
	}

	public static ProgressoAula concluir(MatriculaCursoIdentificador matricula, AulaIdentificador aula,
			LocalDate data) {
		return new ProgressoAula(Optional.empty(), matricula, aula, true, Objects.requireNonNull(data));
	}

	@Override
	public Optional<ProgressoAulaIdentificador> getIdentificador() {
		return identificador;
	}

	public MatriculaCursoIdentificador getMatricula() {
		return matricula;
	}

	public AulaIdentificador getAula() {
		return aula;
	}

	public boolean isConcluida() {
		return concluida;
	}

	public Optional<LocalDate> getDataConclusao() {
		return Optional.ofNullable(dataConclusao);
	}
}
