package cesar.edu.cesaredu.dominio.cesaredu.resumoavaliacaocurso;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import cesar.edu.cesaredu.dominio.cesaredu.avaliacaocurso.AvaliacaoCurso;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/**
 * Média aritmética e total das avaliações de um curso, exibidos no catálogo (AMANDA-F3 RN3). É o lado de leitura:
 * o observador o recalcula a cada avaliação enviada.
 */
public final class ResumoAvaliacaoCurso implements IAgregado<ResumoAvaliacaoCursoIdentificador> {
	public static final String TOTAL_INVALIDO = "O total de avaliações não pode ser negativo";
	public static final String MEDIA_INVALIDA = "A média deve ser 0 (sem avaliações) ou estar entre 1 e 5";

	private final Optional<ResumoAvaliacaoCursoIdentificador> identificador;
	private final CursoIdentificador curso;
	private final double media;
	private final int total;

	public ResumoAvaliacaoCurso(Optional<ResumoAvaliacaoCursoIdentificador> identificador, CursoIdentificador curso,
			double media, int total) {
		this.identificador = Objects.requireNonNull(identificador);
		this.curso = Objects.requireNonNull(curso);
		Validate.isTrue(total >= 0, TOTAL_INVALIDO);
		Validate.isTrue(total == 0 ? media == 0
				: media >= AvaliacaoCurso.NOTA_MINIMA && media <= AvaliacaoCurso.NOTA_MAXIMA, MEDIA_INVALIDA);
		this.media = media;
		this.total = total;
	}

	/** Resumo calculado a partir da soma das notas e da quantidade de avaliações; sem avaliações, média 0. */
	public static ResumoAvaliacaoCurso calcular(Optional<ResumoAvaliacaoCursoIdentificador> identificador,
			CursoIdentificador curso, int somaDasNotas, int total) {
		Validate.isTrue(total >= 0, TOTAL_INVALIDO);
		return new ResumoAvaliacaoCurso(identificador, curso, total == 0 ? 0 : (double) somaDasNotas / total, total);
	}

	@Override
	public Optional<ResumoAvaliacaoCursoIdentificador> getIdentificador() {
		return identificador;
	}

	public CursoIdentificador getCurso() {
		return curso;
	}

	public double getMedia() {
		return media;
	}

	public int getTotal() {
		return total;
	}
}
