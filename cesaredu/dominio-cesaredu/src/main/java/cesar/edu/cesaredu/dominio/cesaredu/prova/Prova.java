package cesar.edu.cesaredu.dominio.cesaredu.prova;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

public final class Prova implements IAgregado<ProvaIdentificador>, Iterable<Questao> {
	public static final int NOTA_CORTE_MINIMA_EXCLUSIVA = 50;
	public static final int NOTA_CORTE_MAXIMA = 100;
	public static final String SEM_QUESTOES_MENSAGEM = "A prova deve possuir ao menos uma questão";
	public static final String NOTA_CORTE_MINIMA_MENSAGEM = "A nota de corte deve ser superior a 50";
	public static final String NOTA_CORTE_MAXIMA_MENSAGEM = "A nota de corte deve ser no máximo 100";

	private final Optional<ProvaIdentificador> identificador;
	private final CursoIdentificador curso;
	private final int notaCorte;
	private final List<Questao> questoes;

	public Prova(Optional<ProvaIdentificador> identificador, CursoIdentificador curso, int notaCorte,
			List<Questao> questoes) {
		this.identificador = Objects.requireNonNull(identificador);
		this.curso = Objects.requireNonNull(curso);
		Validate.isTrue(notaCorte > NOTA_CORTE_MINIMA_EXCLUSIVA, NOTA_CORTE_MINIMA_MENSAGEM);
		Validate.isTrue(notaCorte <= NOTA_CORTE_MAXIMA, NOTA_CORTE_MAXIMA_MENSAGEM);
		this.notaCorte = notaCorte;
		Objects.requireNonNull(questoes);
		Validate.isTrue(!questoes.isEmpty(), SEM_QUESTOES_MENSAGEM);
		this.questoes = List.copyOf(questoes);
	}

	@Override
	public Optional<ProvaIdentificador> getIdentificador() {
		return identificador;
	}

	public CursoIdentificador getCurso() {
		return curso;
	}

	public int getNotaCorte() {
		return notaCorte;
	}

	public List<Questao> getQuestoes() {
		return questoes;
	}

	/** Gabarito da prova: a posição da alternativa correta de cada questão, na ordem das questões. */
	public List<Integer> gabarito() {
		var gabarito = new ArrayList<Integer>();
		for (var questao : this) {
			gabarito.add(questao.indiceDaAlternativaCorreta());
		}
		return List.copyOf(gabarito);
	}

	@Override
	public Iterator<Questao> iterator() {
		return new IteradorDeQuestoes(questoes);
	}
}
