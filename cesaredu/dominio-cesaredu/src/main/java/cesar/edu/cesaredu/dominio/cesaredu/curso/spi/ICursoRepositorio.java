package cesar.edu.cesaredu.dominio.cesaredu.curso.spi;

import cesar.edu.cesaredu.dominio.cesaredu.curso.Curso;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface ICursoRepositorio extends IAgregadoRepositorio<CursoIdentificador, Curso> {
	boolean possuiHistorico(CursoIdentificador identificador);
	boolean servidorPossuiAcesso(CursoIdentificador identificador, String servidor);
}
