package cesar.edu.cesaredu.dominio.cesaredu.notificacao;

import java.util.Objects;

import org.apache.commons.lang3.StringUtils;

import cesar.edu.cesaredu.dominio.cesaredu.evento.IObservador;
import cesar.edu.cesaredu.dominio.cesaredu.notificacao.spi.INotificacaoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.spi.ITrilhaDeAprendizagemRepositorio;

/**
 * Observador de SolicitacaoRegistrada: grava uma notificação para o gestor responsável pela trilha solicitada
 * (AMANDA-F1 RN3).
 */
public final class NotificadorDeGestor implements IObservador<SolicitacaoRegistrada> {
	public static final String MENSAGEM_MODELO = "O servidor %s solicitou acesso à trilha %s.";

	private final ITrilhaDeAprendizagemRepositorio trilhaRepositorio;
	private final INotificacaoRepositorio notificacaoRepositorio;

	public NotificadorDeGestor(ITrilhaDeAprendizagemRepositorio trilhaRepositorio,
			INotificacaoRepositorio notificacaoRepositorio) {
		this.trilhaRepositorio = Objects.requireNonNull(trilhaRepositorio);
		this.notificacaoRepositorio = Objects.requireNonNull(notificacaoRepositorio);
	}

	@Override
	public Class<SolicitacaoRegistrada> getTipoEvento() {
		return SolicitacaoRegistrada.class;
	}

	@Override
	public void notificar(SolicitacaoRegistrada evento) {
		Objects.requireNonNull(evento);
		var trilha = trilhaRepositorio.buscarPorIdentificador(evento.trilha());
		var mensagem = StringUtils.abbreviate(
				MENSAGEM_MODELO.formatted(evento.servidor(), trilha.getNome()), Notificacao.TAMANHO_MENSAGEM);
		notificacaoRepositorio.incluir(Notificacao.nova(trilha.getGestor(), mensagem, evento.instante()));
	}
}
