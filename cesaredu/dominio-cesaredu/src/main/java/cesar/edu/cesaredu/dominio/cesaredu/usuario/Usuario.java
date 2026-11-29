package cesar.edu.cesaredu.dominio.cesaredu.usuario;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import cesar.edu.cesaredu.dominio.Autorizacao;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

public final class Usuario implements IAgregado<UsuarioIdentificador> {
	private final Optional<UsuarioIdentificador> identificador;
	private final String nome;
	private final String cpf;
	private final String emailContato;
	private final Autorizacao perfil;
	private final boolean ativo;
	private final String credencialCodificada;
	private final boolean alteracaoCredencialPendente;

	public Usuario(Optional<UsuarioIdentificador> identificador, String nome, String cpf, String emailContato,
			Autorizacao perfil, boolean ativo, String credencialCodificada, boolean alteracaoCredencialPendente) {
		this.identificador = Objects.requireNonNull(identificador);
		this.nome = validarTexto(nome, "Nome");
		this.cpf = normalizarCpf(cpf);
		this.emailContato = normalizarEmail(emailContato);
		this.perfil = Objects.requireNonNull(perfil);
		this.ativo = ativo;
		this.credencialCodificada = validarTexto(credencialCodificada, "Credencial codificada");
		this.alteracaoCredencialPendente = alteracaoCredencialPendente;
	}

	private static String validarTexto(String valor, String campo) {
		Validate.notBlank(valor, "%s em branco", campo);
		return valor.trim();
	}

	private static String normalizarCpf(String cpf) {
		return validarTexto(cpf, "CPF").replaceAll("[.\\s-]", "");
	}

	private static String normalizarEmail(String emailContato) {
		return validarTexto(emailContato, "E-mail").toLowerCase(java.util.Locale.ROOT);
	}

	@Override
	public Optional<UsuarioIdentificador> getIdentificador() {
		return identificador;
	}

	public String getNome() {
		return nome;
	}

	public String getCpf() {
		return cpf;
	}

	public String getEmailContato() {
		return emailContato;
	}

	public Autorizacao getPerfil() {
		return perfil;
	}

	public boolean isAtivo() {
		return ativo;
	}

	public boolean isAlteracaoCredencialPendente() {
		return alteracaoCredencialPendente;
	}

	public boolean podeNavegar() {
		return !alteracaoCredencialPendente;
	}

	public String credencialCodificada() {
		return credencialCodificada;
	}

	public Usuario trocarCredencial(String novaCredencialCodificada) {
		return new Usuario(identificador, nome, cpf, emailContato, perfil, ativo,
				validarTexto(novaCredencialCodificada, "Credencial codificada"), false);
	}
}
