package cesar.edu.cesaredu.aplicacao.cesaredu.contas;

import java.util.Objects;

public record ContaCadastrada(String usuarioId, String vinculoId, String senhaProvisoria) {
	public ContaCadastrada {
		Objects.requireNonNull(usuarioId);
		Objects.requireNonNull(vinculoId);
		Objects.requireNonNull(senhaProvisoria);
	}
}
