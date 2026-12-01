package cesar.edu.cesaredu.infraestrutura.cesaredu.integracao;

import java.time.Instant;
import java.util.Objects;

import org.jspecify.annotations.Nullable;
import cesar.edu.cesaredu.dominio.cesaredu.avaliacaocurso.AvaliacaoCurso;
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

/** Avaliação do curso (AMANDA-F3). A matrícula é única, o que garante uma avaliação por aluno e curso (RN2). */
@Entity
@Table(name = "AVC_AVALIACAO_CURSO", uniqueConstraints = @UniqueConstraint(columnNames = { "MTC_ID" }))
public class AvaliacaoCursoJpa implements IAgregadoJpa<AvaliacaoCurso> {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "AVC_ID") private @Nullable Long identificador;
	@Column(name = "MTC_ID", nullable = false) private Long matricula;
	@ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "MTC_ID", insertable = false, updatable = false)
	private @Nullable MatriculaCursoJpa matriculaRelacionamento;
	@Column(name = "AVC_NOTA", nullable = false) private int nota;
	@Column(name = "AVC_COMENTARIO", length = 1000) private @Nullable String comentario;
	@Column(name = "AVC_ATUALIZADO_EM") private @Nullable Instant atualizadoEm = Instant.now();
	protected AvaliacaoCursoJpa() { }
	public AvaliacaoCursoJpa(@Nullable Long identificador, Long matricula, int nota, @Nullable String comentario) {
		this.identificador = identificador;
		this.matricula = Objects.requireNonNull(matricula);
		this.nota = nota;
		this.comentario = comentario;
		this.atualizadoEm = Instant.now();
	}
	public Long getIdentificador() { return Objects.requireNonNull(identificador); }
	public Long getMatricula() { return matricula; }
	public int getNota() { return nota; }
	public @Nullable String getComentario() { return comentario; }
	public @Nullable Instant getAtualizadoEm() { return atualizadoEm; }
}
