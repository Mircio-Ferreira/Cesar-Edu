package cesar.edu.cesaredu.infraestrutura.cesaredu.logestudo;

import java.time.LocalDate;
import java.util.Objects;

import org.jspecify.annotations.Nullable;

import cesar.edu.cesaredu.dominio.cesaredu.logestudo.LogEstudo;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "LES_LOG_ESTUDO", uniqueConstraints = @UniqueConstraint(columnNames = { "LES_SERVIDOR", "LES_DATA" }))
public class LogEstudoJpa implements IAgregadoJpa<LogEstudo> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "LES_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "LES_SERVIDOR")
	@NotNull
	@Size(max = UsuarioIdentificador.TAMANHO)
	private String servidor;

	@Column(name = "LES_DATA")
	@NotNull
	private LocalDate data;

	protected LogEstudoJpa() {
	}

	public LogEstudoJpa(@Nullable Long identificador, String servidor, LocalDate data) {
		this.identificador = identificador;
		this.servidor = Objects.requireNonNull(servidor);
		this.data = Objects.requireNonNull(data);
	}

	public Long getIdentificador() {
		return Objects.requireNonNull(identificador);
	}

	public String getServidor() {
		return servidor;
	}

	public LocalDate getData() {
		return data;
	}
}
