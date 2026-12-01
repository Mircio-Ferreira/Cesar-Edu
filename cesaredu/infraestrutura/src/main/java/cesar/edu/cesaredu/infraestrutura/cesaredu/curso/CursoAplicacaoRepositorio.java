package cesar.edu.cesaredu.infraestrutura.cesaredu.curso;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import cesar.edu.cesaredu.aplicacao.cesaredu.curso.CursoConsulta;
import cesar.edu.cesaredu.aplicacao.cesaredu.curso.CursoOrdenacao;
import cesar.edu.cesaredu.aplicacao.cesaredu.curso.CursoProjecao;
import cesar.edu.cesaredu.aplicacao.cesaredu.curso.spi.ICursoAplicacaoRepositorio;
import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.dominio.cesaredu.curso.SituacaoCurso;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

public final class CursoAplicacaoRepositorio extends AgregadoAplicacaoRepositorioAbstrato<CursoProjecao, CursoOrdenacao, CursoConsulta>
		implements ICursoAplicacaoRepositorio {
	private final CursoJpaRepositorio repositorio;
	private final ISegurancaServico seguranca;
	public CursoAplicacaoRepositorio(CursoJpaRepositorio repositorio, ISegurancaServico seguranca) { this.repositorio = repositorio; this.seguranca = seguranca; }
	@Override protected Page<CursoProjecao> pesquisar(CursoConsulta consulta, Pageable pagina) {
		var gestor = seguranca.possuiAutorizacao(Autorizacao.GESTOR.name());
		var professor = seguranca.possuiAutorizacao(Autorizacao.PROFESSOR.name());
		var filtroProfessor = gestor ? consulta.getProfessorResponsavel().orElse(null) : professor ? seguranca.getUsuario() : null;
		var filtroSituacao = gestor || professor ? consulta.getSituacao().orElse(null) : SituacaoCurso.PUBLICADO;
		var filtroServidor = gestor || professor ? null : seguranca.getUsuario();
		return repositorio.pesquisar(consulta.getIdentificador().map(id -> Long.valueOf(id.toString())).orElse(null), paraLike(consulta.getTitulo()), filtroSituacao, filtroProfessor, filtroServidor, pagina);
	}
	@Override protected String paraPropriedadeOrdenacao(CursoOrdenacao ordenacao) {
		return switch (ordenacao) { case TITULO -> "titulo"; case SITUACAO -> "situacao"; };
	}
}
