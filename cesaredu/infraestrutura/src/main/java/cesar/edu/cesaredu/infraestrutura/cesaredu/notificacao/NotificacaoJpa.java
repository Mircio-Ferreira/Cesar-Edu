package cesar.edu.cesaredu.infraestrutura.cesaredu.notificacao;

import java.time.Instant;
import java.util.Objects;

import org.jspecify.annotations.Nullable;

import cesar.edu.cesaredu.dominio.cesaredu.notificacao.Notificacao;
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
@Table(name = "NOT_NOTIFICACAO")
public class NotificacaoJpa implements IAgregadoJpa<Notificacao> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "NOT_ID", updatable = false)
	private @Nullable Long identificador;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "USU_ID", nullable = false)
	private @Nullable UsuarioJpa destinatario;

	@Column(name = "NOT_MENSAGEM")
	@NotNull
	@Size(max = Notificacao.TAMANHO_MENSAGEM)
	private String mensagem = "";

	@Column(name = "NOT_INSTANTE")
	@NotNull
	private Instant instante = Instant.EPOCH;

	@Column(name = "NOT_LIDA")
	private boolean lida;

	protected NotificacaoJpa() {
	}

	public NotificacaoJpa(@Nullable Long identificador, UsuarioJpa destinatario, String mensagem, Instant instante,
			boolean lida) {
		this.identificador = identificador;
		this.destinatario = Objects.requireNonNull(destinatario);
		this.mensagem = Objects.requireNonNull(mensagem);
		this.instante = Objects.requireNonNull(instante);
		this.lida = lida;
	}

	public Long getIdentificador() {
		return Objects.requireNonNull(identificador);
	}

	public UsuarioJpa getDestinatario() {
		return Objects.requireNonNull(destinatario);
	}

	public String getMensagem() {
		return mensagem;
	}

	public Instant getInstante() {
		return instante;
	}

	public boolean isLida() {
		return lida;
	}
}
