package cesar.edu.cesaredu.ui.backend.cesaredu.comentario;

import java.util.ArrayList;
import java.util.Objects;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cesar.edu.cesaredu.aplicacao.cesaredu.comentario.ComentarioAplicacaoServico;
import cesar.edu.cesaredu.aplicacao.cesaredu.comentario.ComentarioConsulta;
import cesar.edu.cesaredu.aplicacao.cesaredu.comentario.ComentarioProjecao;
import cesar.edu.cesaredu.dominio.cesaredu.comentario.Comentario;
import cesar.edu.cesaredu.dominio.cesaredu.comentario.ComentarioIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.comentario.ComentarioServico;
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
@RequestMapping(Backend.PREFIXO + "cesaredu/comentario")
@Tag(name = "Comentário", description = """
		Comentários, dúvidas e respostas na discussão de uma aula (MIRCIO-F2). Publica quem tem vínculo com o curso da \
		aula: o professor responsável ou o aluno com matrícula que dá acesso. Um comentário pode ter várias respostas, \
		mas uma resposta não pode ser respondida. Só o autor edita e exclui a própria mensagem.""")
@ApiResponses({ @ApiResponse(responseCode = "401", description = "Usuário não autenticado."),
		@ApiResponse(responseCode = "403", description = "O usuário não tem permissão para a ação (sem vínculo com o curso da aula, ou não é o autor da mensagem).") })
public class ComentarioControlador extends
		AgregadoControladorAbstrato<ComentarioIdentificador, Comentario, AgregadoAutorizacoes<Comentario>, ComentarioProjecao, ComentarioConsulta> {
	private final ComentarioServico servico;

	public ComentarioControlador(ComentarioServico servico, ComentarioAplicacaoServico servicoAplicacao) {
		super(servico, servicoAplicacao);

		this.servico = Objects.requireNonNull(servico);
	}

	@Override
	@GetMapping("inclusao")
	@Operation(summary = "Abre a publicação de um comentário", description = "Dados iniciais da tela de publicação.")
	@ApiResponse(responseCode = "200", description = "Tela liberada.")
	public Object inclusao() {
		return super.inclusao();
	}

	@Override
	@PostMapping("incluir")
	@Operation(summary = "Publica um comentário ou uma resposta", description = """
			Publica um comentário na aula ou, informando o comentário pai, uma resposta a ele. O autor deve ser o usuário \
			autenticado; o identificador e a data são definidos pelo servidor, e o campo editado (informe false) é ignorado. O conteúdo tem de 1 a 1000 caracteres (RN2). \
			Exige vínculo com o curso da aula (RN1). Uma resposta não pode ser respondida e deve ser da mesma aula do \
			comentário pai (RN6).""")
	@ApiResponses({ @ApiResponse(responseCode = "200", description = "Mensagem publicada."),
			@ApiResponse(responseCode = "422", description = "Conteúdo fora do limite, resposta a uma resposta ou aula diferente da do comentário pai.") })
	public void incluir(@RequestBody Comentario agregado) {
		super.incluir(agregado);
	}

	@Override
	@GetMapping("{identificador}/alteracao")
	@Operation(summary = "Abre a edição de uma mensagem", description = "Devolve a mensagem e as autorizações do usuário sobre ela.")
	@ApiResponse(responseCode = "200", description = "Mensagem encontrada.")
	public IAgregadoRecurso<Comentario, AgregadoAutorizacoes<Comentario>> alteracao(
			@Parameter(description = "Identificador da mensagem.") @PathVariable ComentarioIdentificador identificador) {
		return super.alteracao(identificador);
	}

	@Override
	@PostMapping("{identificador}/alterar")
	@Operation(summary = "Edita uma mensagem", description = """
			Só o autor edita. Apenas o conteúdo muda (RN2) e a mensagem passa a ser "editada" (RN4). A aula, o autor e \
			o comentário pai não podem ser alterados.""")
	@ApiResponses({ @ApiResponse(responseCode = "200", description = "Mensagem editada."),
			@ApiResponse(responseCode = "422", description = "Conteúdo fora do limite, dados imutáveis alterados ou identificador do caminho diferente do identificador do corpo.") })
	public void alterar(
			@Parameter(description = "Identificador da mensagem.") @PathVariable ComentarioIdentificador identificador,
			@RequestBody Comentario agregado) {
		super.alterar(identificador, agregado);
	}

	@Override
	@GetMapping("{identificador}/exclusao")
	@Operation(summary = "Abre a exclusão de uma mensagem", description = "Devolve a mensagem a ser excluída e as autorizações do usuário sobre ela.")
	@ApiResponse(responseCode = "200", description = "Mensagem encontrada.")
	public IAgregadoRecurso<Comentario, AgregadoAutorizacoes<Comentario>> exclusao(
			@Parameter(description = "Identificador da mensagem.") @PathVariable ComentarioIdentificador identificador) {
		return super.exclusao(identificador);
	}

	@Override
	@PostMapping("{identificador}/excluir")
	@Operation(summary = "Exclui uma mensagem", description = """
			Só o autor exclui. Excluir um comentário pai remove todas as respostas dele (RN5); excluir uma resposta não \
			afeta o pai nem as outras respostas.""")
	@ApiResponse(responseCode = "200", description = "Mensagem excluída.")
	public void excluir(
			@Parameter(description = "Identificador da mensagem.") @PathVariable ComentarioIdentificador identificador) {
		super.excluir(identificador);
	}

	@Override
	@GetMapping("pesquisa")
	@Operation(summary = "Pesquisa as mensagens de uma aula", description = """
			Informe a aula (obrigatória). Sem o comentário pai (parâmetro pai), lista os comentários da aula; com ele, as \
			respostas desse comentário. Só aparecem mensagens de aulas em que o usuário tem vínculo com o curso (RN1). \
			Cada mensagem informa se o autor é o professor responsável (RN3) e quantas respostas possui.""")
	@ApiResponses({ @ApiResponse(responseCode = "200", description = "Mensagens encontradas, com o total de resultados."),
			@ApiResponse(responseCode = "422", description = "A aula não foi informada.") })
	public IPesquisaRecurso<ComentarioProjecao, ComentarioConsulta> pesquisa(@ModelAttribute ComentarioConsulta consulta) {
		return super.pesquisa(consulta);
	}

	@GetMapping("{identificador}/discussao")
	@Operation(summary = "Consulta a discussão de um comentário", description = """
			Devolve o comentário pai na primeira posição e, depois dele, as respostas por ordem de data. Cada mensagem informa \
			se o autor é o professor responsável (selo "Professor", RN3). Exige vínculo com o curso da aula (RN1).""")
	@ApiResponses({ @ApiResponse(responseCode = "200", description = "Discussão encontrada."),
			@ApiResponse(responseCode = "422", description = "O identificador é de uma resposta: a discussão é consultada pelo comentário pai.") })
	public DiscussaoRecurso discussao(
			@Parameter(description = "Identificador do comentário pai.") @PathVariable ComentarioIdentificador identificador) {
		var discussao = servico.discussao(identificador);
		var mensagens = new ArrayList<MensagemRecurso>();
		for (var mensagem : discussao) {
			mensagens.add(MensagemRecurso.de(mensagem, discussao.doProfessor(mensagem)));
		}
		return new DiscussaoRecurso(mensagens);
	}
}
