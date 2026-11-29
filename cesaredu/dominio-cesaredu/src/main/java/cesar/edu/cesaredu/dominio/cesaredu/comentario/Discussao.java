package cesar.edu.cesaredu.dominio.cesaredu.comentario;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

/**
 * Um comentário pai com todas as suas respostas. Guarda uma única lista: o pai na primeira posição e, depois dele,
 * as respostas por data. Ao percorrer a discussão, o pai também aparece. Ela não é gravada no banco: o serviço a
 * monta com o pai e as respostas lidas do repositório.
 */
public final class Discussao implements Iterable<Comentario> {
	public static final String DISCUSSAO_DE_RESPOSTA = "A discussão é consultada pelo comentário pai";
	public static final String RESPOSTA_DE_OUTRO_COMENTARIO = "A resposta pertence a outro comentário";

	private final List<Comentario> mensagens;
	private final String professorResponsavel;

	public Discussao(Comentario comentario, List<Comentario> respostas, String professorResponsavel) {
		Objects.requireNonNull(comentario);
		Objects.requireNonNull(respostas);
		this.professorResponsavel = Objects.requireNonNull(professorResponsavel);
		Validate.isTrue(!comentario.ehResposta(), DISCUSSAO_DE_RESPOSTA);
		for (var resposta : respostas) {
			Validate.isTrue(resposta.getComentarioPai().equals(comentario.getIdentificador()),
					RESPOSTA_DE_OUTRO_COMENTARIO);
		}

		var ordenadas = new ArrayList<>(respostas);
		ordenadas.sort(Comparator.comparing(resposta -> resposta.getInstante().orElse(Instant.MIN)));
		var todas = new ArrayList<Comentario>();
		todas.add(comentario);
		todas.addAll(ordenadas);
		this.mensagens = List.copyOf(todas);
	}

	public Comentario getComentario() {
		return mensagens.get(0);
	}

	public List<Comentario> getRespostas() {
		return mensagens.subList(1, mensagens.size());
	}

	/** RN3: a mensagem é do professor responsável pelo curso da aula? */
	public boolean doProfessor(Comentario mensagem) {
		Objects.requireNonNull(mensagem);

		return mensagem.getAutor().toString().equals(professorResponsavel);
	}

	@Override
	public Iterator<Comentario> iterator() {
		return new IteradorDeComentarios(mensagens);
	}
}
