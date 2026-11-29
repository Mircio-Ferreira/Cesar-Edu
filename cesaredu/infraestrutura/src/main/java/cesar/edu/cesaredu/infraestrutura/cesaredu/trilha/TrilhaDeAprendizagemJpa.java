package cesar.edu.cesaredu.infraestrutura.cesaredu.trilha;

import java.util.Objects;

import org.jspecify.annotations.Nullable;

import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagem;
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
@Table(name = "TDA_TRILHA_APRENDIZAGEM")
public class TrilhaDeAprendizagemJpa implements IAgregadoJpa<TrilhaDeAprendizagem> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "TDA_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "TDA_NOME", nullable = false, length = 150)
	private String nome = "";

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "USU_ID", nullable = false)
	private @Nullable UsuarioJpa gestor;

	protected TrilhaDeAprendizagemJpa() {
	}

	TrilhaDeAprendizagemJpa(@Nullable Long identificador, String nome, UsuarioJpa gestor) {
		this.identificador = identificador;
		this.nome = nome;
		this.gestor = Objects.requireNonNull(gestor);
	}

	public Long getIdentificador() {
		return Objects.requireNonNull(identificador);
	}

	public String getNome() {
		return nome;
	}

	public UsuarioJpa getGestor() {
		return Objects.requireNonNull(gestor);
	}
}
