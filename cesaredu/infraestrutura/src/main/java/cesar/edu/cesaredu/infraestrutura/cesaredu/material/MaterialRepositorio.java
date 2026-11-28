package cesar.edu.cesaredu.infraestrutura.cesaredu.material;

import java.util.Optional;
import cesar.edu.cesaredu.aplicacao.cesaredu.material.spi.IArquivoMaterialArmazenamento;
import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.material.Material;
import cesar.edu.cesaredu.dominio.cesaredu.material.MaterialIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.material.MaterialServico;
import cesar.edu.cesaredu.dominio.cesaredu.material.TipoMaterial;
import cesar.edu.cesaredu.dominio.cesaredu.material.spi.IMaterialRepositorio;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public final class MaterialRepositorio extends AgregadoRepositorioAbstrato<MaterialIdentificador, Material, Long, MaterialJpa> implements IMaterialRepositorio {
	private final IArquivoMaterialArmazenamento armazenamento;
	public MaterialRepositorio(MaterialJpaRepositorio repositorio, IArquivoMaterialArmazenamento armazenamento) { super(repositorio, MaterialServico.IDENTIFICADOR_INEXISTENTE_MODELO); this.armazenamento = armazenamento; }
	@Override protected MaterialJpa paraJpa(Material material) {
		return new MaterialJpa(material.getIdentificador().map(this::paraIdentificadorJpa).orElse(null), Long.valueOf(material.getAula().toString()), material.getTitulo(), material.getDescricao(), material.getTipo(), material.getReferencia());
	}
	@Override protected Material paraAgregado(MaterialJpa jpa) {
		return new Material(Optional.of(new MaterialIdentificador(jpa.getIdentificador().toString())), new AulaIdentificador(jpa.getAula().toString()), jpa.getTitulo(), jpa.getDescricao(), jpa.getTipo(), jpa.getReferencia());
	}
	@Override protected Long paraIdentificadorJpa(MaterialIdentificador id) { return Long.valueOf(id.toString()); }
	@Override public void alterar(Material material) {
		var anterior = buscarPorIdentificador(material.getIdentificador().orElseThrow());
		super.alterar(material);
		if (anterior.getTipo() == TipoMaterial.ARQUIVO && !anterior.getReferencia().equals(material.getReferencia())) armazenamento.excluir(anterior.getReferencia());
	}
	@Override public void excluir(MaterialIdentificador identificador) {
		var anterior = buscarPorIdentificador(identificador);
		super.excluir(identificador);
		if (anterior.getTipo() == TipoMaterial.ARQUIVO) armazenamento.excluir(anterior.getReferencia());
	}
}
