package cesar.edu.cesaredu.aplicacao.cesaredu.avaliacaocurso;

import org.jspecify.annotations.Nullable;

/** Avaliação que o aluno autenticado fez de um curso; se ainda não avaliou, avaliada é falso e o resto é vazio. */
public record MinhaAvaliacaoProjecao(boolean avaliada, @Nullable Integer nota, @Nullable String comentario) {
	public static MinhaAvaliacaoProjecao naoAvaliada() {
		return new MinhaAvaliacaoProjecao(false, null, null);
	}
}
