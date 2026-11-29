package cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.spi;

import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCurso;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IMatriculaCursoRepositorio extends IAgregadoRepositorio<MatriculaCursoIdentificador, MatriculaCurso> {
	/** Verifica se o servidor possui matrícula no curso, em qualquer situação (RN4). */
	boolean existePorServidorECurso(UsuarioIdentificador servidor, CursoIdentificador curso);

	MatriculaCurso buscarPorServidorECurso(UsuarioIdentificador servidor, CursoIdentificador curso)
			throws AgregadoInexistenteExcecao;
}
