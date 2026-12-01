package cesar.edu.cesaredu.ui.backend.cesaredu.minhatrilha;

import java.util.List;
import java.util.Objects;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cesar.edu.cesaredu.aplicacao.cesaredu.minhatrilha.MinhaTrilhaAplicacaoServico;
import cesar.edu.cesaredu.aplicacao.cesaredu.minhatrilha.MinhaTrilhaProjecao;
import dev.sauloaraujo.d5.framework.ui.Backend;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping(Backend.PREFIXO + "cesaredu/minha-trilha")
@Tag(name = "Minhas trilhas", description = """
		Trilhas do usuário autenticado (MIRCIO-F3): para o servidor, aquelas em que tem matrícula ativa, para ler o feed \
		de avisos de cada uma; para o gestor, aquelas de que é responsável, para publicar os avisos delas.""")
@ApiResponses({ @ApiResponse(responseCode = "401", description = "Usuário não autenticado."),
		@ApiResponse(responseCode = "403", description = "O usuário não é servidor nem gestor.") })
public class MinhaTrilhaControlador {
	private final MinhaTrilhaAplicacaoServico servico;

	public MinhaTrilhaControlador(MinhaTrilhaAplicacaoServico servico) {
		this.servico = Objects.requireNonNull(servico);
	}

	@GetMapping
	@Operation(summary = "Minhas trilhas", description = "Lista, por nome, as trilhas com matrícula ativa do servidor autenticado ou as trilhas de que o gestor autenticado é responsável.")
	@ApiResponse(responseCode = "200", description = "Trilhas encontradas.")
	public List<MinhaTrilhaProjecao> listar() {
		return servico.listar();
	}
}
