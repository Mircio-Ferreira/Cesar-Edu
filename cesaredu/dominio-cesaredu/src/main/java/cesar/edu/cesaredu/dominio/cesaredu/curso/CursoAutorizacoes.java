package cesar.edu.cesaredu.dominio.cesaredu.curso;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

public final class CursoAutorizacoes extends AgregadoAutorizacoes<Curso> {
	private final boolean remover;

	public CursoAutorizacoes(boolean incluir, boolean buscar, boolean alterar, boolean excluir, boolean remover) {
		super(incluir, buscar, alterar, excluir);
		this.remover = remover;
	}

	public boolean getRemover() { return remover; }
}
