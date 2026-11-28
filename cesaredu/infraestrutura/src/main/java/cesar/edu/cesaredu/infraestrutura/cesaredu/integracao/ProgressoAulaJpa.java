package cesar.edu.cesaredu.infraestrutura.cesaredu.integracao;

import org.jspecify.annotations.Nullable;
import cesar.edu.cesaredu.infraestrutura.cesaredu.aula.AulaJpa;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "PRA_PROGRESSO_AULA")
public class ProgressoAulaJpa {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "PRA_ID") private Long identificador;
	@Column(name = "MTC_ID", nullable = false) private Long matricula;
	@Column(name = "AUL_ID", nullable = false) private Long aula;
	@ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "MTC_ID", insertable = false, updatable = false)
	private @Nullable MatriculaCursoJpa matriculaRelacionamento;
	@ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "AUL_ID", insertable = false, updatable = false)
	private @Nullable AulaJpa aulaRelacionamento;
	@Column(name = "PRA_CONCLUIDA", nullable = false) private boolean concluida;
	protected ProgressoAulaJpa() { }
	public Long getIdentificador() { return identificador; }
	public Long getMatricula() { return matricula; }
	public Long getAula() { return aula; }
	public boolean isConcluida() { return concluida; }
}
