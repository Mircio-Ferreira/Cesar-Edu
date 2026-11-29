package cesar.edu.cesaredu.aplicacao.cesaredu.prova;

import java.util.Objects;

import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.prova.Prova;
import cesar.edu.cesaredu.dominio.cesaredu.prova.ProvaIdentificador;
import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

public final class ProvaProjecao implements IProjecao<Prova> {
	private final ProvaIdentificador identificador;
	private final CursoIdentificador curso;
	private final String cursoTitulo;
	private final int notaCorte;
	private final int quantidadeQuestoes;

	public ProvaProjecao(ProvaIdentificador identificador, CursoIdentificador curso, String cursoTitulo,
			int notaCorte, int quantidadeQuestoes) {
		this.identificador = Objects.requireNonNull(identificador);
		this.curso = Objects.requireNonNull(curso);
		this.cursoTitulo = Objects.requireNonNull(cursoTitulo);
		this.notaCorte = notaCorte;
		this.quantidadeQuestoes = quantidadeQuestoes;
	}

	public ProvaProjecao(Long identificador, Long curso, String cursoTitulo, int notaCorte,
			int quantidadeQuestoes) {
		this(new ProvaIdentificador(identificador.toString()), new CursoIdentificador(curso.toString()), cursoTitulo,
				notaCorte, quantidadeQuestoes);
	}

	public ProvaIdentificador getIdentificador() {
		return identificador;
	}

	public CursoIdentificador getCurso() {
		return curso;
	}

	public String getCursoTitulo() {
		return cursoTitulo;
	}

	public int getNotaCorte() {
		return notaCorte;
	}

	public int getQuantidadeQuestoes() {
		return quantidadeQuestoes;
	}
}
