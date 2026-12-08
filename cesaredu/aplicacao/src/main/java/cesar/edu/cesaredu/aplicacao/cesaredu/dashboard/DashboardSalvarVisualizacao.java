package cesar.edu.cesaredu.aplicacao.cesaredu.dashboard;

import java.util.Objects;

public record DashboardSalvarVisualizacao(String nome, DashboardConsulta filtros, int metaHorasMensais, String layout) {
	public DashboardSalvarVisualizacao {
		nome = Objects.requireNonNull(nome).trim();
		Objects.requireNonNull(filtros);
		layout = Objects.requireNonNullElse(layout, "{}").trim();
		if (layout.isEmpty()) {
			layout = "{}";
		}
		if (nome.isEmpty() || nome.length() > 60) {
			throw new IllegalArgumentException("O nome da visualização deve ter entre 1 e 60 caracteres");
		}
		if (metaHorasMensais < 0) {
			throw new IllegalArgumentException("A meta mensal não pode ser negativa");
		}
	}
}
