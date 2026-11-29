package cesar.edu.cesaredu.dominio.cesaredu.notificacao.spi;

import java.util.List;

import cesar.edu.cesaredu.dominio.cesaredu.notificacao.Notificacao;
import cesar.edu.cesaredu.dominio.cesaredu.notificacao.NotificacaoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface INotificacaoRepositorio extends IAgregadoRepositorio<NotificacaoIdentificador, Notificacao> {
	/** Notificações do destinatário, da mais recente para a mais antiga. */
	List<Notificacao> listarPorDestinatario(UsuarioIdentificador destinatario);
}
