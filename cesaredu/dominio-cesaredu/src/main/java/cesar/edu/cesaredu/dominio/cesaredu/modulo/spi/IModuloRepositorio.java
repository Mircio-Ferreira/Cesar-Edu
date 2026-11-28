package cesar.edu.cesaredu.dominio.cesaredu.modulo.spi;

import java.util.Optional;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.modulo.Modulo;
import cesar.edu.cesaredu.dominio.cesaredu.modulo.ModuloIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IModuloRepositorio extends IAgregadoRepositorio<ModuloIdentificador, Modulo> {
	boolean existeAula(ModuloIdentificador identificador);
	boolean existePosicao(CursoIdentificador curso, int posicao, Optional<ModuloIdentificador> ignorar);
}
