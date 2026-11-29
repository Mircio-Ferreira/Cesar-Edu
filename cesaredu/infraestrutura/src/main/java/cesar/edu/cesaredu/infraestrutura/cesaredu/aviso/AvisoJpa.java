package cesar.edu.cesaredu.infraestrutura.cesaredu.aviso;

import java.time.Instant;
import java.util.Objects;

import org.jspecify.annotations.Nullable;

import cesar.edu.cesaredu.dominio.cesaredu.aviso.Aviso;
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
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "AVI_AVISO")
public class AvisoJpa implements IAgregadoJpa<Aviso> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "AVI_ID", updatable = false)
	private @Nullable Long identificador;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "TDA_ID", nullable = false)
	private @Nullable TrilhaDeAprendizagemJpa trilha;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "USU_ID", nullable = false)
	private @Nullable UsuarioJpa gestor;

	@Column(name = "AVI_CONTEUDO")
	@NotNull
	@Size(max = Aviso.TAMANHO_CONTEUDO)
	private String conteudo = "";

	@Column(name = "AVI_INSTANTE")
	@NotNull
	private Instant instante = Instant.EPOCH;

	// Nulo enquanto o aviso nunca foi editado.
	@Column(name = "AVI_ATUALIZADO_EM")
	private @Nullable Instant atualizadoEm;

	protected AvisoJpa() {
	}

	public AvisoJpa(@Nullable Long identificador, TrilhaDeAprendizagemJpa trilha, UsuarioJpa gestor, String conteudo,
			Instant instante, @Nullable Instant atualizadoEm) {
		this.identificador = identificador;
		this.trilha = Objects.requireNonNull(trilha);
		this.gestor = Objects.requireNonNull(gestor);
		this.conteudo = Objects.requireNonNull(conteudo);
		this.instante = Objects.requireNonNull(instante);
		this.atualizadoEm = atualizadoEm;
	}

	public Long getIdentificador() {
		return Objects.requireNonNull(identificador);
	}

	public TrilhaDeAprendizagemJpa getTrilha() {
		return Objects.requireNonNull(trilha);
	}

	public UsuarioJpa getGestor() {
		return Objects.requireNonNull(gestor);
	}

	public String getConteudo() {
		return conteudo;
	}

	public Instant getInstante() {
		return instante;
	}

	public @Nullable Instant getAtualizadoEm() {
		return atualizadoEm;
	}
}
