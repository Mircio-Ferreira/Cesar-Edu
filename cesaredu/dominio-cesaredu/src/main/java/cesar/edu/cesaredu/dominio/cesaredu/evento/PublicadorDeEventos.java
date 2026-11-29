package cesar.edu.cesaredu.dominio.cesaredu.evento;

import java.util.List;
import java.util.Objects;

/**
 * Publicador do padrão Observer. O serviço que produz o evento conhece apenas o publicador, e não os
 * observadores, que são registrados na criação do publicador.
 */
public final class PublicadorDeEventos {
	private final List<IObservador<?>> observadores;

	public PublicadorDeEventos(List<? extends IObservador<?>> observadores) {
		this.observadores = List.copyOf(Objects.requireNonNull(observadores));
	}

	/** Entrega o evento a todos os observadores do seu tipo, na ordem em que foram registrados. */
	public void publicar(Object evento) {
		Objects.requireNonNull(evento);
		for (var observador : observadores) {
			entregar(observador, evento);
		}
	}

	private static <E> void entregar(IObservador<E> observador, Object evento) {
		var tipo = observador.getTipoEvento();
		if (tipo.isInstance(evento)) {
			observador.notificar(tipo.cast(evento));
		}
	}
}
