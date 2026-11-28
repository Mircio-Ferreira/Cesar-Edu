package cesar.edu.cesaredu.infraestrutura.cesaredu.material;

import java.util.UUID;
import org.springframework.stereotype.Repository;
import cesar.edu.cesaredu.aplicacao.cesaredu.material.ArquivoMaterialConteudo;
import cesar.edu.cesaredu.aplicacao.cesaredu.material.spi.IArquivoMaterialArmazenamento;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;

@Repository
public class ArquivoMaterialArmazenamento implements IArquivoMaterialArmazenamento {
	private final ArquivoMaterialJpaRepositorio repositorio;
	public ArquivoMaterialArmazenamento(ArquivoMaterialJpaRepositorio repositorio) { this.repositorio = repositorio; }
	@Override public String armazenar(ArquivoMaterialConteudo arquivo) {
		var identificador = UUID.randomUUID().toString();
		repositorio.save(new ArquivoMaterialJpa(identificador, arquivo.getNomeOriginal(), arquivo.getTipoMidia(), arquivo.getConteudo()));
		return identificador;
	}
	@Override public ArquivoMaterialConteudo buscar(String referencia) {
		var arquivo = repositorio.findById(referencia).orElseThrow(() -> new AgregadoInexistenteExcecao("Arquivo do material não encontrado"));
		return new ArquivoMaterialConteudo(arquivo.getNomeOriginal(), arquivo.getTipoMidia(), arquivo.getConteudo());
	}
	@Override public void excluir(String referencia) { repositorio.deleteById(referencia); }
}
