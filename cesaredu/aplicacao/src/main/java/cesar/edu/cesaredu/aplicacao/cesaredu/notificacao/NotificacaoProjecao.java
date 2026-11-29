package cesar.edu.cesaredu.aplicacao.cesaredu.notificacao;

import java.time.Instant;
import java.util.Objects;

import cesar.edu.cesaredu.dominio.cesaredu.notificacao.Notificacao;
import cesar.edu.cesaredu.dominio.cesaredu.notificacao.NotificacaoIdentificador;

/** Notificação como a tela a mostra: texto, quando foi emitida e se já foi lida. */
public final class NotificacaoProjecao {
	private final NotificacaoIdentificador identificador;
	private final String mensagem;
	private final Instant instante;
	private final boolean lida;

	public NotificacaoProjecao(Notificacao notificacao) {
		Objects.requireNonNull(notificacao);
		this.identificador = notificacao.getIdentificador().orElseThrow();
		this.mensagem = notificacao.getMensagem();
		this.instante = notificacao.getInstante();
		this.lida = notificacao.isLida();
	}

	public NotificacaoIdentificador getIdentificador() {
		return identificador;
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
