package cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso;

import cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso.spi.IMatriculaCursoAplicacaoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCurso;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCursoServico;
import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

public final class MatriculaCursoAplicacaoServico extends
		AgregadoAplicacaoServicoAbstrato<MatriculaCursoIdentificador, MatriculaCurso, AgregadoAutorizacoes<MatriculaCurso>, MatriculaCursoProjecao, MatriculaCursoConsulta> {
	public MatriculaCursoAplicacaoServico(IMatriculaCursoAplicacaoRepositorio repositorio,
			MatriculaCursoServico servico) {
		super(repositorio, servico);
	}
}
