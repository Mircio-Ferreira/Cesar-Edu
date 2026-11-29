package cesar.edu.cesaredu.dominio.cesaredu.logestudo.spi;

import java.time.LocalDate;
import java.util.List;

import cesar.edu.cesaredu.dominio.cesaredu.logestudo.LogEstudo;
import cesar.edu.cesaredu.dominio.cesaredu.logestudo.LogEstudoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface ILogEstudoRepositorio extends IAgregadoRepositorio<LogEstudoIdentificador, LogEstudo> {
	boolean existePorServidorEData(UsuarioIdentificador servidor, LocalDate data);

	/** Datas em que o servidor estudou, usadas para calcular a sequência de estudo. */
	List<LocalDate> listarDatas(UsuarioIdentificador servidor);
}
