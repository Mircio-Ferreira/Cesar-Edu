package cesar.edu.cesaredu.dominio.cesaredu.progressoaula;

import java.time.LocalDate;
import java.util.Objects;

import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCursoIdentificador;

/** Evento do Observer publicado por ProgressoAulaServico.concluirAula depois de gravar o progresso. */
public record AulaConcluida(MatriculaCursoIdentificador matricula, AulaIdentificador aula, LocalDate data) {
	public AulaConcluida {
		Objects.requireNonNull(matricula);
		Objects.requireNonNull(aula);
		Objects.requireNonNull(data);
	}
}
