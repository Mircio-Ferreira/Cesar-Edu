package cesar.edu.cesaredu.ui.backend.seguranca;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.Usuario;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.spi.IUsuarioRepositorio;

@Component
public final class GestorDemonstracaoInicializador implements ApplicationRunner {
	private static final String EMAIL_GESTOR = "gestor@cesaredu.local";
	private static final String CPF_GESTOR = "00000000001";

	private final IUsuarioRepositorio usuarioRepositorio;
	private final PasswordEncoder codificadorSenha;
	private final String senha;

	public GestorDemonstracaoInicializador(IUsuarioRepositorio usuarioRepositorio, PasswordEncoder codificadorSenha,
			@Value("${cesaredu.gestor.senha:gestor}") String senha) {
		this.usuarioRepositorio = usuarioRepositorio;
		this.codificadorSenha = codificadorSenha;
		this.senha = senha;
	}

	@Override
	public void run(ApplicationArguments argumentos) {
		var existente = usuarioRepositorio.buscarPorEmailContato(EMAIL_GESTOR);
		if (existente.isPresent()) {
			var gestor = existente.orElseThrow();
			if (gestor.getPerfil() != Autorizacao.GESTOR || !gestor.isAtivo()) {
				throw new IllegalStateException("A conta de demonstração do gestor deve ser GESTOR e estar ativa");
			}
			return;
		}

		usuarioRepositorio.incluir(new Usuario(Optional.empty(), "Gestor de Demonstração", CPF_GESTOR, EMAIL_GESTOR,
				Autorizacao.GESTOR, true, codificadorSenha.encode(senha), false));
	}
}
