package cesar.edu.cesaredu.ui.backend.cesaredu.avaliacaocurso;

import java.util.Objects;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cesar.edu.cesaredu.aplicacao.cesaredu.avaliacaocurso.AvaliacaoCursoAplicacaoServico;
import cesar.edu.cesaredu.aplicacao.cesaredu.avaliacaocurso.MinhaAvaliacaoProjecao;
import cesar.edu.cesaredu.aplicacao.cesaredu.avaliacaocurso.ResumoAvaliacaoProjecao;
import cesar.edu.cesaredu.dominio.cesaredu.avaliacaocurso.AvaliacaoCursoServico;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import dev.sauloaraujo.d5.framework.ui.Backend;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping(Backend.PREFIXO + "cesaredu/avaliacao-curso")
@Tag(name = "Avaliação do curso", description = """
		Nota em estrelas (1 a 5) e comentário opcional que o aluno dá ao curso (AMANDA-F3). Só o aluno com \
		matrícula ativa ou concluída avalia (RN1); há uma avaliação por aluno e curso, que ele pode editar (RN2); a \
		média e o total do curso são recalculados a cada avaliação enviada (RN3).""")
@ApiResponses({
		@ApiResponse(responseCode = "401", description = "Usuário não autenticado."),
		@ApiResponse(responseCode = "403", description = "O usuário não é aluno (servidor).") })
public class AvaliacaoCursoControlador {
	private final AvaliacaoCursoServico servico;
	private final AvaliacaoCursoAplicacaoServico servicoAplicacao;

	public AvaliacaoCursoControlador(AvaliacaoCursoServico servico, AvaliacaoCursoAplicacaoServico servicoAplicacao) {
		this.servico = Objects.requireNonNull(servico);
		this.servicoAplicacao = Objects.requireNonNull(servicoAplicacao);
	}

	@PostMapping("cursos/{curso}/avaliar")
	@Operation(summary = "Avalia o curso", description = """
			Registra a nota e o comentário do aluno autenticado para o curso. Se ele já avaliou, a avaliação \
			existente é atualizada (RN2). Exige matrícula ativa ou concluída no curso (RN1). Depois de gravar, a \
			média e o total do curso são recalculados (RN3).""")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Avaliação registrada; devolve a avaliação do aluno."),
			@ApiResponse(responseCode = "409", description = "Sem matrícula ativa ou concluída no curso."),
			@ApiResponse(responseCode = "422", description = "Nota fora do intervalo de 1 a 5 ou comentário com mais de 1000 caracteres.") })
	public MinhaAvaliacaoProjecao avaliar(
			@Parameter(description = "Identificador do curso.") @PathVariable CursoIdentificador curso,
			@RequestBody AvaliacaoCursoRequisicao requisicao) {
		Objects.requireNonNull(curso);
		Objects.requireNonNull(requisicao);
		// Comentário ausente equivale a comentário em branco, que o domínio trata como "sem comentário".
		servico.avaliar(curso, requisicao.nota(), Objects.requireNonNullElse(requisicao.comentario(), ""));
		return servicoAplicacao.minha(curso);
	}

	@GetMapping("cursos/{curso}/minha")
	@Operation(summary = "Minha avaliação do curso", description = """
			Devolve a nota e o comentário do aluno autenticado para o curso. Sem avaliação, avaliada é falso.""")
	@ApiResponse(responseCode = "200", description = "Avaliação do aluno, ou avaliada falso.")
	public MinhaAvaliacaoProjecao minha(
			@Parameter(description = "Identificador do curso.") @PathVariable CursoIdentificador curso) {
		Objects.requireNonNull(curso);
		return servicoAplicacao.minha(curso);
	}

	@GetMapping("cursos/{curso}/resumo")
	@Operation(summary = "Nota média do curso", description = """
			Devolve a média aritmética das avaliações do curso e o total de avaliações (RN3). Sem avaliações, \
			média 0 e total 0.""")
	@ApiResponse(responseCode = "200", description = "Média e total de avaliações.")
	public ResumoAvaliacaoProjecao resumo(
			@Parameter(description = "Identificador do curso.") @PathVariable CursoIdentificador curso) {
		Objects.requireNonNull(curso);
		return servicoAplicacao.resumo(curso);
	}
}
