package cesar.edu.cesaredu.dominio.cesaredu.matriculacurso;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/** Matrícula de um servidor (aluno) em um curso, com o percentual de conclusão das aulas (AMANDA-F2). */
public final class MatriculaCurso implements IAgregado<MatriculaCursoIdentificador> {
	public static final int PERCENTUAL_MAXIMO = 100;
	public static final String ACESSO_NEGADO = "É necessária matrícula ativa no curso";
	public static final String PERCENTUAL_INVALIDO = "O percentual de conclusão deve estar entre 0 e 100";
	public static final String TOTAL_AULAS_INVALIDO = "O curso deve possuir ao menos uma aula";
	public static final String AULAS_CONCLUIDAS_INVALIDAS = "A quantidade de aulas concluídas deve estar entre 0 e o total de aulas do curso";

	private final Optional<MatriculaCursoIdentificador> identificador;
	private final UsuarioIdentificador servidor;
	private final CursoIdentificador curso;
	private final SituacaoMatricula situacao;
	private final int percentualConclusao;

	public MatriculaCurso(Optional<MatriculaCursoIdentificador> identificador, UsuarioIdentificador servidor,
			CursoIdentificador curso, SituacaoMatricula situacao, int percentualConclusao) {
		this.identificador = Objects.requireNonNull(identificador);
		this.servidor = Objects.requireNonNull(servidor);
		this.curso = Objects.requireNonNull(curso);
		this.situacao = Objects.requireNonNull(situacao);
		Validate.isTrue(percentualConclusao >= 0 && percentualConclusao <= PERCENTUAL_MAXIMO, PERCENTUAL_INVALIDO);
		this.percentualConclusao = percentualConclusao;
	}

	/** Matrícula nova: começa ativa e com 0% de conclusão (RN4). */
	public static MatriculaCurso nova(UsuarioIdentificador servidor, CursoIdentificador curso) {
		return new MatriculaCurso(Optional.empty(), servidor, curso, SituacaoMatricula.ATIVA, 0);
	}

	@Override
	public Optional<MatriculaCursoIdentificador> getIdentificador() {
		return identificador;
	}

	public UsuarioIdentificador getServidor() {
		return servidor;
	}

	public CursoIdentificador getCurso() {
		return curso;
	}

	public SituacaoMatricula getSituacao() {
		return situacao;
	}

	public int getPercentualConclusao() {
		return percentualConclusao;
	}

	/** A matrícula ativa e a concluída dão acesso ao curso; só a inativa bloqueia (RN1). */
	public boolean permiteAcesso() {
		return situacao != SituacaoMatricula.INATIVA;
	}

	public boolean isNova() {
		return situacao == SituacaoMatricula.ATIVA && percentualConclusao == 0;
	}

	/**
	 * Recalcula o percentual a partir das aulas concluídas e do total de aulas do curso, arredondando para
	 * baixo. Em 100%, a matrícula passa a concluída (RN2).
	 */
	public MatriculaCurso atualizarProgresso(int aulasConcluidas, int totalAulas) {
		Validate.validState(permiteAcesso(), ACESSO_NEGADO);
		Validate.isTrue(totalAulas > 0, TOTAL_AULAS_INVALIDO);
		Validate.isTrue(aulasConcluidas >= 0 && aulasConcluidas <= totalAulas, AULAS_CONCLUIDAS_INVALIDAS);
		var percentual = aulasConcluidas * PERCENTUAL_MAXIMO / totalAulas;
		var novaSituacao = percentual == PERCENTUAL_MAXIMO ? SituacaoMatricula.CONCLUIDA : situacao;
		return new MatriculaCurso(identificador, servidor, curso, novaSituacao, percentual);
	}
}
