package cesar.edu.cesaredu.dominio.cesaredu.prova.spi;

import java.util.Optional;

import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.prova.Prova;
import cesar.edu.cesaredu.dominio.cesaredu.prova.ProvaIdentificador;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IProvaRepositorio extends IAgregadoRepositorio<ProvaIdentificador, Prova> {
	/** Verifica se o curso possui prova, desconsiderando a prova de identificador informado, se houver. */
	boolean existePorCurso(CursoIdentificador curso, Optional<ProvaIdentificador> identificadorIgnorado);

	/** A prova do curso, que o servidor responde (MIRCIO-F1 RN7). */
	Prova buscarPorCurso(CursoIdentificador curso) throws AgregadoInexistenteExcecao;
}
