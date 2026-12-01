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

@Entity
@Table(name = "DGL_DASHBOARD_LOG_CONSULTA")
public class DashboardLogConsultaJpa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "DGL_ID")
	private @Nullable Long identificador;

	@Column(name = "DGL_GESTOR", nullable = false)
	private Long gestor = 0L;

	@Column(name = "DGL_PARAMETROS", nullable = false, columnDefinition = "text")
	private String parametros = "{}";

	@Column(name = "DGL_INSTANTE", nullable = false)
	private Instant instante = Instant.now();

	@Column(name = "DGL_TEMPO_RESPOSTA_MS", nullable = false)
	private long tempoRespostaMilissegundos;

	protected DashboardLogConsultaJpa() {
	}

	public DashboardLogConsultaJpa(Long gestor, String parametros, Instant instante,
			long tempoRespostaMilissegundos) {
		this.gestor = gestor;
		this.parametros = parametros;
		this.instante = instante;
		this.tempoRespostaMilissegundos = tempoRespostaMilissegundos;
	}

	public Long getIdentificador() {
		return Objects.requireNonNull(identificador);
	}

	public Long getGestor() {
		return gestor;
	}

	public String getParametros() {
		return parametros;
	}

	public Instant getInstante() {
		return instante;
	}

	public long getTempoRespostaMilissegundos() {
		return tempoRespostaMilissegundos;
	}
}
