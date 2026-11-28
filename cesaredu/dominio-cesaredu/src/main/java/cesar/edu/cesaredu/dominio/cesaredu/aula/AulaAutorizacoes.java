package cesar.edu.cesaredu.dominio.cesaredu.aula;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
public final class AulaAutorizacoes extends AgregadoAutorizacoes<Aula> {
	private final boolean remover;
	public AulaAutorizacoes(boolean incluir, boolean buscar, boolean alterar, boolean excluir, boolean remover) { super(incluir, buscar, alterar, excluir); this.remover = remover; }
	public boolean getRemover() { return remover; }
}
