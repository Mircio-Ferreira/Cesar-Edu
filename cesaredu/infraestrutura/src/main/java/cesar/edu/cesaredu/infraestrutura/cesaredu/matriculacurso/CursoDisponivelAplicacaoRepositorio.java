package cesar.edu.cesaredu.infraestrutura.cesaredu.matriculacurso;

import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso.CursoDisponivelConsulta;
import cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso.CursoDisponivelOrdenacao;
import cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso.CursoDisponivelProjecao;
import cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso.spi.ICursoDisponivelAplicacaoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.aula.SituacaoAula;
import cesar.edu.cesaredu.dominio.cesaredu.curso.SituacaoCurso;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

public final class CursoDisponivelAplicacaoRepositorio extends
		AgregadoAplicacaoRepositorioAbstrato<CursoDisponivelProjecao, CursoDisponivelOrdenacao, CursoDisponivelConsulta>
		implements ICursoDisponivelAplicacaoRepositorio {
	private final MatriculaCursoJpaRepositorio repositorioJpa;
	private final ISegurancaServico segurancaServico;

	public CursoDisponivelAplicacaoRepositorio(MatriculaCursoJpaRepositorio repositorioJpa,
			ISegurancaServico segurancaServico) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
	}

	@Override
	protected Page<CursoDisponivelProjecao> pesquisar(CursoDisponivelConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);
		// Só cursos publicados, e só os que o aluno autenticado ainda não iniciou.
		return repositorioJpa.pesquisarDisponiveis(segurancaServico.getUsuario(), paraLike(consulta.getTitulo()),
				SituacaoCurso.PUBLICADO, SituacaoAula.ATIVA, pageable);
	}

	@Override
	protected String paraPropriedadeOrdenacao(CursoDisponivelOrdenacao ordenacao) {
		Objects.requireNonNull(ordenacao);
		return switch (ordenacao) {
		case TITULO -> "c.titulo";
		};
	}
}
