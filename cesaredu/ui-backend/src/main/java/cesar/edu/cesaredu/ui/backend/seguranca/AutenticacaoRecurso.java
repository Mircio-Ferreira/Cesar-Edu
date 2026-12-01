package cesar.edu.cesaredu.ui.backend.seguranca;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import cesar.edu.cesaredu.aplicacao.cesaredu.perfil.PerfilProjecao;
import cesar.edu.cesaredu.dominio.cesaredu.aviso.Aviso;
import cesar.edu.cesaredu.dominio.cesaredu.comentario.Comentario;
import cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha.MatriculaTrilha;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCurso;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.ProgressoAulaAutorizacoes;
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
	private final AgregadoAutorizacoes<MatriculaCurso> matriculaCurso;
	private final ProgressoAulaAutorizacoes progressoAula;
	private final AgregadoAutorizacoes<Comentario> comentario;
	private final AgregadoAutorizacoes<Aviso> aviso;
	private final PerfilProjecao perfil;

	public AutenticacaoRecurso(String usuario, List<String> autorizacoes, AgregadoAutorizacoes<Prova> prova,
			AgregadoAutorizacoes<Professor> professor, AgregadoAutorizacoes<MatriculaTrilha> matriculaTrilha,
			AgregadoAutorizacoes<SolicitacaoAcessoTrilha> solicitacaoAcessoTrilha,
			AgregadoAutorizacoes<MatriculaCurso> matriculaCurso, ProgressoAulaAutorizacoes progressoAula,
			AgregadoAutorizacoes<Comentario> comentario, AgregadoAutorizacoes<Aviso> aviso,
			boolean alteracaoCredencialPendente, PerfilProjecao perfil) {
		super(usuario);
		this.autorizacoes = List.copyOf(Objects.requireNonNull(autorizacoes));
		this.prova = Objects.requireNonNull(prova);
		this.professor = Objects.requireNonNull(professor);
		this.matriculaTrilha = Objects.requireNonNull(matriculaTrilha);
		this.solicitacaoAcessoTrilha = Objects.requireNonNull(solicitacaoAcessoTrilha);
		this.alteracaoCredencialPendente = alteracaoCredencialPendente;
		this.matriculaCurso = Objects.requireNonNull(matriculaCurso);
		this.progressoAula = Objects.requireNonNull(progressoAula);
		this.comentario = Objects.requireNonNull(comentario);
		this.aviso = Objects.requireNonNull(aviso);
		this.perfil = Objects.requireNonNull(perfil);
	}

	public List<String> getAutorizacoes() { return autorizacoes; }

	public AgregadoAutorizacoes<Prova> getProva() { return prova; }
	public AgregadoAutorizacoes<Professor> getProfessor() { return professor; }

	public AgregadoAutorizacoes<MatriculaTrilha> getMatriculaTrilha() { return matriculaTrilha; }

	public AgregadoAutorizacoes<SolicitacaoAcessoTrilha> getSolicitacaoAcessoTrilha() {
		return solicitacaoAcessoTrilha;
	}

	public boolean isAlteracaoCredencialPendente() { return alteracaoCredencialPendente; }

	public AgregadoAutorizacoes<MatriculaCurso> getMatriculaCurso() { return matriculaCurso; }
	public ProgressoAulaAutorizacoes getProgressoAula() { return progressoAula; }
	public AgregadoAutorizacoes<Comentario> getComentario() { return comentario; }
	public AgregadoAutorizacoes<Aviso> getAviso() { return aviso; }

	/** Nome da conta; ausente para as contas de demonstração, que não têm cadastro. */
	public Optional<String> getNome() { return perfil.nome(); }
	/** Trilha do vínculo de professor; ausente para quem não é professor vinculado. */
	public Optional<String> getTrilha() { return perfil.trilha(); }
}
