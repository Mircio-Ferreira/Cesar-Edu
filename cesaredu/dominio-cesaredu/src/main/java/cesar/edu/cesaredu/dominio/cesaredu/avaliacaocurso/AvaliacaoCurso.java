package cesar.edu.cesaredu.dominio.cesaredu.avaliacaocurso;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Validate;

import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCursoIdentificador;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/**
 * Avaliação de um curso pelo aluno matriculado (AMANDA-F3): nota em estrelas, de 1 a 5, e comentário opcional. Ela
 * pertence à matrícula, e por isso há no máximo uma por aluno e por curso (RN2).
 */
public final class AvaliacaoCurso implements IAgregado<AvaliacaoCursoIdentificador> {
	public static final int NOTA_MINIMA = 1;
	public static final int NOTA_MAXIMA = 5;
	public static final int TAMANHO_COMENTARIO = 1000;
	public static final String NOTA_INVALIDA = "A nota deve estar entre 1 e 5";
	public static final String COMENTARIO_LONGO = "O comentário deve ter no máximo 1000 caracteres";

	private final Optional<AvaliacaoCursoIdentificador> identificador;
	private final MatriculaCursoIdentificador matricula;
	private final int nota;
	private final Optional<String> comentario;

	public AvaliacaoCurso(Optional<AvaliacaoCursoIdentificador> identificador, MatriculaCursoIdentificador matricula,
			int nota, Optional<String> comentario) {
		this.identificador = Objects.requireNonNull(identificador);
		this.matricula = Objects.requireNonNull(matricula);
		Validate.isTrue(nota >= NOTA_MINIMA && nota <= NOTA_MAXIMA, NOTA_INVALIDA);
		this.nota = nota;
		this.comentario = Objects.requireNonNull(comentario).map(String::trim).filter(StringUtils::isNotEmpty);
		this.comentario.ifPresent(
				texto -> Validate.isTrue(texto.length() <= TAMANHO_COMENTARIO, COMENTARIO_LONGO));
	}

	/** Avaliação nova da matrícula. O comentário em branco equivale a nenhum comentário. */
	public static AvaliacaoCurso nova(MatriculaCursoIdentificador matricula, int nota, String comentario) {
		return new AvaliacaoCurso(Optional.empty(), matricula, nota, Optional.ofNullable(comentario));
	}

	@Override
	public Optional<AvaliacaoCursoIdentificador> getIdentificador() {
		return identificador;
	}

	public MatriculaCursoIdentificador getMatricula() {
		return matricula;
	}

	public int getNota() {
		return nota;
	}

	public Optional<String> getComentario() {
		return comentario;
	}

	/** O aluno ajusta a própria avaliação (RN2): a nota e o comentário mudam, e a matrícula continua a mesma. */
	public AvaliacaoCurso reavaliar(int novaNota, String novoComentario) {
		return new AvaliacaoCurso(identificador, matricula, novaNota, Optional.ofNullable(novoComentario));
	}
}
