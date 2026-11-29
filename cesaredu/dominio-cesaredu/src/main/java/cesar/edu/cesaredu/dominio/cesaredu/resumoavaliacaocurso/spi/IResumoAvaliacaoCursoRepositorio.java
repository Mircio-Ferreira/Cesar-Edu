package cesar.edu.cesaredu.dominio.cesaredu.resumoavaliacaocurso.spi;

import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.resumoavaliacaocurso.ResumoAvaliacaoCurso;
import cesar.edu.cesaredu.dominio.cesaredu.resumoavaliacaocurso.ResumoAvaliacaoCursoIdentificador;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IResumoAvaliacaoCursoRepositorio
		extends IAgregadoRepositorio<ResumoAvaliacaoCursoIdentificador, ResumoAvaliacaoCurso> {
	boolean existePorCurso(CursoIdentificador curso);

	ResumoAvaliacaoCurso buscarPorCurso(CursoIdentificador curso) throws AgregadoInexistenteExcecao;
}
