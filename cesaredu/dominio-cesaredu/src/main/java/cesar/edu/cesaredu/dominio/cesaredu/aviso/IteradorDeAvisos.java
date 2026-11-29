package cesar.edu.cesaredu.dominio.cesaredu.aviso;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

/** Iterator dos avisos de um feed, do mais recente ao mais antigo. */
public final class IteradorDeAvisos implements Iterator<Aviso> {
	private final List<Aviso> avisos;
	private int posicao;

	public IteradorDeAvisos(List<Aviso> avisos) {
		this.avisos = Objects.requireNonNull(avisos);
	}

	@Override
	public boolean hasNext() {
		return posicao < avisos.size();
	}

	@Override
	public Aviso next() {
		if (!hasNext()) {
			throw new NoSuchElementException("Não há mais avisos no feed");
		}
		return avisos.get(posicao++);
	}
}
