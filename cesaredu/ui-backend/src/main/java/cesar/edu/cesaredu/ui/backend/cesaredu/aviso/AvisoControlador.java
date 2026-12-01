package cesar.edu.cesaredu.ui.backend.cesaredu.aviso;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cesar.edu.cesaredu.aplicacao.cesaredu.aviso.AvisoAplicacaoServico;
import cesar.edu.cesaredu.aplicacao.cesaredu.aviso.AvisoConsulta;
import cesar.edu.cesaredu.aplicacao.cesaredu.aviso.AvisoProjecao;
import cesar.edu.cesaredu.dominio.cesaredu.aviso.Aviso;
import cesar.edu.cesaredu.dominio.cesaredu.aviso.AvisoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.aviso.AvisoServico;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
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
@RequestMapping(Backend.PREFIXO + "cesaredu/aviso")
@Tag(name = "Aviso", description = """
		Avisos do gestor da trilha para os alunos, em formato de feed (MIRCIO-F3). Só o gestor responsável pela trilha \
		publica, edita e exclui. O feed é exibido apenas ao gestor responsável e aos alunos com vínculo ativo na \
		trilha.""")
@ApiResponses({ @ApiResponse(responseCode = "401", description = "Usuário não autenticado."),
		@ApiResponse(responseCode = "403", description = "O usuário não tem permissão para a ação (não é o gestor responsável pela trilha ou não tem vínculo ativo com ela).") })
