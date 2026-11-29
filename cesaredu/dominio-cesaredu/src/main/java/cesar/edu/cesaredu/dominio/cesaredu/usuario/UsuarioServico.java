package cesar.edu.cesaredu.dominio.cesaredu.usuario;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.spi.IUsuarioRepositorio;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

public final class UsuarioServico
		extends AgregadoServicoAbstrato<UsuarioIdentificador, Usuario, AgregadoAutorizacoes<Usuario>> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe usuário com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe usuário com o identificador %s";
	public static final String CPF_EXISTENTE_MODELO = "Já existe usuário com o CPF %s";
	public static final String EMAIL_EXISTENTE_MODELO = "Já existe usuário com o e-mail %s";
	public static final String CREDENCIAL_PROVISORIA_PENDENTE = "A conta nova deve exigir troca da credencial no primeiro acesso";
	public static final String PERFIL_NAO_CADASTRAVEL = "O cadastro de conta só aceita os perfis PROFESSOR e SERVIDOR";
	public static final String CREDENCIAL_PROPRIA = "Somente o próprio usuário pode trocar sua credencial";

	private final IUsuarioRepositorio repositorio;

	public UsuarioServico(ISegurancaServico segurancaServico, IUsuarioRepositorio repositorio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
	}

	@Override
	public AgregadoAutorizacoes<Usuario> criarAutorizacoes(Optional<UsuarioIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var gestor = getSegurancaServico().possuiAutorizacao(Autorizacao.GESTOR.name());
		var proprioUsuario = identificador
				.map(id -> id.toString().equals(getSegurancaServico().getUsuario())).orElse(false);
		return new AgregadoAutorizacoes<>(gestor, proprioUsuario, false, false);
	}

	@Override
	protected void validarInclusao(Usuario usuario) {
		Objects.requireNonNull(usuario);
		Validate.isTrue(usuario.getIdentificador().isEmpty(), "O identificador do usuário é gerado na inclusão");
		Validate.isTrue(usuario.getPerfil() == Autorizacao.PROFESSOR || usuario.getPerfil() == Autorizacao.SERVIDOR,
				PERFIL_NAO_CADASTRAVEL);
		Validate.isTrue(usuario.isAtivo(), "A conta nova deve estar ativa");
		Validate.isTrue(usuario.isAlteracaoCredencialPendente(), CREDENCIAL_PROVISORIA_PENDENTE);
	}

	@Override
	protected void validarInclusaoAlteracao(Usuario usuario) {
		Objects.requireNonNull(usuario);
		var identificador = usuario.getIdentificador();
		validarInexistencia((cpf) -> repositorio.existePorCpf(cpf, identificador), usuario.getCpf(),
				CPF_EXISTENTE_MODELO);
		validarInexistencia((email) -> repositorio.existePorEmail(email, identificador), usuario.getEmailContato(),
				EMAIL_EXISTENTE_MODELO);
	}

	public void trocarCredencial(UsuarioIdentificador identificador, String credencialCodificada) {
		Objects.requireNonNull(identificador);
		Validate.notBlank(credencialCodificada, "Credencial codificada em branco");
		if (!identificador.toString().equals(getSegurancaServico().getUsuario())) {
			throw new NaoAutorizadoExcecao(CREDENCIAL_PROPRIA);
		}
		validarExistencia(identificador);
		repositorio.alterar(repositorio.buscarPorIdentificador(identificador).trocarCredencial(credencialCodificada));
	}
}
