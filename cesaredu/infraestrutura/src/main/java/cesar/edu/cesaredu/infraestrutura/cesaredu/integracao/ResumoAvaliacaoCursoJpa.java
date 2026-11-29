package cesar.edu.cesaredu.infraestrutura.cesaredu.integracao;

import java.util.Objects;

import org.jspecify.annotations.Nullable;
import cesar.edu.cesaredu.dominio.cesaredu.resumoavaliacaocurso.ResumoAvaliacaoCurso;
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

/** Média e total das avaliações de um curso (AMANDA-F3 RN3): uma linha por curso. */
@Entity
@Table(name = "RAC_RESUMO_AVALIACAO_CURSO", uniqueConstraints = @UniqueConstraint(columnNames = { "CUR_ID" }))
public class ResumoAvaliacaoCursoJpa implements IAgregadoJpa<ResumoAvaliacaoCurso> {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "RAC_ID") private @Nullable Long identificador;
	@Column(name = "CUR_ID", nullable = false) private Long curso;
	@ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "CUR_ID", insertable = false, updatable = false)
	private @Nullable CursoJpa cursoRelacionamento;
	@Column(name = "RAC_MEDIA", nullable = false) private double media;
	@Column(name = "RAC_TOTAL", nullable = false) private int total;
	protected ResumoAvaliacaoCursoJpa() { }
	public ResumoAvaliacaoCursoJpa(@Nullable Long identificador, Long curso, double media, int total) {
		this.identificador = identificador;
		this.curso = Objects.requireNonNull(curso);
		this.media = media;
		this.total = total;
	}
	public Long getIdentificador() { return Objects.requireNonNull(identificador); }
	public Long getCurso() { return curso; }
	public double getMedia() { return media; }
	public int getTotal() { return total; }
}