public class AvisoControlador extends
		AgregadoControladorAbstrato<AvisoIdentificador, Aviso, AgregadoAutorizacoes<Aviso>, AvisoProjecao, AvisoConsulta> {
	private static final int TAMANHO_DO_FEED = 1000;

	private final AvisoServico servico;
	private final AvisoAplicacaoServico aplicacao;

	public AvisoControlador(AvisoServico servico, AvisoAplicacaoServico servicoAplicacao) {
		super(servico, servicoAplicacao);

		this.servico = Objects.requireNonNull(servico);
		this.aplicacao = Objects.requireNonNull(servicoAplicacao);
	}

	@Override
	@GetMapping("inclusao")
	@Operation(summary = "Abre a publicação de um aviso", description = "Dados iniciais da tela de publicação.")
	@ApiResponse(responseCode = "200", description = "Tela liberada.")
	public Object inclusao() {
		return super.inclusao();
	}

	@Override
	@PostMapping("incluir")
	@Operation(summary = "Publica um aviso na trilha", description = """
			Publica um aviso do gestor responsável pela trilha (RN1). O gestor do aviso deve ser o usuário autenticado; o \
			identificador e a data são definidos pelo servidor, e a data de atualização informada é ignorada. O conteúdo \
			tem de 1 a 2000 caracteres (RN2).""")
	@ApiResponses({ @ApiResponse(responseCode = "200", description = "Aviso publicado."),
			@ApiResponse(responseCode = "422", description = "Conteúdo fora do limite ou gestor do aviso diferente do usuário autenticado.") })
	public void incluir(@RequestBody Aviso agregado) {
		super.incluir(agregado);
	}

	@Override
	@GetMapping("{identificador}/alteracao")
	@Operation(summary = "Abre a edição de um aviso", description = "Devolve o aviso e as autorizações do usuário sobre ele. Quem não pode ler o feed da trilha recebe 403.")
	@ApiResponse(responseCode = "200", description = "Aviso encontrado.")
	public IAgregadoRecurso<Aviso, AgregadoAutorizacoes<Aviso>> alteracao(
			@Parameter(description = "Identificador do aviso.") @PathVariable AvisoIdentificador identificador) {
		return super.alteracao(identificador);
	}

	@Override
	@PostMapping("{identificador}/alterar")
	@Operation(summary = "Edita um aviso", description = """
			Só o gestor responsável pela trilha edita (RN1). Apenas o conteúdo muda (RN2): o aviso passa a ser \
			"editado", com a data da atualização (RN4). A trilha e o gestor não podem ser alterados.""")
	@ApiResponses({ @ApiResponse(responseCode = "200", description = "Aviso editado."),
			@ApiResponse(responseCode = "422", description = "Conteúdo fora do limite, trilha ou gestor alterados, ou identificador do caminho diferente do identificador do corpo.") })
	public void alterar(
			@Parameter(description = "Identificador do aviso.") @PathVariable AvisoIdentificador identificador,
			@RequestBody Aviso agregado) {
		super.alterar(identificador, agregado);
	}

	@Override
	@GetMapping("{identificador}/exclusao")
	@Operation(summary = "Abre a exclusão de um aviso", description = "Devolve o aviso a ser excluído e as autorizações do usuário sobre ele.")
	@ApiResponse(responseCode = "200", description = "Aviso encontrado.")
	public IAgregadoRecurso<Aviso, AgregadoAutorizacoes<Aviso>> exclusao(
			@Parameter(description = "Identificador do aviso.") @PathVariable AvisoIdentificador identificador) {
		return super.exclusao(identificador);
	}

	@Override
	@PostMapping("{identificador}/excluir")
	@Operation(summary = "Exclui um aviso", description = "Só o gestor responsável pela trilha exclui. A exclusão remove o aviso do feed de forma permanente (RN5).")
	@ApiResponse(responseCode = "200", description = "Aviso excluído.")
	public void excluir(
			@Parameter(description = "Identificador do aviso.") @PathVariable AvisoIdentificador identificador) {
		super.excluir(identificador);
	}

	@Override
	@GetMapping("pesquisa")
	@Operation(summary = "Pesquisa os avisos de uma trilha", description = """
			Informe a trilha (obrigatória). Lista, com paginação, os avisos da trilha do mais recente ao mais antigo, só \
			para o gestor responsável e para alunos com vínculo ativo nela (RN3). Cada aviso informa se foi editado e a \
			data da última atualização (RN4).""")
	@ApiResponses({ @ApiResponse(responseCode = "200", description = "Avisos encontrados, com o total de resultados."),
			@ApiResponse(responseCode = "422", description = "A trilha não foi informada.") })
	public IPesquisaRecurso<AvisoProjecao, AvisoConsulta> pesquisa(@ModelAttribute AvisoConsulta consulta) {
		return super.pesquisa(consulta);
	}

	@GetMapping("feed")
	@Operation(summary = "Consulta o feed de avisos de uma trilha", description = """
			Devolve todos os avisos da trilha, do mais recente ao mais antigo, com a sinalização de "editado" e a data da \
			última atualização. Só o gestor responsável pela trilha e os alunos com vínculo ativo nela leem o feed (RN3).""")
	@ApiResponse(responseCode = "200", description = "Feed encontrado.")
	public FeedRecurso feed(
			@Parameter(description = "Identificador da trilha.") @RequestParam TrilhaDeAprendizagemIdentificador trilha) {
		// A RN3 e a ordem (do mais recente ao mais antigo) vêm do feed do domínio, percorrido pelo Iterator. Os nomes
		// dos gestores vêm de uma única pesquisa, e não de uma consulta por aviso.
		var feed = servico.feed(trilha);
		var nomes = nomesDosGestores(trilha);
		var avisos = new ArrayList<AvisoRecurso>();
		for (var aviso : feed) {
			avisos.add(AvisoRecurso.de(aviso, nomes.getOrDefault(aviso.getGestor().toString(), aviso.getGestor().toString())));
		}
		return new FeedRecurso(avisos);
	}

	private Map<String, String> nomesDosGestores(TrilhaDeAprendizagemIdentificador trilha) {
		var consulta = new AvisoConsulta(Optional.empty(), Optional.empty(), Optional.of(0),
				Optional.of(TAMANHO_DO_FEED), Optional.of(trilha.toString()));
		var nomes = new HashMap<String, String>();
		for (var projecao : aplicacao.pesquisar(consulta).getProjecoes()) {
			nomes.putIfAbsent(projecao.getGestor().toString(), projecao.getGestorNome());
		}
		return nomes;
	}
}
