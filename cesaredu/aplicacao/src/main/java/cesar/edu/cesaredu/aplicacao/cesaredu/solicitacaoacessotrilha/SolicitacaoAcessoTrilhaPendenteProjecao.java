package cesar.edu.cesaredu.aplicacao.cesaredu.solicitacaoacessotrilha;

import java.util.List;
import java.util.Objects;

/** Dados completos para o gestor decidir uma solicitação, incluindo as áreas atuais do servidor. */
public record SolicitacaoAcessoTrilhaPendenteProjecao(String identificador, String servidorId, String servidorNome,
		List<String> areasOrigem, String trilhaId, String trilhaNome, String justificativa) {
	public SolicitacaoAcessoTrilhaPendenteProjecao {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(servidorId);
		Objects.requireNonNull(servidorNome);
		areasOrigem = List.copyOf(Objects.requireNonNull(areasOrigem));
		Objects.requireNonNull(trilhaId);
		Objects.requireNonNull(trilhaNome);
		Objects.requireNonNull(justificativa);
	}
}
