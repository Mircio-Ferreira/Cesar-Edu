package cesar.edu.cesaredu.ui.backend.seguranca;

import java.util.List;
import java.util.Objects;

import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCurso;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.ProgressoAulaAutorizacoes;
import cesar.edu.cesaredu.dominio.cesaredu.prova.Prova;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.ui.seguranca.AutenticacaoRecursoAbstrato;

public class AutenticacaoRecurso extends AutenticacaoRecursoAbstrato {
	private final List<String> autorizacoes;
	private final AgregadoAutorizacoes<Prova> prova;
	private final AgregadoAutorizacoes<MatriculaCurso> matriculaCurso;
	private final ProgressoAulaAutorizacoes progressoAula;

	public AutenticacaoRecurso(String usuario, List<String> autorizacoes, AgregadoAutorizacoes<Prova> prova,
			AgregadoAutorizacoes<MatriculaCurso> matriculaCurso, ProgressoAulaAutorizacoes progressoAula) {
		super(usuario);
		this.autorizacoes = List.copyOf(Objects.requireNonNull(autorizacoes));
		this.prova = Objects.requireNonNull(prova);
		this.matriculaCurso = Objects.requireNonNull(matriculaCurso);
		this.progressoAula = Objects.requireNonNull(progressoAula);
	}

	public List<String> getAutorizacoes() { return autorizacoes; }

	public AgregadoAutorizacoes<Prova> getProva() { return prova; }
	public AgregadoAutorizacoes<MatriculaCurso> getMatriculaCurso() { return matriculaCurso; }
	public ProgressoAulaAutorizacoes getProgressoAula() { return progressoAula; }
}
