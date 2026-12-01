package cesar.edu.cesaredu.aplicacao.cesaredu.dashboard;

import java.time.LocalDate;
import java.util.List;

import org.jspecify.annotations.Nullable;

public record DashboardProjecao(List<OpcaoTrilha> trilhas, List<OpcaoCurso> cursos, Indicadores indicadores,
		int horasConcluidasMes, int metaHorasMensais, List<SerieMensal> evolucao, List<ResumoCurso> resumoCursos,
		List<Integer> notasFinais, List<ResumoServidor> servidores, List<SolicitacaoPendente> solicitacoesPendentes,
		List<ComparativoTrilha> comparativoTrilhas, List<DashboardVisualizacao> visualizacoes) {
	public record OpcaoTrilha(String identificador, String nome) {
	}

	public record OpcaoCurso(String identificador, String titulo, String trilhaIdentificador, String trilha) {
	}

	public record Indicadores(int servidoresAtivos, double taxaConclusao, double aprovacaoPrimeiraTentativa,
			double evasao) {
	}

	public record SerieMensal(String mes, int matriculasNovas, int aulasConcluidas, int horasConcluidas) {
	}

	public record ResumoCurso(String identificador, String titulo, int matriculas, double mediaFinal,
			double indiceReprovacao, double aprovacaoPrimeiraTentativa, int naoIniciadas, int emAndamento,
			int concluidas) {
	}

	public record ResumoServidor(String identificador, String nome, String secretaria, String status,
			double avancoTrilha, double notaFinal, @Nullable LocalDate ultimoAcesso, boolean estagnado) {
	}

	public record SolicitacaoPendente(String identificador, String servidor, String trilha, String justificativa) {
	}

	public record ComparativoTrilha(String trilha, int matriculas, double mediaFinal, double satisfacao) {
	}

	public DashboardProjecao {
		trilhas = List.copyOf(trilhas);
		cursos = List.copyOf(cursos);
		evolucao = List.copyOf(evolucao);
		resumoCursos = List.copyOf(resumoCursos);
		notasFinais = List.copyOf(notasFinais);
		servidores = List.copyOf(servidores);
		solicitacoesPendentes = List.copyOf(solicitacoesPendentes);
		comparativoTrilhas = List.copyOf(comparativoTrilhas);
		visualizacoes = List.copyOf(visualizacoes);
	}
}
