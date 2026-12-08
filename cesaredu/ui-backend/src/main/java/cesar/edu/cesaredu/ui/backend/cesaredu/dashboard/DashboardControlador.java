package cesar.edu.cesaredu.ui.backend.cesaredu.dashboard;

import java.util.List;
import java.util.Objects;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cesar.edu.cesaredu.aplicacao.cesaredu.dashboard.DashboardAuditoria;
import cesar.edu.cesaredu.aplicacao.cesaredu.dashboard.DashboardConsulta;
import cesar.edu.cesaredu.aplicacao.cesaredu.dashboard.DashboardProjecao;
import cesar.edu.cesaredu.aplicacao.cesaredu.dashboard.DashboardSalvarVisualizacao;
import cesar.edu.cesaredu.aplicacao.cesaredu.dashboard.DashboardVisualizacao;
import cesar.edu.cesaredu.aplicacao.cesaredu.dashboard.spi.IDashboardAplicacaoRepositorio;
import dev.sauloaraujo.d5.framework.ui.Backend;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@RestController
@RequestMapping(Backend.PREFIXO + "cesaredu/dashboard")
@Tag(name = "Dashboard analítico", description = """
		Indicadores das trilhas sob responsabilidade do gestor, com filtros, visualizações persistidas e auditoria.""")
public class DashboardControlador {
	private final IDashboardAplicacaoRepositorio dashboard;

	public DashboardControlador(IDashboardAplicacaoRepositorio dashboard) {
		this.dashboard = Objects.requireNonNull(dashboard);
	}

	@GetMapping
	@Operation(summary = "Consulta os indicadores do dashboard")
	@ApiResponse(responseCode = "200", description = "Indicadores e tabelas analíticas do gestor.")
	@ApiResponse(responseCode = "403", description = "Apenas gestor ativo pode consultar.")
	public DashboardProjecao consultar(@Valid @ModelAttribute FiltrosRequisicao filtros) {
		return dashboard.consultar("", filtros.paraConsulta());
	}

	@GetMapping("visualizacoes")
	@Operation(summary = "Lista as visualizações salvas do gestor")
	public List<DashboardVisualizacao> visualizacoes() {
		return dashboard.visualizacoes("");
	}

	@PostMapping("visualizacoes")
	@Operation(summary = "Salva ou atualiza uma visualização do dashboard")
	public DashboardVisualizacao salvar(@Valid @RequestBody SalvarVisualizacaoRequisicao requisicao) {
		return dashboard.salvar("", requisicao.paraVisualizacao());
	}

	@GetMapping("auditoria")
	@Operation(summary = "Lista as 100 consultas mais recentes do gestor")
	public List<DashboardAuditoria> auditoria() {
		return dashboard.auditoria("");
	}

	public record FiltrosRequisicao(String trilha, String curso, String periodo, String status) {
		DashboardConsulta paraConsulta() {
			return new DashboardConsulta(trilha, curso, periodo, status);
		}
	}

	public record SalvarVisualizacaoRequisicao(@NotBlank @Size(max = 60) String nome, String trilha, String curso,
			String periodo, String status, @Min(0) int metaHorasMensais, String layout) {
		DashboardSalvarVisualizacao paraVisualizacao() {
			return new DashboardSalvarVisualizacao(nome,
					new DashboardConsulta(trilha, curso, periodo, status), metaHorasMensais, layout);
		}
	}
}
