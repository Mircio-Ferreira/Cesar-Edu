package cesar.edu.cesaredu.ui.backend.cesaredu.usuario;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioServico;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.ui.Backend;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping(Backend.PREFIXO + "cesaredu/usuario")
@Tag(name = "Contas da trilha")
public class UsuarioControlador {
	private final ISegurancaServico segurancaServico;
	private final UsuarioServico usuarioServico;
	private final PasswordEncoder codificadorSenha;

	public UsuarioControlador(ISegurancaServico segurancaServico, UsuarioServico usuarioServico,
			PasswordEncoder codificadorSenha) {
		this.segurancaServico = segurancaServico;
		this.usuarioServico = usuarioServico;
		this.codificadorSenha = codificadorSenha;
	}

	@PostMapping("trocar-credencial")
	@Transactional
	@Operation(summary = "Troca a credencial provisória", description = """
			Altera a credencial do próprio usuário. O endpoint permanece disponível enquanto a troca inicial \
			for obrigatória; o restante do backend só é liberado após a alteração.""")
	@ApiResponse(responseCode = "200", description = "Credencial alterada.")
	public void trocarCredencial(@Valid @RequestBody TrocaCredencialRequisicao requisicao) {
		usuarioServico.trocarCredencial(new UsuarioIdentificador(segurancaServico.getUsuario()),
				codificadorSenha.encode(requisicao.novaCredencial()));
	}

	public record TrocaCredencialRequisicao(@NotBlank String novaCredencial) {
	}
}
