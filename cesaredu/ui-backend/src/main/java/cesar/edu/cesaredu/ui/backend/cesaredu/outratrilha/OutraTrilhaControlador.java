package cesar.edu.cesaredu.ui.backend.cesaredu.outratrilha;

import java.util.List;
import java.util.Objects;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cesar.edu.cesaredu.aplicacao.cesaredu.outratrilha.OutraTrilhaAplicacaoServico;
import cesar.edu.cesaredu.aplicacao.cesaredu.outratrilha.OutraTrilhaProjecao;
import dev.sauloaraujo.d5.framework.ui.Backend;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping(Backend.PREFIXO + "cesaredu/outra-trilha")
@Tag(name = "Outras trilhas", description = """
		Trilhas em que o aluno ainda não tem matrícula ativa, para ele solicitar acesso (AMANDA-F1). O pedido em si é \
		feito em "Solicitações de acesso a trilhas" (solicitar). Somente o servidor consulta.""")
@ApiResponses({
		@ApiResponse(responseCode = "401", description = "Usuário não autenticado."),
		@ApiResponse(responseCode = "403", description = "O usuário não é servidor.") })
public class OutraTrilhaControlador {
	private final OutraTrilhaAplicacaoServico servico;

	public OutraTrilhaControlador(OutraTrilhaAplicacaoServico servico) {
		this.servico = Objects.requireNonNull(servico);
	}

	@GetMapping
	@Operation(summary = "Trilhas que o aluno pode solicitar", description = """
			Lista, por nome, as trilhas em que o aluno autenticado não tem matrícula ativa, cada uma com a situação \
			do pedido dele: DISPONIVEL (pode solicitar), PENDENTE (aguarda o gestor) ou REJEITADA (o último pedido foi \
			rejeitado e ele pode solicitar de novo).""")
	@ApiResponse(responseCode = "200", description = "Trilhas encontradas.")
	public List<OutraTrilhaProjecao> listar() {
		return servico.listar();
	}
}
