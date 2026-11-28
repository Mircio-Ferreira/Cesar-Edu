package cesar.edu.cesaredu.infraestrutura.cesaredu.modulo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import cesar.edu.cesaredu.aplicacao.cesaredu.modulo.ModuloConsulta;
import cesar.edu.cesaredu.aplicacao.cesaredu.modulo.ModuloOrdenacao;
import cesar.edu.cesaredu.aplicacao.cesaredu.modulo.ModuloProjecao;
import cesar.edu.cesaredu.aplicacao.cesaredu.modulo.spi.IModuloAplicacaoRepositorio;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

public final class ModuloAplicacaoRepositorio extends AgregadoAplicacaoRepositorioAbstrato<ModuloProjecao, ModuloOrdenacao, ModuloConsulta>
		implements IModuloAplicacaoRepositorio {
	private final ModuloJpaRepositorio repositorio;
	public ModuloAplicacaoRepositorio(ModuloJpaRepositorio repositorio) { this.repositorio = repositorio; }
	@Override protected Page<ModuloProjecao> pesquisar(ModuloConsulta consulta, Pageable pagina) {
		return repositorio.pesquisar(consulta.getCurso().map(id -> Long.valueOf(id.toString())).orElse(null), paraLike(consulta.getTitulo()), pagina);
	}
	@Override protected String paraPropriedadeOrdenacao(ModuloOrdenacao ordenacao) { return switch (ordenacao) { case POSICAO -> "posicao"; case TITULO -> "titulo"; }; }
}
