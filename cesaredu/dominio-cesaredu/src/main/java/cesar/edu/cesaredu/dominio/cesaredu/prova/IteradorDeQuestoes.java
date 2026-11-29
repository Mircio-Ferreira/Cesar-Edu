package cesar.edu.cesaredu.dominio.cesaredu.prova;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

/** Iterator das questões de uma prova, na ordem em que foram cadastradas. */
public final class IteradorDeQuestoes implements Iterator<Questao> {
	private final List<Questao> questoes;
	private int posicao;

	public IteradorDeQuestoes(List<Questao> questoes) {
		this.questoes = Objects.requireNonNull(questoes);
	}

	@Override
	public boolean hasNext() {
		return posicao < questoes.size();
	}

	@Override
	public Questao next() {
		if (!hasNext()) {
			throw new NoSuchElementException("Não há mais questões na prova");
		}
		return questoes.get(posicao++);
	}
}
