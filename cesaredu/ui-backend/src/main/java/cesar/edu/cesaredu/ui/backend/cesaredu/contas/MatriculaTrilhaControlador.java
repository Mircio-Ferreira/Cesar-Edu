package cesar.edu.cesaredu.ui.backend.cesaredu.contas;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cesar.edu.cesaredu.aplicacao.cesaredu.contas.CadastroContasAplicacaoServico;
import cesar.edu.cesaredu.aplicacao.cesaredu.contas.ContaCadastrada;
import cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha.MatriculaTrilhaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha.MatriculaTrilhaServico;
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
@RequestMapping(Backend.PREFIXO + "cesaredu/matricula-trilha")
@Tag(name = "Matrículas de trilha", description = "Cadastro e desativação de matrículas de servidores.")
public class MatriculaTrilhaControlador {
	private final CadastroContasAplicacaoServico cadastroContas;
	private final MatriculaTrilhaServico matriculaTrilhaServico;

	public MatriculaTrilhaControlador(CadastroContasAplicacaoServico cadastroContas,
			MatriculaTrilhaServico matriculaTrilhaServico) {
		this.cadastroContas = cadastroContas;
		this.matriculaTrilhaServico = matriculaTrilhaServico;
	}

	@PostMapping("cadastrar-servidor")
	@Transactional
	@Operation(summary = "Cadastra servidor e matrícula ativa", description = """
			Cria uma conta SERVIDOR com matrícula ativa na trilha informada. A credencial provisória é devolvida \
			uma única vez nesta resposta; o banco guarda somente o hash e o primeiro acesso exige troca.""")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Conta e matrícula criadas."),
			@ApiResponse(responseCode = "403", description = "Somente o gestor ativo responsável pela trilha pode cadastrar."),
			@ApiResponse(responseCode = "409", description = "CPF, e-mail ou conta já cadastrados."),
			@ApiResponse(responseCode = "422", description = "Dados da conta inválidos.") })
	public ContaCadastrada cadastrarServidor(@Valid @RequestBody CadastroServidorRequisicao requisicao) {
		return cadastroContas.cadastrarServidor(requisicao.nome(), requisicao.cpf(), requisicao.email(),
				new TrilhaDeAprendizagemIdentificador(requisicao.trilha()));
	}

	@PostMapping("{identificador}/desativar")
	@Transactional
	@Operation(summary = "Desativa matrícula de servidor", description = """
			Desativa a matrícula do servidor somente pelo gestor responsável. A operação preserva o histórico; \
			não existe reativação ou exclusão.""")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Matrícula desativada."),
			@ApiResponse(responseCode = "403", description = "Gestor não responsável ou matrícula inexistente."),
			@ApiResponse(responseCode = "422", description = "A matrícula já está desativada.") })
	public void desativar(@PathVariable MatriculaTrilhaIdentificador identificador) {
		matriculaTrilhaServico.desativar(identificador);
	}

	public record CadastroServidorRequisicao(@NotBlank String nome, @NotBlank String cpf,
			@NotBlank @Email String email, @NotBlank String trilha) {
	}
}
