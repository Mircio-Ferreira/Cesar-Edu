package cesar.edu.cesaredu.aplicacao.cesaredu.perfil;

import java.util.Objects;
import java.util.Optional;

/** Quem é o usuário autenticado, para o rodapé da barra lateral: o nome da conta e, se for professor, a trilha. */
public record PerfilProjecao(Optional<String> nome, Optional<String> trilha) {
	public PerfilProjecao {
		Objects.requireNonNull(nome);
		Objects.requireNonNull(trilha);
	}

	/** Perfil sem cadastro, como o das contas de demonstração. */
	public static PerfilProjecao anonimo() {
		return new PerfilProjecao(Optional.empty(), Optional.empty());
	}
}
