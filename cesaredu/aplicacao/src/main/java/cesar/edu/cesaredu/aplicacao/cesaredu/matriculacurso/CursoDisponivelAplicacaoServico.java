package cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso;

import cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso.spi.ICursoDisponivelAplicacaoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCurso;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCursoServico;
import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

/** Cursos que o aluno ainda pode iniciar. A autorização é a mesma de consultar matrículas: só o aluno. */
public final class CursoDisponivelAplicacaoServico extends
		AgregadoAplicacaoServicoAbstrato<MatriculaCursoIdentificador, MatriculaCurso, AgregadoAutorizacoes<MatriculaCurso>, CursoDisponivelProjecao, CursoDisponivelConsulta> {
	public CursoDisponivelAplicacaoServico(ICursoDisponivelAplicacaoRepositorio repositorio,
			MatriculaCursoServico servico) {
		super(repositorio, servico);
	}
}
