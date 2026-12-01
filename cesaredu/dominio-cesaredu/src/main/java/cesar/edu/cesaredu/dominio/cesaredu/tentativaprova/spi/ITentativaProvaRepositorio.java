package cesar.edu.cesaredu.dominio.cesaredu.tentativaprova.spi;

import java.util.List;

import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.tentativaprova.TentativaProva;
import cesar.edu.cesaredu.dominio.cesaredu.tentativaprova.TentativaProvaIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface ITentativaProvaRepositorio extends IAgregadoRepositorio<TentativaProvaIdentificador, TentativaProva> {
	/** Quantidade de tentativas já registradas na matrícula, para numerar a próxima (MIRCIO-F1 RN7). */
	int contarPorMatricula(MatriculaCursoIdentificador matricula);

	/** Tentativas da matrícula, da primeira à última. */
	List<TentativaProva> listarPorMatricula(MatriculaCursoIdentificador matricula);
}
