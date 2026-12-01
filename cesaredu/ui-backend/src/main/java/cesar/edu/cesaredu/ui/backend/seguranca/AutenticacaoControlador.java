package cesar.edu.cesaredu.ui.backend.seguranca;

import java.util.Objects;
import java.util.Optional;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cesar.edu.cesaredu.aplicacao.cesaredu.perfil.PerfilAplicacaoServico;
import cesar.edu.cesaredu.dominio.cesaredu.aviso.AvisoServico;
import cesar.edu.cesaredu.dominio.cesaredu.comentario.ComentarioServico;
import cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha.MatriculaTrilhaServico;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCursoServico;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.ProgressoAulaServico;
import cesar.edu.cesaredu.dominio.cesaredu.professor.ProfessorServico;
import cesar.edu.cesaredu.dominio.cesaredu.prova.ProvaServico;
import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.SolicitacaoAcessoTrilhaServico;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.spi.IUsuarioRepositorio;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.ui.Backend;
import dev.sauloaraujo.d5.framework.ui.seguranca.AutenticacaoControladorAbstrato;

@RestController
@RequestMapping(Backend.PREFIXO + "autenticacao")
public class AutenticacaoControlador extends AutenticacaoControladorAbstrato {
	private final ProvaServico provaServico;
	private final ProfessorServico professorServico;
	private final MatriculaTrilhaServico matriculaTrilhaServico;
	private final SolicitacaoAcessoTrilhaServico solicitacaoAcessoTrilhaServico;
	private final IUsuarioRepositorio usuarioRepositorio;
	private final MatriculaCursoServico matriculaCursoServico;
	private final ProgressoAulaServico progressoAulaServico;
	private final ComentarioServico comentarioServico;
	private final AvisoServico avisoServico;
	private final PerfilAplicacaoServico perfilServico;

	public AutenticacaoControlador(ISegurancaServico segurancaServico, ProvaServico provaServico,
			ProfessorServico professorServico, MatriculaTrilhaServico matriculaTrilhaServico,
			SolicitacaoAcessoTrilhaServico solicitacaoAcessoTrilhaServico,
			IUsuarioRepositorio usuarioRepositorio, MatriculaCursoServico matriculaCursoServico,
			ProgressoAulaServico progressoAulaServico, ComentarioServico comentarioServico, AvisoServico avisoServico,
			PerfilAplicacaoServico perfilServico) {
		super(segurancaServico);
		this.provaServico = Objects.requireNonNull(provaServico);
		this.professorServico = Objects.requireNonNull(professorServico);
		this.matriculaTrilhaServico = Objects.requireNonNull(matriculaTrilhaServico);
		this.solicitacaoAcessoTrilhaServico = Objects.requireNonNull(solicitacaoAcessoTrilhaServico);
		this.usuarioRepositorio = Objects.requireNonNull(usuarioRepositorio);
		this.matriculaCursoServico = Objects.requireNonNull(matriculaCursoServico);
		this.progressoAulaServico = Objects.requireNonNull(progressoAulaServico);
		this.comentarioServico = Objects.requireNonNull(comentarioServico);
		this.avisoServico = Objects.requireNonNull(avisoServico);
		this.perfilServico = Objects.requireNonNull(perfilServico);
	}

	@Override
	protected AutenticacaoRecurso recurso() {
		var prova = provaServico.criarAutorizacoes(Optional.empty());
		var professor = professorServico.criarAutorizacoes(Optional.empty());
		var matricula = matriculaTrilhaServico.criarAutorizacoes(Optional.empty());
		var solicitacao = solicitacaoAcessoTrilhaServico.criarAutorizacoes(Optional.empty());
		var matriculaCurso = matriculaCursoServico.criarAutorizacoes(Optional.empty());
		var progressoAula = progressoAulaServico.criarAutorizacoes(Optional.empty());
		var comentario = comentarioServico.criarAutorizacoes(Optional.empty());
		var aviso = avisoServico.criarAutorizacoes(Optional.empty());
		var usuario = new UsuarioIdentificador(segurancaServico.getUsuario());
		var alteracaoPendente = usuarioRepositorio.existePorIdentificador(usuario)
				&& usuarioRepositorio.buscarPorIdentificador(usuario).isAlteracaoCredencialPendente();
		return new AutenticacaoRecurso(segurancaServico.getUsuario(), segurancaServico.getAutorizacoes(), prova,
				professor, matricula, solicitacao, matriculaCurso, progressoAula, comentario, aviso, alteracaoPendente,
				perfilServico.meuPerfil());
	}
}
