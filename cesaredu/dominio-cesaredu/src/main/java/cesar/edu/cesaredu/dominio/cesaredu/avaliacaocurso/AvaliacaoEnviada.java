package cesar.edu.cesaredu.dominio.cesaredu.avaliacaocurso;

import java.util.Objects;

import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;

/** Evento do Observer publicado por AvaliacaoCursoServico.avaliar depois de gravar a avaliação do curso. */
public record AvaliacaoEnviada(AvaliacaoCursoIdentificador avaliacao, CursoIdentificador curso) {
	public AvaliacaoEnviada {
		Objects.requireNonNull(avaliacao);
		Objects.requireNonNull(curso);
	}
}
