package cesar.edu.cesaredu.infraestrutura.cesaredu.integracao;

import java.time.Instant;
import java.util.Objects;

import org.jspecify.annotations.Nullable;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCurso;
import cesar.edu.cesaredu.infraestrutura.cesaredu.curso.CursoJpa;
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
@Table(name = "MTC_MATRICULA_CURSO", uniqueConstraints = @UniqueConstraint(columnNames = { "CUR_ID", "MTC_SERVIDOR" }))
public class MatriculaCursoJpa implements IAgregadoJpa<MatriculaCurso> {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "MTC_ID") private @Nullable Long identificador;
	@Column(name = "CUR_ID", nullable = false) private Long curso;
	@ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "CUR_ID", insertable = false, updatable = false)
	private @Nullable CursoJpa cursoRelacionamento;
	@Column(name = "MTC_SERVIDOR", nullable = false, length = 100) private String servidor = "";
	@Column(name = "MTC_SITUACAO", nullable = false, length = 20) private String situacao = "ATIVA";
	// O valor padrão no banco mantém válidos os INSERTs que não conhecem a coluna (AMANDA-F2 RN2).
	@Column(name = "MTC_PERCENTUAL_CONCLUSAO", nullable = false, columnDefinition = "integer default 0") private int percentualConclusao;
	@Column(name = "MTC_DATA_MATRICULA", nullable = false, columnDefinition = "timestamp default current_timestamp")
	private Instant dataMatricula = Instant.now();
	protected MatriculaCursoJpa() { }
	public MatriculaCursoJpa(@Nullable Long identificador, Long curso, String servidor, String situacao, int percentualConclusao) {
		this(identificador, curso, servidor, situacao, percentualConclusao, Instant.now());
	}
	public MatriculaCursoJpa(@Nullable Long identificador, Long curso, String servidor, String situacao,
			int percentualConclusao, Instant dataMatricula) {
		this.identificador = identificador;
		this.curso = Objects.requireNonNull(curso);
		this.servidor = Objects.requireNonNull(servidor);
		this.situacao = Objects.requireNonNull(situacao);
		this.percentualConclusao = percentualConclusao;
		this.dataMatricula = Objects.requireNonNull(dataMatricula);
	}
	public Long getIdentificador() { return Objects.requireNonNull(identificador); }
	public Long getCurso() { return curso; }
	public String getServidor() { return servidor; }
	public String getSituacao() { return situacao; }
	public int getPercentualConclusao() { return percentualConclusao; }
	public Instant getDataMatricula() { return dataMatricula; }
}
