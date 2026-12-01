package cesar.edu.cesaredu.infraestrutura.cesaredu.dashboard;

import java.time.Instant;
import java.util.Objects;

import org.jspecify.annotations.Nullable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "DGC_DASHBOARD_CONFIGURACAO", uniqueConstraints = @UniqueConstraint(columnNames = {
		"DGC_GESTOR", "DGC_NOME" }))
public class DashboardConfiguracaoJpa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "DGC_ID")
	private @Nullable Long identificador;

	@Column(name = "DGC_GESTOR", nullable = false)
	private Long gestor = 0L;

	@Column(name = "DGC_NOME", nullable = false, length = 60)
	private String nome = "";

	@Column(name = "DGC_TRILHA", nullable = false)
	private String trilha = "";

	@Column(name = "DGC_CURSO", nullable = false)
	private String curso = "";

	@Column(name = "DGC_PERIODO", nullable = false, length = 10)
	private String periodo = "30";

	@Column(name = "DGC_STATUS", nullable = false, length = 20)
	private String status = "";

	@Column(name = "DGC_LAYOUT", nullable = false, columnDefinition = "text")
	private String layout = "{}";

	@Column(name = "DGC_META_HORAS_MENSAIS", nullable = false)
	private int metaHorasMensais;

	@Column(name = "DGC_ATUALIZADO_EM", nullable = false)
	private Instant atualizadoEm = Instant.now();

	protected DashboardConfiguracaoJpa() {
	}

	public DashboardConfiguracaoJpa(@Nullable Long identificador, Long gestor, String nome, String trilha,
			String curso, String periodo, String status, String layout, int metaHorasMensais, Instant atualizadoEm) {
		this.identificador = identificador;
		this.gestor = gestor;
		this.nome = nome;
		this.trilha = trilha;
		this.curso = curso;
		this.periodo = periodo;
		this.status = status;
		this.layout = layout;
		this.metaHorasMensais = metaHorasMensais;
		this.atualizadoEm = atualizadoEm;
	}

	public Long getIdentificador() {
		return Objects.requireNonNull(identificador);
	}

	public Long getGestor() {
		return gestor;
	}

	public String getNome() {
		return nome;
	}

	public String getTrilha() {
		return trilha;
	}

	public String getCurso() {
		return curso;
	}

	public String getPeriodo() {
		return periodo;
	}

	public String getStatus() {
		return status;
	}

	public String getLayout() {
		return layout;
	}

	public int getMetaHorasMensais() {
		return metaHorasMensais;
	}

	public Instant getAtualizadoEm() {
		return atualizadoEm;
	}
}
