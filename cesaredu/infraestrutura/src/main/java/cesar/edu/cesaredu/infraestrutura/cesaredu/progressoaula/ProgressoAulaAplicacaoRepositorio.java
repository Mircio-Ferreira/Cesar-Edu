package cesar.edu.cesaredu.infraestrutura.cesaredu.progressoaula;

import java.util.Objects;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import cesar.edu.cesaredu.aplicacao.cesaredu.progressoaula.ProgressoAulaConsulta;
import cesar.edu.cesaredu.aplicacao.cesaredu.progressoaula.ProgressoAulaOrdenacao;
import cesar.edu.cesaredu.aplicacao.cesaredu.progressoaula.ProgressoAulaProjecao;
import cesar.edu.cesaredu.aplicacao.cesaredu.progressoaula.spi.IProgressoAulaAplicacaoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.aula.SituacaoAula;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCurso;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.SituacaoMatricula;
import cesar.edu.cesaredu.infraestrutura.cesaredu.matriculacurso.MatriculaCursoJpaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

public final class ProgressoAulaAplicacaoRepositorio
		extends AgregadoAplicacaoRepositorioAbstrato<ProgressoAulaProjecao, ProgressoAulaOrdenacao, ProgressoAulaConsulta>
		implements IProgressoAulaAplicacaoRepositorio {
	public static final String CURSO_OBRIGATORIO = "O curso deve ser informado";

	private final ProgressoAulaJpaRepositorio repositorioJpa;
	private final MatriculaCursoJpaRepositorio matriculaRepositorioJpa;
	private final ISegurancaServico segurancaServico;

	public ProgressoAulaAplicacaoRepositorio(ProgressoAulaJpaRepositorio repositorioJpa,
			MatriculaCursoJpaRepositorio matriculaRepositorioJpa, ISegurancaServico segurancaServico) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.matriculaRepositorioJpa = Objects.requireNonNull(matriculaRepositorioJpa);
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
	}

	@Override
	protected Page<ProgressoAulaProjecao> pesquisar(ProgressoAulaConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);
		var curso = consulta.getCurso().orElseThrow(() -> new IllegalArgumentException(CURSO_OBRIGATORIO));
		var servidor = segurancaServico.getUsuario();
		// RN1: só quem tem matrícula ativa ou concluída no curso enxerga as aulas e o progresso.
		var matricula = converter(curso.toString())
				.flatMap(identificador -> matriculaRepositorioJpa.findByCursoAndServidor(identificador, servidor))
				.filter(m -> !SituacaoMatricula.INATIVA.name().equals(m.getSituacao()))
				.orElseThrow(() -> new IllegalStateException(MatriculaCurso.ACESSO_NEGADO));
		return repositorioJpa.pesquisar(matricula.getCurso(), matricula.getIdentificador(), SituacaoAula.ATIVA,
				pageable);
	}

	private static Optional<Long> converter(String valor) {
		try {
			return Optional.of(Long.valueOf(valor));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	protected String paraPropriedadeOrdenacao(ProgressoAulaOrdenacao ordenacao) {
		Objects.requireNonNull(ordenacao);
		return switch (ordenacao) {
		case POSICAO_MODULO -> "mo.posicao";
		case POSICAO_AULA -> "a.posicao";
		case TITULO -> "a.titulo";
		};
	}
}
