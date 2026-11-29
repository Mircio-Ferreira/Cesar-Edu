package cesar.edu.cesaredu.ui.backend.cesaredu.matriculacurso;

import java.util.Objects;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso.CursoDisponivelAplicacaoServico;
import cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso.CursoDisponivelConsulta;
import cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso.CursoDisponivelProjecao;
import cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso.MatriculaCursoAplicacaoServico;
import cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso.MatriculaCursoConsulta;
import cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso.MatriculaCursoProjecao;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCurso;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCursoServico;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;
import dev.sauloaraujo.d5.framework.ui.IPesquisaRecurso;
import dev.sauloaraujo.d5.framework.ui.PesquisaRecurso;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping(Backend.PREFIXO + "cesaredu/matricula-curso")
@Tag(name = "Matrícula no curso", description = """
		Matrícula do aluno em um curso e lista "Meus cursos" (AMANDA-F2). Só o servidor (aluno) se matricula, \
		apenas em curso publicado e uma única vez por curso. A matrícula começa ativa, com 0% de conclusão. \
		A alteração e a exclusão de matrícula não existem na API.""")
@ApiResponses({
		@ApiResponse(responseCode = "401", description = "Usuário não autenticado."),
		@ApiResponse(responseCode = "403", description = "O usuário não é aluno (servidor).") })
public class MatriculaCursoControlador extends
		AgregadoControladorAbstrato<MatriculaCursoIdentificador, MatriculaCurso, AgregadoAutorizacoes<MatriculaCurso>, MatriculaCursoProjecao, MatriculaCursoConsulta> {
	private final MatriculaCursoServico servico;
	private final CursoDisponivelAplicacaoServico disponiveisServico;
	private final ISegurancaServico segurancaServico;

	public MatriculaCursoControlador(MatriculaCursoServico servico, MatriculaCursoAplicacaoServico servicoAplicacao,
			CursoDisponivelAplicacaoServico disponiveisServico, ISegurancaServico segurancaServico) {
		super(servico, servicoAplicacao);
		this.servico = Objects.requireNonNull(servico);
		this.disponiveisServico = Objects.requireNonNull(disponiveisServico);
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
	}

	@PostMapping("cursos/{curso}/matricular")
	@Operation(summary = "Matricula o aluno autenticado em um curso", description = """
			O servidor, a situação (ativa) e o percentual (0) não são informados: vêm do usuário autenticado e das \
			regras da matrícula. O curso deve estar publicado (RN4) e o aluno não pode já estar matriculado nele (RN4).""")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Matrícula registrada."),
			@ApiResponse(responseCode = "409", description = "O aluno já está matriculado no curso ou o curso não está publicado."),
			@ApiResponse(responseCode = "404", description = "Curso inexistente.") })
	public void matricular(
			@Parameter(description = "Identificador do curso.") @PathVariable CursoIdentificador curso) {
		Objects.requireNonNull(curso);
		servico.incluir(MatriculaCurso.nova(new UsuarioIdentificador(segurancaServico.getUsuario()), curso));
	}

	@Override
	@GetMapping("pesquisa")
	@Operation(summary = "Meus cursos", description = """
			Lista, com paginação e ordenação, as matrículas do aluno autenticado, com o título do curso e o \
			percentual de conclusão. Pode ser filtrada por trecho do título (cursoTitulo) e ordenada por \
			CURSO_TITULO ou PERCENTUAL_CONCLUSAO.""")
	@ApiResponse(responseCode = "200", description = "Matrículas encontradas, com o total de resultados.")
	public IPesquisaRecurso<MatriculaCursoProjecao, MatriculaCursoConsulta> pesquisa(
			@ModelAttribute MatriculaCursoConsulta consulta) {
		return super.pesquisa(consulta);
	}

	@GetMapping("disponiveis")
	@Operation(summary = "Cursos disponíveis para o aluno", description = """
			Lista, com paginação, os cursos publicados em que o aluno autenticado ainda não está matriculado, com \
			título, descrição, professor e total de aulas ativas. Pode ser filtrada por trecho do título (titulo). \
			Quem se matricula em um deles usa a ação matricular.""")
	@ApiResponse(responseCode = "200", description = "Cursos encontrados, com o total de resultados.")
	public IPesquisaRecurso<CursoDisponivelProjecao, CursoDisponivelConsulta> disponiveis(
			@ModelAttribute CursoDisponivelConsulta consulta) {
		Objects.requireNonNull(consulta);
		return new PesquisaRecurso<>(consulta, disponiveisServico.pesquisar(consulta));
	}
}
