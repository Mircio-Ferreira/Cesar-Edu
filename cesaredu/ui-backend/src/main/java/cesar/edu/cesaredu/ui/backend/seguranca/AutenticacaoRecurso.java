package cesar.edu.cesaredu.ui.backend.seguranca;

import java.util.List;
import java.util.Objects;

import cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha.MatriculaTrilha;
import cesar.edu.cesaredu.dominio.cesaredu.professor.Professor;
import cesar.edu.cesaredu.dominio.cesaredu.prova.Prova;
import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.SolicitacaoAcessoTrilha;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.ui.seguranca.AutenticacaoRecursoAbstrato;

public class AutenticacaoRecurso extends AutenticacaoRecursoAbstrato {
	private final List<String> autorizacoes;
	private final AgregadoAutorizacoes<Prova> prova;
	private final AgregadoAutorizacoes<Professor> professor;
	private final AgregadoAutorizacoes<MatriculaTrilha> matriculaTrilha;
	private final AgregadoAutorizacoes<SolicitacaoAcessoTrilha> solicitacaoAcessoTrilha;
	private final boolean alteracaoCredencialPendente;

	public AutenticacaoRecurso(String usuario, List<String> autorizacoes, AgregadoAutorizacoes<Prova> prova,
			AgregadoAutorizacoes<Professor> professor, AgregadoAutorizacoes<MatriculaTrilha> matriculaTrilha,
			AgregadoAutorizacoes<SolicitacaoAcessoTrilha> solicitacaoAcessoTrilha,
			boolean alteracaoCredencialPendente) {
		super(usuario);
		this.autorizacoes = List.copyOf(Objects.requireNonNull(autorizacoes));
		this.prova = Objects.requireNonNull(prova);
		this.professor = Objects.requireNonNull(professor);
		this.matriculaTrilha = Objects.requireNonNull(matriculaTrilha);
		this.solicitacaoAcessoTrilha = Objects.requireNonNull(solicitacaoAcessoTrilha);
		this.alteracaoCredencialPendente = alteracaoCredencialPendente;
	}

	public List<String> getAutorizacoes() { return autorizacoes; }

	public AgregadoAutorizacoes<Prova> getProva() { return prova; }

	public AgregadoAutorizacoes<Professor> getProfessor() { return professor; }

	public AgregadoAutorizacoes<MatriculaTrilha> getMatriculaTrilha() { return matriculaTrilha; }

	public AgregadoAutorizacoes<SolicitacaoAcessoTrilha> getSolicitacaoAcessoTrilha() {
		return solicitacaoAcessoTrilha;
	}

	public boolean isAlteracaoCredencialPendente() { return alteracaoCredencialPendente; }
}
