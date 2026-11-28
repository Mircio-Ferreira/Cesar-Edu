package cesar.edu.cesaredu.aplicacao.cesaredu.material.spi;

import cesar.edu.cesaredu.aplicacao.cesaredu.material.ArquivoMaterialConteudo;

public interface IArquivoMaterialArmazenamento {
	String armazenar(ArquivoMaterialConteudo arquivo);
	ArquivoMaterialConteudo buscar(String referencia);
	void excluir(String referencia);
}
