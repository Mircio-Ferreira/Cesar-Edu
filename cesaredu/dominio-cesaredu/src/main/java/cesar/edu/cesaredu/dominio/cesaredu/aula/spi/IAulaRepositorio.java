package cesar.edu.cesaredu.dominio.cesaredu.aula.spi;

import java.util.Optional;
import cesar.edu.cesaredu.dominio.cesaredu.aula.Aula;
import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.modulo.ModuloIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IAulaRepositorio extends IAgregadoRepositorio<AulaIdentificador, Aula> {
	boolean possuiProgresso(AulaIdentificador identificador);
	boolean existePosicao(ModuloIdentificador modulo, int posicao, Optional<AulaIdentificador> ignorar);
}
