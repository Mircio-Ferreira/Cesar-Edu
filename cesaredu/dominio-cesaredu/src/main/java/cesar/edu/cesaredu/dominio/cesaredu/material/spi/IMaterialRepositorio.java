package cesar.edu.cesaredu.dominio.cesaredu.material.spi;

import cesar.edu.cesaredu.dominio.cesaredu.material.Material;
import cesar.edu.cesaredu.dominio.cesaredu.material.MaterialIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IMaterialRepositorio extends IAgregadoRepositorio<MaterialIdentificador, Material> {
}
