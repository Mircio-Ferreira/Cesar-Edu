package cesar.edu.cesaredu.aplicacao.cesaredu.material;

import cesar.edu.cesaredu.dominio.cesaredu.material.Material;
import cesar.edu.cesaredu.dominio.cesaredu.material.TipoMaterial;
import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

public interface MaterialProjecao extends IProjecao<Material> {
	Long getIdentificador();
	Long getAula();
	String getTitulo();
	String getDescricao();
	TipoMaterial getTipo();
	String getReferencia();
}
