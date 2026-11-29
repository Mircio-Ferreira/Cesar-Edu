package cesar.edu.cesaredu.infraestrutura.cesaredu.usuario;

import java.util.Objects;

import org.jspecify.annotations.Nullable;

import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.Usuario;
import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "USU_USUARIO")
public class UsuarioJpa implements IAgregadoJpa<Usuario> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "USU_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "USU_NOME", nullable = false, length = 150)
	private String nome = "";

	@Column(name = "USU_CPF", nullable = false, length = 11, unique = true)
	private String cpf = "";

	@Column(name = "USU_EMAIL_CONTATO", nullable = false, length = 254, unique = true)
	private String emailContato = "";

	@Enumerated(EnumType.STRING)
	@Column(name = "USU_PERFIL", nullable = false, length = 30)
	private Autorizacao perfil = Autorizacao.USUARIO;

	@Column(name = "USU_ATIVO", nullable = false)
	private boolean ativo;

	@Column(name = "USU_CREDENCIAL_CODIFICADA", nullable = false, length = 255)
	private String credencialCodificada = "";

	@Column(name = "USU_ALTERACAO_CREDENCIAL_PENDENTE", nullable = false)
	private boolean alteracaoCredencialPendente;

	protected UsuarioJpa() {
	}

	UsuarioJpa(@Nullable Long identificador, String nome, String cpf, String emailContato, Autorizacao perfil,
			boolean ativo, String credencialCodificada, boolean alteracaoCredencialPendente) {
		this.identificador = identificador;
		this.nome = nome;
		this.cpf = cpf;
		this.emailContato = emailContato;
		this.perfil = perfil;
		this.ativo = ativo;
		this.credencialCodificada = credencialCodificada;
		this.alteracaoCredencialPendente = alteracaoCredencialPendente;
	}

	public Long getIdentificador() {
		return Objects.requireNonNull(identificador);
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

	public String getCredencialCodificada() {
		return credencialCodificada;
	}

	public boolean isAlteracaoCredencialPendente() {
		return alteracaoCredencialPendente;
	}
}
