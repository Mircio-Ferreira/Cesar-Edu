package cesar.edu.cesaredu.infraestrutura.cesaredu.aula;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import cesar.edu.cesaredu.aplicacao.cesaredu.aula.AulaConsulta;
import cesar.edu.cesaredu.aplicacao.cesaredu.aula.AulaOrdenacao;
import cesar.edu.cesaredu.aplicacao.cesaredu.aula.AulaProjecao;
import cesar.edu.cesaredu.aplicacao.cesaredu.aula.spi.IAulaAplicacaoRepositorio;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

public final class AulaAplicacaoRepositorio extends AgregadoAplicacaoRepositorioAbstrato<AulaProjecao, AulaOrdenacao, AulaConsulta> implements IAulaAplicacaoRepositorio {
	private final AulaJpaRepositorio repositorio;
	public AulaAplicacaoRepositorio(AulaJpaRepositorio repositorio) { this.repositorio = repositorio; }
	@Override protected Page<AulaProjecao> pesquisar(AulaConsulta consulta, Pageable pagina) {
		return repositorio.pesquisar(consulta.getModulo().map(id -> Long.valueOf(id.toString())).orElse(null), paraLike(consulta.getTitulo()), consulta.getSituacao().orElse(null), pagina);
	}
	@Override protected String paraPropriedadeOrdenacao(AulaOrdenacao ordenacao) { return switch (ordenacao) { case POSICAO -> "posicao"; case TITULO -> "titulo"; }; }
}
