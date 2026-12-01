package cesar.edu.cesaredu.ui.backend.cesaredu.tentativaprova;

import java.util.List;
import java.util.Objects;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.tentativaprova.TentativaProvaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.tentativaprova.TentativaProvaServico;
import cesar.edu.cesaredu.ui.backend.cesaredu.tentativaprova.TentativaProvaRecursos.ProvaParaResponderRecurso;
import cesar.edu.cesaredu.ui.backend.cesaredu.tentativaprova.TentativaProvaRecursos.TentativaRecurso;
import dev.sauloaraujo.d5.framework.ui.Backend;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

@RestController
@RequestMapping(Backend.PREFIXO + "cesaredu/tentativa-prova")
@Tag(name = "Tentativa de prova", description = """
		Realização da prova do curso pelo servidor (MIRCIO-F1 RN7 a RN9). Só o servidor com matrícula no curso responde \
		a prova, a qualquer momento e quantas vezes quiser; a correção usa o gabarito vigente e só o autor consulta as \
		próprias tentativas.""")
@ApiResponses({ @ApiResponse(responseCode = "401", description = "Usuário não autenticado."),
		@ApiResponse(responseCode = "403", description = "O usuário não é servidor ou a tentativa é de outro servidor."),
		@ApiResponse(responseCode = "409", description = "Sem matrícula no curso, ou o curso não tem prova."),
		@ApiResponse(responseCode = "422", description = "Respostas incompletas ou alternativa inexistente.") })
public class TentativaProvaControlador {
	private final TentativaProvaServico servico;

	public TentativaProvaControlador(TentativaProvaServico servico) {
		this.servico = Objects.requireNonNull(servico);
	}

	@GetMapping("prova")
	@Operation(summary = "Abre a prova do curso para responder", description = """
			Devolve as questões e as alternativas, sem o gabarito, e o número da próxima tentativa.""")
	@ApiResponse(responseCode = "200", description = "Prova liberada.")
	public ProvaParaResponderRecurso prova(@RequestParam String curso) {
		var identificador = new CursoIdentificador(curso);
		var prova = servico.buscarProvaDoCurso(identificador);
		return ProvaParaResponderRecurso.de(prova, identificador, servico.proximoNumero(identificador));
	}

	@PostMapping("realizar")
	@Transactional
	@Operation(summary = "Envia as respostas da prova", description = """
			Recebe uma alternativa por questão, na ordem da prova, numeradas a partir de 1. Corrige pelo gabarito e \
			registra a tentativa com a nota, a nota de corte vigente e a revisão de cada questão.""")
	@ApiResponse(responseCode = "200", description = "Tentativa registrada.")
	public TentativaRecurso realizar(@Valid @RequestBody RealizarRequisicao requisicao) {
		var alternativas = requisicao.alternativas().stream().map(numero -> numero - 1).toList();
		return TentativaRecurso.de(servico.realizar(new CursoIdentificador(requisicao.curso()), alternativas));
	}

	@GetMapping("pesquisa")
	@Operation(summary = "Minhas tentativas no curso", description = "Da primeira à última, com a revisão de cada uma.")
	@ApiResponse(responseCode = "200", description = "Tentativas encontradas.")
	public List<TentativaRecurso> pesquisa(@RequestParam String curso) {
		return servico.listarPorCurso(new CursoIdentificador(curso)).stream().map(TentativaRecurso::de).toList();
	}

	@GetMapping("{identificador}")
	@Operation(summary = "Consulta uma tentativa", description = "Só o autor da tentativa a consulta.")
	@ApiResponse(responseCode = "200", description = "Tentativa encontrada.")
	public TentativaRecurso buscar(@PathVariable String identificador) {
		return TentativaRecurso.de(servico.buscar(new TentativaProvaIdentificador(identificador)));
	}

	public record RealizarRequisicao(@NotBlank String curso,
			@NotEmpty List<@NotNull @Min(1) Integer> alternativas) {
	}
}
