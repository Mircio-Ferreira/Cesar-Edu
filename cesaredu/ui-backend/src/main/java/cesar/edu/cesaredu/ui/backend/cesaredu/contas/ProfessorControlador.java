package cesar.edu.cesaredu.ui.backend.cesaredu.contas;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cesar.edu.cesaredu.aplicacao.cesaredu.contas.CadastroContasAplicacaoServico;
import cesar.edu.cesaredu.aplicacao.cesaredu.contas.ContaCadastrada;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import dev.sauloaraujo.d5.framework.ui.Backend;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping(Backend.PREFIXO + "cesaredu/professor")
@Tag(name = "Contas da trilha", description = "Cadastro de contas e vínculos à trilha pelo gestor responsável.")
public class ProfessorControlador {
	private final CadastroContasAplicacaoServico cadastroContas;

	public ProfessorControlador(CadastroContasAplicacaoServico cadastroContas) {
		this.cadastroContas = cadastroContas;
	}

	@PostMapping("cadastrar")
	@Transactional
	@Operation(summary = "Cadastra professor na trilha", description = """
			Cria uma conta PROFESSOR e seu vínculo permanente à trilha. A credencial provisória é devolvida \
			uma única vez nesta resposta; o banco guarda somente o hash e o primeiro acesso exige troca.""")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Conta criada com credencial provisória de uso único."),
			@ApiResponse(responseCode = "403", description = "Somente o gestor ativo responsável pela trilha pode cadastrar."),
			@ApiResponse(responseCode = "409", description = "CPF, e-mail ou conta já vinculados."),
			@ApiResponse(responseCode = "422", description = "Dados da conta inválidos.") })
	public ContaCadastrada cadastrar(@Valid @RequestBody CadastroProfessorRequisicao requisicao) {
		return cadastroContas.cadastrarProfessor(requisicao.nome(), requisicao.cpf(), requisicao.email(),
				new TrilhaDeAprendizagemIdentificador(requisicao.trilha()));
	}

	public record CadastroProfessorRequisicao(@NotBlank String nome, @NotBlank String cpf, @NotBlank @Email String email,
			@NotBlank String trilha) {
	}
}
