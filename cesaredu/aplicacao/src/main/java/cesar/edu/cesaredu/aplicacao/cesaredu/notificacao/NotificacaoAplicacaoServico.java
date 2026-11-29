package cesar.edu.cesaredu.aplicacao.cesaredu.notificacao;

import java.util.List;
import java.util.Objects;

import cesar.edu.cesaredu.dominio.cesaredu.notificacao.spi.INotificacaoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/** Consulta, sem alterar nada, as notificações do usuário autenticado, da mais recente para a mais antiga. */
public final class NotificacaoAplicacaoServico {
	private final ISegurancaServico segurancaServico;
	private final INotificacaoRepositorio repositorio;

	public NotificacaoAplicacaoServico(ISegurancaServico segurancaServico, INotificacaoRepositorio repositorio) {
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
		this.repositorio = Objects.requireNonNull(repositorio);
	}

	public List<NotificacaoProjecao> minhas() {
		var destinatario = new UsuarioIdentificador(segurancaServico.getUsuario());
		return repositorio.listarPorDestinatario(destinatario).stream().map(NotificacaoProjecao::new).toList();
	}
}
