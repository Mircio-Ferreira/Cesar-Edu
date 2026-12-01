package cesar.edu.cesaredu.aplicacao.cesaredu.dashboard;

import java.util.Objects;

public record DashboardConsulta(String trilha, String curso, String periodo, String status) {
	public DashboardConsulta {
		trilha = Objects.requireNonNullElse(trilha, "");
		curso = Objects.requireNonNullElse(curso, "");
		periodo = Objects.requireNonNullElse(periodo, "30");
		status = Objects.requireNonNullElse(status, "");
		if (!periodo.equals("30") && !periodo.equals("90") && !periodo.equals("ano")
				&& !periodo.equals("todos")) {
			throw new IllegalArgumentException("Período inválido");
		}
		if (!status.isEmpty() && !status.equals("nao_iniciado") && !status.equals("andamento")
				&& !status.equals("concluido")) {
			throw new IllegalArgumentException("Status inválido");
		}
	}
}
