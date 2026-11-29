package cesar.edu.cesaredu.dominio.cesaredu.comentario;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

/** Iterator das mensagens de uma discussão: o comentário pai primeiro e depois as respostas, por data. */
public final class IteradorDeComentarios implements Iterator<Comentario> {
	private final List<Comentario> mensagens;
	private int posicao;

	public IteradorDeComentarios(List<Comentario> mensagens) {
		this.mensagens = Objects.requireNonNull(mensagens);
	}

	@Override
	public boolean hasNext() {
		return posicao < mensagens.size();
	}

	@Override
	public Comentario next() {
		if (!hasNext()) {
			throw new NoSuchElementException("Não há mais mensagens na discussão");
		}
		return mensagens.get(posicao++);
	}
}
