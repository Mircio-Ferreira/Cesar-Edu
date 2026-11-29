package cesar.edu.cesaredu.infraestrutura.cesaredu.professor;

import java.util.Objects;

import org.jspecify.annotations.Nullable;

import cesar.edu.cesaredu.dominio.cesaredu.professor.Professor;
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
@Table(name = "VPT_VINCULO_PROFESSOR_TRILHA")
public class ProfessorJpa implements IAgregadoJpa<Professor> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "VPT_ID", updatable = false)
	private @Nullable Long identificador;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "USU_ID", nullable = false, unique = true)
	private @Nullable UsuarioJpa usuario;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "TDA_ID", nullable = false)
	private @Nullable TrilhaDeAprendizagemJpa trilha;

	protected ProfessorJpa() {
	}

	ProfessorJpa(@Nullable Long identificador, UsuarioJpa usuario, TrilhaDeAprendizagemJpa trilha) {
		this.identificador = identificador;
		this.usuario = Objects.requireNonNull(usuario);
		this.trilha = Objects.requireNonNull(trilha);
	}

	public Long getIdentificador() {
		return Objects.requireNonNull(identificador);
	}

	public UsuarioJpa getUsuario() {
		return Objects.requireNonNull(usuario);
	}

	public TrilhaDeAprendizagemJpa getTrilha() {
		return Objects.requireNonNull(trilha);
	}
}
