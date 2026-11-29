package cesar.edu.cesaredu.infraestrutura.cesaredu.integracao;

import java.time.LocalDate;
import java.util.Objects;

import org.jspecify.annotations.Nullable;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.ProgressoAula;
import cesar.edu.cesaredu.infraestrutura.cesaredu.aula.AulaJpa;
import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "PRA_PROGRESSO_AULA", uniqueConstraints = @UniqueConstraint(columnNames = { "MTC_ID", "AUL_ID" }))
public class ProgressoAulaJpa implements IAgregadoJpa<ProgressoAula> {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "PRA_ID") private @Nullable Long identificador;
	@Column(name = "MTC_ID", nullable = false) private Long matricula;
	@Column(name = "AUL_ID", nullable = false) private Long aula;
	@ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "MTC_ID", insertable = false, updatable = false)
	private @Nullable MatriculaCursoJpa matriculaRelacionamento;
	@ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "AUL_ID", insertable = false, updatable = false)
	private @Nullable AulaJpa aulaRelacionamento;
	@Column(name = "PRA_CONCLUIDA", nullable = false) private boolean concluida;
	@Column(name = "PRA_DATA_CONCLUSAO") private @Nullable LocalDate dataConclusao;
	protected ProgressoAulaJpa() { }
	public ProgressoAulaJpa(@Nullable Long identificador, Long matricula, Long aula, boolean concluida,
			@Nullable LocalDate dataConclusao) {
		this.identificador = identificador;
		this.matricula = Objects.requireNonNull(matricula);
		this.aula = Objects.requireNonNull(aula);
		this.concluida = concluida;
		this.dataConclusao = dataConclusao;
	}
	public Long getIdentificador() { return Objects.requireNonNull(identificador); }
	public Long getMatricula() { return matricula; }
	public Long getAula() { return aula; }
	public boolean isConcluida() { return concluida; }
	public @Nullable LocalDate getDataConclusao() { return dataConclusao; }
}
