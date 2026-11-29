package cesar.edu.cesaredu.dominio.cesaredu.progressoaula;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

public final class ProgressoAulaAutorizacoes extends AgregadoAutorizacoes<ProgressoAula> {
	private final boolean concluirAula;

	public ProgressoAulaAutorizacoes(boolean incluir, boolean buscar, boolean alterar, boolean excluir,
			boolean concluirAula) {
		super(incluir, buscar, alterar, excluir);
		this.concluirAula = concluirAula;
	}

	public boolean getConcluirAula() {
		return concluirAula;
	}
}
