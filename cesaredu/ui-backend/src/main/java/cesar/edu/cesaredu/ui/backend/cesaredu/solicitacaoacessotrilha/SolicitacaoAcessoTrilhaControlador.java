package cesar.edu.cesaredu.ui.backend.cesaredu.solicitacaoacessotrilha;

import java.util.List;
import java.util.Objects;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cesar.edu.cesaredu.aplicacao.cesaredu.solicitacaoacessotrilha.SolicitacaoAcessoTrilhaAplicacaoServico;
import cesar.edu.cesaredu.aplicacao.cesaredu.solicitacaoacessotrilha.SolicitacaoAcessoTrilhaPendenteProjecao;
import cesar.edu.cesaredu.aplicacao.cesaredu.solicitacaoacessotrilha.SolicitacaoAcessoTrilhaProjecao;
import dev.sauloaraujo.d5.framework.ui.Backend;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping(Backend.PREFIXO + "cesaredu/solicitacao-acesso-trilha")
@Tag(name = "Solicitações de acesso a trilhas", description = """
		Pedidos de servidores para acesso interdisciplinar a trilhas e homologação pelo gestor responsável.""")
@ApiResponses({
		@ApiResponse(responseCode = "401", description = "Usuário não autenticado."),
		@ApiResponse(responseCode = "403", description = "A operação não é permitida para o perfil ou gestor atual.") })
public class SolicitacaoAcessoTrilhaControlador {
	private final SolicitacaoAcessoTrilhaAplicacaoServico servicoAplicacao;

	public SolicitacaoAcessoTrilhaControlador(SolicitacaoAcessoTrilhaAplicacaoServico servicoAplicacao) {
		this.servicoAplicacao = Objects.requireNonNull(servicoAplicacao);
	}

	@PostMapping("solicitar")
	@Transactional
	@Operation(summary = "Solicita acesso a outra trilha", description = """
			Cria uma solicitação pendente para a trilha indicada. Somente servidor ativo pode solicitar. Não é \
			permitido repetir uma solicitação pendente ou solicitar trilha em que já exista matrícula ativa.""")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Solicitação registrada."),
			@ApiResponse(responseCode = "409", description = "Já existe solicitação pendente ou matrícula ativa."),
			@ApiResponse(responseCode = "422", description = "Dados da solicitação inválidos.") })
	public SolicitacaoAcessoTrilhaProjecao solicitar(@Valid @RequestBody SolicitarRequisicao requisicao) {
		return servicoAplicacao.solicitar(requisicao.trilha(), requisicao.justificativa());
	}

	@GetMapping("pendentes")
	@Operation(summary = "Lista solicitações pendentes do gestor", description = """
			Retorna somente as solicitações pendentes destinadas às trilhas sob responsabilidade do gestor autenticado.""")
	@ApiResponse(responseCode = "200", description = "Fila de solicitações pendentes.")
	public List<SolicitacaoAcessoTrilhaPendenteProjecao> buscarPendentes() {
		return servicoAplicacao.buscarPendentes();
	}

	@PostMapping("{identificador}/aprovar")
	@Transactional
	@Operation(summary = "Aprova solicitação e cria matrícula", description = """
			Aprova uma solicitação pendente da trilha do gestor autenticado e cria uma matrícula ativa para o servidor. \
			A decisão e a matrícula são persistidas na mesma transação e não podem ser refeitas.""")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Solicitação aprovada e matrícula ativa criada."),
			@ApiResponse(responseCode = "422", description = "Solicitação já decidida ou matrícula ativa já existente.") })
	public void aprovar(@PathVariable String identificador) {
		servicoAplicacao.aprovar(identificador);
	}

	@PostMapping("{identificador}/rejeitar")
	@Transactional
	@Operation(summary = "Rejeita solicitação com parecer", description = """
			Rejeita uma solicitação pendente da trilha do gestor autenticado. O parecer é obrigatório e deve conter \
			no mínimo 10 caracteres; decisões não podem ser refeitas.""")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Solicitação rejeitada."),
			@ApiResponse(responseCode = "422", description = "Parecer inválido ou solicitação já decidida.") })
	public void rejeitar(@PathVariable String identificador, @Valid @RequestBody RejeitarRequisicao requisicao) {
		servicoAplicacao.rejeitar(identificador, requisicao.parecer());
	}

	public record SolicitarRequisicao(@NotBlank String trilha, @NotBlank String justificativa) {
	}

	public record RejeitarRequisicao(@NotBlank String parecer) {
	}
}
