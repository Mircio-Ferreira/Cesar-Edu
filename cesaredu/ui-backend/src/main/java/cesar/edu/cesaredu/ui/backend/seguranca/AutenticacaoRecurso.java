package cesar.edu.cesaredu.ui.backend.seguranca;

import java.util.List;
import java.util.Objects;

import cesar.edu.cesaredu.dominio.cesaredu.prova.Prova;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.ui.seguranca.AutenticacaoRecursoAbstrato;

public class AutenticacaoRecurso extends AutenticacaoRecursoAbstrato {
	private final List<String> autorizacoes;
	private final AgregadoAutorizacoes<Prova> prova;

	public AutenticacaoRecurso(String usuario, List<String> autorizacoes, AgregadoAutorizacoes<Prova> prova) {
		super(usuario);
		this.autorizacoes = List.copyOf(Objects.requireNonNull(autorizacoes));
		this.prova = Objects.requireNonNull(prova);
	}

	public List<String> getAutorizacoes() { return autorizacoes; }

	public AgregadoAutorizacoes<Prova> getProva() { return prova; }
}
