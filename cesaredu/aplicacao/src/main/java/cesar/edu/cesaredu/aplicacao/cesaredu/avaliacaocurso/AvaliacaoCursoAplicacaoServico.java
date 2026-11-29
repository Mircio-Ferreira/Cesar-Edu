package cesar.edu.cesaredu.aplicacao.cesaredu.avaliacaocurso;

import java.util.Objects;

import cesar.edu.cesaredu.dominio.cesaredu.avaliacaocurso.spi.IAvaliacaoCursoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.spi.IMatriculaCursoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.resumoavaliacaocurso.spi.IResumoAvaliacaoCursoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/** Consulta, sem alterar nada, a média do curso e a avaliação do aluno autenticado (AMANDA-F3). */
public final class AvaliacaoCursoAplicacaoServico {
	private final ISegurancaServico segurancaServico;
	private final IAvaliacaoCursoRepositorio avaliacaoRepositorio;
	private final IMatriculaCursoRepositorio matriculaRepositorio;
	private final IResumoAvaliacaoCursoRepositorio resumoRepositorio;

	public AvaliacaoCursoAplicacaoServico(ISegurancaServico segurancaServico,
			IAvaliacaoCursoRepositorio avaliacaoRepositorio, IMatriculaCursoRepositorio matriculaRepositorio,
			IResumoAvaliacaoCursoRepositorio resumoRepositorio) {
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
		this.avaliacaoRepositorio = Objects.requireNonNull(avaliacaoRepositorio);
		this.matriculaRepositorio = Objects.requireNonNull(matriculaRepositorio);
		this.resumoRepositorio = Objects.requireNonNull(resumoRepositorio);
	}

	/** Média e total do curso; sem nenhuma avaliação, média 0 e total 0. */
	public ResumoAvaliacaoProjecao resumo(CursoIdentificador curso) {
		Objects.requireNonNull(curso);
		if (!resumoRepositorio.existePorCurso(curso)) {
			return new ResumoAvaliacaoProjecao(0, 0);
		}
		var resumo = resumoRepositorio.buscarPorCurso(curso);
		return new ResumoAvaliacaoProjecao(resumo.getMedia(), resumo.getTotal());
	}

	/** Avaliação do aluno autenticado para o curso, ou "não avaliada" quando não há matrícula ou avaliação. */
	public MinhaAvaliacaoProjecao minha(CursoIdentificador curso) {
		Objects.requireNonNull(curso);
		var servidor = new UsuarioIdentificador(segurancaServico.getUsuario());
		if (!matriculaRepositorio.existePorServidorECurso(servidor, curso)) {
			return MinhaAvaliacaoProjecao.naoAvaliada();
		}
		var matricula = matriculaRepositorio.buscarPorServidorECurso(servidor, curso).getIdentificador().orElseThrow();
		if (!avaliacaoRepositorio.existePorMatricula(matricula)) {
			return MinhaAvaliacaoProjecao.naoAvaliada();
		}
		var avaliacao = avaliacaoRepositorio.buscarPorMatricula(matricula);
		return new MinhaAvaliacaoProjecao(true, avaliacao.getNota(), avaliacao.getComentario().orElse(null));
	}
}
