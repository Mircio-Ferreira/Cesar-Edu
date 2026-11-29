package cesar.edu.cesaredu.ui.backend.cesaredu.contas;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Objects;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import cesar.edu.cesaredu.aplicacao.cesaredu.contas.ICredencialProvisoriaServico;

@Component
public final class CredencialProvisoriaServico implements ICredencialProvisoriaServico {
	private static final int TAMANHO_CREDENCIAL_BYTES = 24;

	private final SecureRandom aleatorio = new SecureRandom();
	private final PasswordEncoder codificador;

	public CredencialProvisoriaServico(PasswordEncoder codificador) {
		this.codificador = Objects.requireNonNull(codificador);
	}

	@Override
	public String gerar() {
		var bytes = new byte[TAMANHO_CREDENCIAL_BYTES];
		aleatorio.nextBytes(bytes);
		return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
	}

	@Override
	public String codificar(String credencial) {
		return codificador.encode(Objects.requireNonNull(credencial));
	}
}
