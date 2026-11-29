package cesar.edu.cesaredu.dominio.cesaredu.notificacao;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/** Aviso para um usuário, como a notificação ao gestor de que há uma nova solicitação de acesso (AMANDA-F1 RN3). */
public final class Notificacao implements IAgregado<NotificacaoIdentificador> {
	public static final int TAMANHO_MENSAGEM = 500;

	private final Optional<NotificacaoIdentificador> identificador;
	private final UsuarioIdentificador destinatario;
	private final String mensagem;
	private final Instant instante;
	private final boolean lida;

	public Notificacao(Optional<NotificacaoIdentificador> identificador, UsuarioIdentificador destinatario,
			String mensagem, Instant instante, boolean lida) {
		this.identificador = Objects.requireNonNull(identificador);
		this.destinatario = Objects.requireNonNull(destinatario);
		Validate.notBlank(mensagem, "Mensagem da notificação em branco");
		Validate.isTrue(mensagem.length() <= TAMANHO_MENSAGEM,
				"A mensagem da notificação deve possuir no máximo %d caracteres", TAMANHO_MENSAGEM);
		this.mensagem = mensagem.trim();
		this.instante = Objects.requireNonNull(instante);
		this.lida = lida;
	}

	/** Notificação nova: ainda não lida. */
	public static Notificacao nova(UsuarioIdentificador destinatario, String mensagem, Instant instante) {
		return new Notificacao(Optional.empty(), destinatario, mensagem, instante, false);
	}

	@Override
	public Optional<NotificacaoIdentificador> getIdentificador() {
		return identificador;
	}

	public UsuarioIdentificador getDestinatario() {
		return destinatario;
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

	public Notificacao marcarComoLida() {
		return new Notificacao(identificador, destinatario, mensagem, instante, true);
	}
}
