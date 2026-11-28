package cesar.edu.cesaredu.aplicacao.cesaredu.material;

import java.util.Objects;
import java.util.Optional;
import org.apache.commons.lang3.Validate;
import cesar.edu.cesaredu.aplicacao.cesaredu.material.spi.IArquivoMaterialArmazenamento;
import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaServico;
import cesar.edu.cesaredu.dominio.cesaredu.material.MaterialIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.material.MaterialServico;
import cesar.edu.cesaredu.dominio.cesaredu.material.TipoMaterial;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

public final class MaterialArquivoServico {
	public static final int TAMANHO_MAXIMO = 10 * 1024 * 1024;
	private final IArquivoMaterialArmazenamento armazenamento;
	private final AulaServico aulaServico;
	private final MaterialServico materialServico;
	public MaterialArquivoServico(IArquivoMaterialArmazenamento armazenamento, AulaServico aulaServico, MaterialServico materialServico) {
		this.armazenamento = Objects.requireNonNull(armazenamento); this.aulaServico = Objects.requireNonNull(aulaServico); this.materialServico = Objects.requireNonNull(materialServico);
	}
	public String armazenar(AulaIdentificador aula, ArquivoMaterialConteudo arquivo) {
		Objects.requireNonNull(aula); Objects.requireNonNull(arquivo);
		if (!aulaServico.criarAutorizacoes(Optional.of(aula)).getAlterar()) throw new NaoAutorizadoExcecao("Ação não autorizada");
		Validate.notBlank(arquivo.getNomeOriginal(), "Nome do arquivo em branco");
		Validate.isTrue(arquivo.getConteudo().length > 0 && arquivo.getConteudo().length <= TAMANHO_MAXIMO, "Arquivo deve possuir entre 1 byte e 10 MB");
		return armazenamento.armazenar(arquivo);
	}
	public ArquivoMaterialConteudo buscar(MaterialIdentificador material) {
		var agregado = materialServico.buscar(Objects.requireNonNull(material));
		Validate.isTrue(agregado.getTipo() == TipoMaterial.ARQUIVO, "Material não é um arquivo");
		return armazenamento.buscar(agregado.getReferencia());
	}
}
