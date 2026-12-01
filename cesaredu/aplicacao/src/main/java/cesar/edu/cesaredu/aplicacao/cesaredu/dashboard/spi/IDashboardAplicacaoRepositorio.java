package cesar.edu.cesaredu.aplicacao.cesaredu.dashboard.spi;

import java.util.List;

import cesar.edu.cesaredu.aplicacao.cesaredu.dashboard.DashboardAuditoria;
import cesar.edu.cesaredu.aplicacao.cesaredu.dashboard.DashboardConsulta;
import cesar.edu.cesaredu.aplicacao.cesaredu.dashboard.DashboardProjecao;
import cesar.edu.cesaredu.aplicacao.cesaredu.dashboard.DashboardSalvarVisualizacao;
import cesar.edu.cesaredu.aplicacao.cesaredu.dashboard.DashboardVisualizacao;

public interface IDashboardAplicacaoRepositorio {
	DashboardProjecao consultar(String gestor, DashboardConsulta consulta);

	List<DashboardVisualizacao> visualizacoes(String gestor);

	DashboardVisualizacao salvar(String gestor, DashboardSalvarVisualizacao visualizacao);

	List<DashboardAuditoria> auditoria(String gestor);
}
