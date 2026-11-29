package cesar.edu.cesaredu.ui.backend.cesaredu.notificacao;

import java.util.List;
import java.util.Objects;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cesar.edu.cesaredu.aplicacao.cesaredu.notificacao.NotificacaoAplicacaoServico;
import cesar.edu.cesaredu.aplicacao.cesaredu.notificacao.NotificacaoProjecao;
import dev.sauloaraujo.d5.framework.ui.Backend;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping(Backend.PREFIXO + "cesaredu/notificacao")
@Tag(name = "Notificações", description = """
		Avisos do sistema para o usuário autenticado. Ao registrar uma solicitação de acesso a uma trilha, o gestor \
		responsável por ela recebe uma notificação (AMANDA-F1 RN3).""")
@ApiResponse(responseCode = "401", description = "Usuário não autenticado.")
public class NotificacaoControlador {
	private final NotificacaoAplicacaoServico servico;

	public NotificacaoControlador(NotificacaoAplicacaoServico servico) {
		this.servico = Objects.requireNonNull(servico);
	}

	@GetMapping("minhas")
	@Operation(summary = "Minhas notificações", description = """
			Lista as notificações do usuário autenticado, da mais recente para a mais antiga. Cada usuário vê \
			somente as próprias.""")
	@ApiResponse(responseCode = "200", description = "Notificações encontradas.")
	public List<NotificacaoProjecao> minhas() {
		return servico.minhas();
	}
}
