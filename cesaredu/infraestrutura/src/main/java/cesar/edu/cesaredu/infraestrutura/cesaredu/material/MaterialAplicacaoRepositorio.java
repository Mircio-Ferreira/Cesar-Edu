package cesar.edu.cesaredu.infraestrutura.cesaredu.material;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import cesar.edu.cesaredu.aplicacao.cesaredu.material.MaterialConsulta;
import cesar.edu.cesaredu.aplicacao.cesaredu.material.MaterialOrdenacao;
import cesar.edu.cesaredu.aplicacao.cesaredu.material.MaterialProjecao;
import cesar.edu.cesaredu.aplicacao.cesaredu.material.spi.IMaterialAplicacaoRepositorio;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

public final class MaterialAplicacaoRepositorio extends AgregadoAplicacaoRepositorioAbstrato<MaterialProjecao, MaterialOrdenacao, MaterialConsulta> implements IMaterialAplicacaoRepositorio {
	private final MaterialJpaRepositorio repositorio;
	public MaterialAplicacaoRepositorio(MaterialJpaRepositorio repositorio) { this.repositorio = repositorio; }
	@Override protected Page<MaterialProjecao> pesquisar(MaterialConsulta consulta, Pageable pagina) {
		return repositorio.pesquisar(consulta.getAula().map(id -> Long.valueOf(id.toString())).orElse(null), paraLike(consulta.getTitulo()), consulta.getTipo().orElse(null), pagina);
	}
	@Override protected String paraPropriedadeOrdenacao(MaterialOrdenacao ordenacao) { return switch (ordenacao) { case TITULO -> "titulo"; case TIPO -> "tipo"; }; }
}
