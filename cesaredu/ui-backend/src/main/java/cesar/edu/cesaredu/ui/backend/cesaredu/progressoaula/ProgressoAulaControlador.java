package cesar.edu.cesaredu.ui.backend.cesaredu.progressoaula;

import java.util.Objects;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cesar.edu.cesaredu.aplicacao.cesaredu.logestudo.SequenciaDeEstudoAplicacaoServico;
import cesar.edu.cesaredu.aplicacao.cesaredu.progressoaula.ProgressoAulaAplicacaoServico;
import cesar.edu.cesaredu.aplicacao.cesaredu.progressoaula.ProgressoAulaConsulta;
import cesar.edu.cesaredu.aplicacao.cesaredu.progressoaula.ProgressoAulaProjecao;
import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.logestudo.SequenciaDeEstudo;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.ProgressoAula;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.ProgressoAulaAutorizacoes;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.ProgressoAulaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.ProgressoAulaServico;
import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;
import dev.sauloaraujo.d5.framework.ui.IPesquisaRecurso;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping(Backend.PREFIXO + "cesaredu/progresso-aula")
@Tag(name = "Progresso das aulas", description = """
		Conclusão de aulas pelo aluno, percentual do curso e sequência de dias de estudo (AMANDA-F2). Só o aluno \
		com matrícula ativa ou concluída no curso consome aulas e registra progresso (RN1). Ao concluir uma aula, o \
		percentual é recalculado e a matrícula é concluída em 100% (RN2); na primeira aula do dia, o log de estudo \
		é registrado (RN3).""")
@ApiResponses({
		@ApiResponse(responseCode = "401", description = "Usuário não autenticado."),
		@ApiResponse(responseCode = "403", description = "O usuário não é aluno (servidor).") })
public class ProgressoAulaControlador extends
		AgregadoControladorAbstrato<ProgressoAulaIdentificador, ProgressoAula, ProgressoAulaAutorizacoes, ProgressoAulaProjecao, ProgressoAulaConsulta> {
	private final ProgressoAulaServico servico;
	private final SequenciaDeEstudoAplicacaoServico sequenciaServico;

	public ProgressoAulaControlador(ProgressoAulaServico servico, ProgressoAulaAplicacaoServico servicoAplicacao,
			SequenciaDeEstudoAplicacaoServico sequenciaServico) {
		super(servico, servicoAplicacao);
		this.servico = Objects.requireNonNull(servico);
		this.sequenciaServico = Objects.requireNonNull(sequenciaServico);
	}

	@PostMapping("cursos/{curso}/aulas/{aula}/concluir")
	@Operation(summary = "Conclui uma aula do curso", description = """
			Marca a aula como concluída para o aluno autenticado, recalcula o percentual do curso (RN2) e registra \
			o log de estudo do dia (RN3). Exige matrícula ativa ou concluída no curso (RN1). A aula deve pertencer \
			ao curso e não pode já estar concluída.""")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Aula concluída."),
			@ApiResponse(responseCode = "409", description = "Sem matrícula ativa no curso ou aula já concluída."),
			@ApiResponse(responseCode = "422", description = "A aula não pertence ao curso.") })
	public void concluirAula(@Parameter(description = "Identificador do curso.") @PathVariable CursoIdentificador curso,
			@Parameter(description = "Identificador da aula.") @PathVariable AulaIdentificador aula) {
		Objects.requireNonNull(curso);
		Objects.requireNonNull(aula);
		servico.concluirAula(curso, aula);
	}

	@Override
	@GetMapping("pesquisa")
	@Operation(summary = "Aulas do curso com o progresso do aluno", description = """
			Lista, com paginação e ordenação, as aulas ativas do curso informado (parâmetro obrigatório curso), \
			indicando se o aluno autenticado já as concluiu e quando. Ordenável por POSICAO_MODULO, POSICAO_AULA \
			ou TITULO. Exige matrícula ativa ou concluída no curso (RN1).""")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Aulas encontradas, com o total de resultados."),
			@ApiResponse(responseCode = "409", description = "Sem matrícula ativa no curso."),
			@ApiResponse(responseCode = "422", description = "Curso não informado.") })
	public IPesquisaRecurso<ProgressoAulaProjecao, ProgressoAulaConsulta> pesquisa(
			@ModelAttribute ProgressoAulaConsulta consulta) {
		return super.pesquisa(consulta);
	}

	@GetMapping("sequencia")
	@Operation(summary = "Sequência de dias de estudo", description = """
			Dias consecutivos de estudo do aluno autenticado, contados a partir do último dia em que ele concluiu \
			uma aula (RN3).""")
	@ApiResponse(responseCode = "200", description = "Sequência de estudo, com a quantidade de dias.")
	public SequenciaDeEstudo sequencia() {
		return sequenciaServico.buscar();
	}
}
