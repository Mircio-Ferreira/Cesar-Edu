package cesar.edu.cesaredu.infraestrutura.cesaredu.matriculatrilha;

import java.util.Objects;

import org.jspecify.annotations.Nullable;

import cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha.MatriculaTrilha;
import cesar.edu.cesaredu.infraestrutura.cesaredu.trilha.TrilhaDeAprendizagemJpa;
import cesar.edu.cesaredu.infraestrutura.cesaredu.usuario.UsuarioJpa;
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

@Entity
@Table(name = "MTR_MATRICULA_TRILHA")
public class MatriculaTrilhaJpa implements IAgregadoJpa<MatriculaTrilha> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "MTR_ID", updatable = false)
	private @Nullable Long identificador;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "USU_ID", nullable = false)
	private @Nullable UsuarioJpa servidor;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "TDA_ID", nullable = false)
	private @Nullable TrilhaDeAprendizagemJpa trilha;

	@Column(name = "MTR_ATIVA", nullable = false)
	private boolean ativa;

	protected MatriculaTrilhaJpa() {
	}

	MatriculaTrilhaJpa(@Nullable Long identificador, UsuarioJpa servidor, TrilhaDeAprendizagemJpa trilha,
			boolean ativa) {
		this.identificador = identificador;
		this.servidor = Objects.requireNonNull(servidor);
		this.trilha = Objects.requireNonNull(trilha);
		this.ativa = ativa;
	}

	public Long getIdentificador() {
		return Objects.requireNonNull(identificador);
	}

	public UsuarioJpa getServidor() {
		return Objects.requireNonNull(servidor);
	}

	public TrilhaDeAprendizagemJpa getTrilha() {
		return Objects.requireNonNull(trilha);
	}

	public boolean isAtiva() {
		return ativa;
	}
}
