package cesar.edu.cesaredu.aplicacao.cesaredu.material;

import org.jspecify.annotations.Nullable;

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
	/** Nome original do arquivo; ausente para link externo e vídeo complementar. */
	@Nullable String getNomeArquivo();
	/** Tamanho do arquivo em bytes; ausente para link externo e vídeo complementar. */
	@Nullable Long getTamanhoBytes();
}
