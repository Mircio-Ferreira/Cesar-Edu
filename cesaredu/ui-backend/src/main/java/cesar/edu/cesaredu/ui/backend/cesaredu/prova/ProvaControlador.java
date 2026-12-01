package cesar.edu.cesaredu.ui.backend.cesaredu.prova;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cesar.edu.cesaredu.aplicacao.cesaredu.prova.DesempenhoProvaProjecao;
import cesar.edu.cesaredu.aplicacao.cesaredu.prova.ProvaAplicacaoServico;
import cesar.edu.cesaredu.aplicacao.cesaredu.prova.ProvaConsulta;
import cesar.edu.cesaredu.aplicacao.cesaredu.prova.ProvaProjecao;
import cesar.edu.cesaredu.dominio.cesaredu.prova.Prova;
import cesar.edu.cesaredu.dominio.cesaredu.prova.ProvaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.prova.ProvaServico;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;
import dev.sauloaraujo.d5.framework.ui.IAgregadoRecurso;
import dev.sauloaraujo.d5.framework.ui.IPesquisaRecurso;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping(Backend.PREFIXO + "cesaredu/prova")
@Tag(name = "Prova", description = """
		Gestão da prova de avaliação de um curso (MIRCIO-F1). A prova é de múltipla escolha, com no mínimo uma \
		questão, cada uma com no mínimo 2 alternativas e exatamente uma correta, e nota de corte entre 51 e 100. \
		Cada curso tem no máximo uma prova. Somente o professor responsável pelo curso acessa estes recursos.""")
@ApiResponses({
		@ApiResponse(responseCode = "401", description = "Usuário não autenticado."),
		@ApiResponse(responseCode = "403", description = "O usuário não é o professor responsável pelo curso da prova.") })
public class ProvaControlador extends
		AgregadoControladorAbstrato<ProvaIdentificador, Prova, AgregadoAutorizacoes<Prova>, ProvaProjecao, ProvaConsulta> {
	private final ProvaAplicacaoServico aplicacao;

	public ProvaControlador(ProvaServico servico, ProvaAplicacaoServico servicoAplicacao) {
		super(servico, servicoAplicacao);
		this.aplicacao = servicoAplicacao;
	}

	@Override
	@GetMapping("inclusao")
	@Operation(summary = "Abre a inclusão de prova", description = "Dados iniciais da tela de inclusão de uma prova.")
	@ApiResponse(responseCode = "200", description = "Tela de inclusão liberada.")
	public Object inclusao() {
		return super.inclusao();
	}

	@Override
	@PostMapping("incluir")
	@Operation(summary = "Inclui a prova de um curso", description = """
			Cria a prova de um curso. O identificador da prova é gerado na inclusão e não deve ser informado. \
			A prova deve ter ao menos uma questão (RN1); cada questão, ao menos 2 alternativas e exatamente uma \
			correta (RN1); a nota de corte deve ser superior a 50 e no máximo 100 (RN2); o curso não pode já ter \
			prova (RN5); e quem inclui deve ser o professor responsável pelo curso (RN6).""")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Prova incluída."),
			@ApiResponse(responseCode = "409", description = "O curso já possui prova."),
			@ApiResponse(responseCode = "422", description = "Prova inválida: sem questões, questão com menos de 2 alternativas "
					+ "ou sem exatamente uma correta, ou nota de corte fora do intervalo de 51 a 100.") })
	public void incluir(@RequestBody Prova agregado) {
		super.incluir(agregado);
	}

	@Override
	@GetMapping("{identificador}/alteracao")
	@Operation(summary = "Abre a alteração de uma prova", description = "Devolve a prova, com suas questões e alternativas, e as autorizações do usuário sobre ela.")
	@ApiResponse(responseCode = "200", description = "Prova encontrada.")
	public IAgregadoRecurso<Prova, AgregadoAutorizacoes<Prova>> alteracao(
			@Parameter(description = "Identificador da prova.") @PathVariable ProvaIdentificador identificador) {
		return super.alteracao(identificador);
	}

	@Override
	@PostMapping("{identificador}/alterar")
	@Operation(summary = "Altera uma prova", description = """
			Substitui a nota de corte e as questões da prova. As regras da inclusão são revalidadas (RN3) e a prova \
			não é alterada se alguma for violada. O curso da prova não pode ser trocado. A nova nota de corte vale \
			apenas para tentativas futuras: as tentativas anteriores mantêm a nota de corte aplicada na época (RN4).""")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Prova alterada."),
			@ApiResponse(responseCode = "422", description = "Prova inválida, curso alterado ou identificador do caminho diferente do identificador do corpo.") })
	public void alterar(
			@Parameter(description = "Identificador da prova.") @PathVariable ProvaIdentificador identificador,
			@RequestBody Prova agregado) {
		super.alterar(identificador, agregado);
	}

	@Override
	@GetMapping("{identificador}/exclusao")
	@Operation(summary = "Abre a exclusão de uma prova", description = "Devolve a prova a ser excluída e as autorizações do usuário sobre ela.")
	@ApiResponse(responseCode = "200", description = "Prova encontrada.")
	public IAgregadoRecurso<Prova, AgregadoAutorizacoes<Prova>> exclusao(
			@Parameter(description = "Identificador da prova.") @PathVariable ProvaIdentificador identificador) {
		return super.exclusao(identificador);
	}

	@Override
	@PostMapping("{identificador}/excluir")
	@Operation(summary = "Exclui uma prova", description = "Remove a prova, com suas questões e alternativas.")
	@ApiResponse(responseCode = "200", description = "Prova excluída.")
	public void excluir(
			@Parameter(description = "Identificador da prova.") @PathVariable ProvaIdentificador identificador) {
		super.excluir(identificador);
	}

	@Override
	@GetMapping("pesquisa")
	@Operation(summary = "Pesquisa as provas do professor", description = """
			Lista, com paginação e ordenação, as provas dos cursos do professor autenticado. Pode ser filtrada por \
			trecho do título do curso (cursoTitulo) e ordenada por CURSO_TITULO ou NOTA_CORTE.""")
	@ApiResponse(responseCode = "200", description = "Provas encontradas, com o total de resultados.")
	public IPesquisaRecurso<ProvaProjecao, ProvaConsulta> pesquisa(@ModelAttribute ProvaConsulta consulta) {
		return super.pesquisa(consulta);
	}

	@GetMapping("{identificador}/desempenho")
	@Operation(summary = "Consulta o desempenho dos servidores na prova", description = """
			Responde a quantidade de servidores que fizeram a prova, o percentual de aprovação na primeira tentativa \
			e a média das notas (0 a 100). Só o professor responsável pelo curso da prova a consulta.""")
	@ApiResponse(responseCode = "200", description = "Desempenho calculado sobre as tentativas já registradas.")
	public DesempenhoProvaProjecao desempenho(
			@Parameter(description = "Identificador da prova.") @PathVariable ProvaIdentificador identificador) {
		return aplicacao.desempenho(identificador);
	}
}
