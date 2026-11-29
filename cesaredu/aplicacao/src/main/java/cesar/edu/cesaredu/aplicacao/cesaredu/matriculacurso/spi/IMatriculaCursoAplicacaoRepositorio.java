package cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso.spi;

import cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso.MatriculaCursoConsulta;
import cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso.MatriculaCursoProjecao;
import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;

public interface IMatriculaCursoAplicacaoRepositorio
		extends IAgregadoAplicacaoRepositorio<MatriculaCursoProjecao, MatriculaCursoConsulta> {
}
