package cesar.edu.cesaredu.ui.backend.seguranca;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.spi.IUsuarioRepositorio;

import dev.sauloaraujo.d5.framework.ui.seguranca.SegurancaConfiguracaoAbstrata;

@Configuration
public class SegurancaConfiguracao extends SegurancaConfiguracaoAbstrata {
	private final IUsuarioRepositorio usuarioRepositorio;

	public SegurancaConfiguracao(IUsuarioRepositorio usuarioRepositorio) {
		this.usuarioRepositorio = usuarioRepositorio;
	}

	@Override
	protected void autorizar(
			AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry autorizacao) {
		autorizacao.requestMatchers("/backend/autenticacao",
				"/backend/cesaredu/usuario/trocar-credencial").authenticated();
		autorizacao.requestMatchers(BACKEND).access((autenticacao, contexto) -> {
			var usuario = autenticacao.get();
			if (usuario == null || !usuario.isAuthenticated()) {
				return new AuthorizationDecision(false);
			}
			var identificador = new UsuarioIdentificador(usuario.getName());
			if (!usuarioRepositorio.existePorIdentificador(identificador)) {
				return new AuthorizationDecision(true);
			}
			return new AuthorizationDecision(
					!usuarioRepositorio.buscarPorIdentificador(identificador).isAlteracaoCredencialPendente());
		});
	}

	@Bean
	UserDetailsService usuarios(PasswordEncoder codificadorSenha, IUsuarioRepositorio usuarioRepositorio,
			@Value("${cesaredu.contas-fixas.ativa:false}") boolean contasFixasAtivas) {
		var administrador = User.withUsername("a").password(codificadorSenha.encode("a"))
				.authorities(Autorizacao.ADMINISTRADOR.name()).build();
		var professor = User.withUsername("professor").password(codificadorSenha.encode("professor"))
				.authorities(Autorizacao.PROFESSOR.name()).build();
		var servidor = User.withUsername("servidor").password(codificadorSenha.encode("servidor"))
				.authorities(Autorizacao.SERVIDOR.name()).build();

		var usuario = User.withUsername("u").password(codificadorSenha.encode("u"))
				.authorities(Autorizacao.USUARIO.name()).build();

		// As contas fixas sem trilha só existem nos testes; a aplicação entra com as contas das trilhas.
		var demonstracao = contasFixasAtivas ? new InMemoryUserDetailsManager(administrador, professor, servidor, usuario)
				: new InMemoryUserDetailsManager();
		return identificador -> {
			if (demonstracao.userExists(identificador)) {
				return demonstracao.loadUserByUsername(identificador);
			}
			var conta = usuarioRepositorio.buscarPorEmailContato(identificador)
					.orElseThrow(() -> new UsernameNotFoundException("Conta não encontrada"));
			if (!conta.isAtivo()) {
				throw new UsernameNotFoundException("Conta desativada");
			}
			return User.withUsername(conta.getIdentificador().orElseThrow().toString())
					.password(conta.credencialCodificada())
					.authorities(conta.getPerfil().name()).build();
		};
	}
}
