package cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso.spi;

import cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso.CursoDisponivelConsulta;
import cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso.CursoDisponivelProjecao;
import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;

public interface ICursoDisponivelAplicacaoRepositorio
		extends IAgregadoAplicacaoRepositorio<CursoDisponivelProjecao, CursoDisponivelConsulta> {
}
