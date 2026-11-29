package cesar.edu.cesaredu.dominio.cesaredu.aviso;

import java.time.Instant;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;

/**
 * Os avisos de uma trilha, do mais recente ao mais antigo. Guarda uma única lista e é percorrida com
 * {@link IteradorDeAvisos}. Não é gravada no banco: o serviço a monta com os avisos lidos do repositório.
 */
public final class FeedDeAvisos implements Iterable<Aviso> {
	public static final String AVISO_DE_OUTRA_TRILHA = "O aviso pertence a outra trilha";

	private final TrilhaDeAprendizagemIdentificador trilha;
	private final List<Aviso> avisos;

	public FeedDeAvisos(TrilhaDeAprendizagemIdentificador trilha, List<Aviso> avisos) {
		this.trilha = Objects.requireNonNull(trilha);
		Objects.requireNonNull(avisos);
		for (var aviso : avisos) {
			Validate.isTrue(aviso.getTrilha().equals(trilha), AVISO_DE_OUTRA_TRILHA);
		}
		this.avisos = avisos.stream()
				.sorted(Comparator.comparing((Aviso aviso) -> aviso.getInstante().orElse(Instant.MIN)).reversed())
				.toList();
	}

	public TrilhaDeAprendizagemIdentificador getTrilha() {
		return trilha;
	}

	public List<Aviso> getAvisos() {
		return avisos;
	}

	@Override
	public Iterator<Aviso> iterator() {
		return new IteradorDeAvisos(avisos);
	}
}
