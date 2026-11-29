package cesar.edu.cesaredu.ui.backend.seguranca;

import java.util.Objects;
import java.util.Optional;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCursoServico;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.ProgressoAulaServico;
import cesar.edu.cesaredu.dominio.cesaredu.prova.ProvaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.ui.Backend;
import dev.sauloaraujo.d5.framework.ui.seguranca.AutenticacaoControladorAbstrato;

@RestController
@RequestMapping(Backend.PREFIXO + "autenticacao")
public class AutenticacaoControlador extends AutenticacaoControladorAbstrato {
	private final ProvaServico provaServico;
	private final MatriculaCursoServico matriculaCursoServico;
	private final ProgressoAulaServico progressoAulaServico;

	public AutenticacaoControlador(ISegurancaServico segurancaServico, ProvaServico provaServico,
			MatriculaCursoServico matriculaCursoServico, ProgressoAulaServico progressoAulaServico) {
		super(segurancaServico);
		this.provaServico = Objects.requireNonNull(provaServico);
		this.matriculaCursoServico = Objects.requireNonNull(matriculaCursoServico);
		this.progressoAulaServico = Objects.requireNonNull(progressoAulaServico);
	}

	@Override
	protected AutenticacaoRecurso recurso() {
		var prova = provaServico.criarAutorizacoes(Optional.empty());
		var matriculaCurso = matriculaCursoServico.criarAutorizacoes(Optional.empty());
		var progressoAula = progressoAulaServico.criarAutorizacoes(Optional.empty());
		return new AutenticacaoRecurso(segurancaServico.getUsuario(), segurancaServico.getAutorizacoes(), prova,
				matriculaCurso, progressoAula);
	}
}
