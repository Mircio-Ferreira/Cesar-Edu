package cesar.edu.cesaredu.infraestrutura.cesaredu.matriculacurso;

import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso.MatriculaCursoConsulta;
import cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso.MatriculaCursoOrdenacao;
import cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso.MatriculaCursoProjecao;
import cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso.spi.IMatriculaCursoAplicacaoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.aula.SituacaoAula;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

public final class MatriculaCursoAplicacaoRepositorio
		extends AgregadoAplicacaoRepositorioAbstrato<MatriculaCursoProjecao, MatriculaCursoOrdenacao, MatriculaCursoConsulta>
		implements IMatriculaCursoAplicacaoRepositorio {
	private final MatriculaCursoJpaRepositorio repositorioJpa;
	private final ISegurancaServico segurancaServico;

	public MatriculaCursoAplicacaoRepositorio(MatriculaCursoJpaRepositorio repositorioJpa,
			ISegurancaServico segurancaServico) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
	}

	@Override
	protected Page<MatriculaCursoProjecao> pesquisar(MatriculaCursoConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);
		// "Meus cursos": cada aluno enxerga apenas as próprias matrículas.
		var servidor = segurancaServico.getUsuario();
		return repositorioJpa.pesquisar(servidor, paraLike(consulta.getCursoTitulo()), SituacaoAula.ATIVA, pageable);
	}

	@Override
	protected String paraPropriedadeOrdenacao(MatriculaCursoOrdenacao ordenacao) {
		Objects.requireNonNull(ordenacao);
		return switch (ordenacao) {
		case CURSO_TITULO -> "c.titulo";
		case PERCENTUAL_CONCLUSAO -> "m.percentualConclusao";
		};
	}
}
