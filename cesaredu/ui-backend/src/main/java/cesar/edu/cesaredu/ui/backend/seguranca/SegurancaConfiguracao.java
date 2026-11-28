package cesar.edu.cesaredu.ui.backend.seguranca;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

import cesar.edu.cesaredu.dominio.Autorizacao;

import dev.sauloaraujo.d5.framework.ui.seguranca.SegurancaConfiguracaoAbstrata;

@Configuration
public class SegurancaConfiguracao extends SegurancaConfiguracaoAbstrata {
	@Override
	protected void autorizar(
			AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry autorizacao) {
		autorizacao.requestMatchers(BACKEND).authenticated();
	}

	@Bean
	UserDetailsService usuarios(PasswordEncoder codificadorSenha) {
		var administrador = User.withUsername("a").password(codificadorSenha.encode("a"))
				.authorities(Autorizacao.ADMINISTRADOR.name()).build();
		var professor = User.withUsername("professor").password(codificadorSenha.encode("professor"))
				.authorities(Autorizacao.PROFESSOR.name()).build();
		var servidor = User.withUsername("servidor").password(codificadorSenha.encode("servidor"))
				.authorities(Autorizacao.SERVIDOR.name()).build();

		var usuario = User.withUsername("u").password(codificadorSenha.encode("u"))
				.authorities(Autorizacao.USUARIO.name()).build();

		return new InMemoryUserDetailsManager(administrador, professor, servidor, usuario);
	}
}
