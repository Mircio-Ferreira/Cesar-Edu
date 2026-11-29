package cesar.edu.cesaredu.dominio.cesaredu.evento;

/**
 * Observador do padrão Observer: reage a um tipo de evento publicado por um serviço depois que a operação
 * principal foi aceita e gravada.
 */
public interface IObservador<E> {
	/** Tipo de evento tratado pelo observador. */
	Class<E> getTipoEvento();

	void notificar(E evento);
}
