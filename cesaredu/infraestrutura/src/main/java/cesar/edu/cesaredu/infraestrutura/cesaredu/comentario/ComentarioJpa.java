package cesar.edu.cesaredu.infraestrutura.cesaredu.comentario;

import java.time.Instant;
import java.util.Objects;

import org.jspecify.annotations.Nullable;

import cesar.edu.cesaredu.dominio.cesaredu.comentario.Comentario;
import cesar.edu.cesaredu.infraestrutura.cesaredu.aula.AulaJpa;
import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "COM_COMENTARIO")
public class ComentarioJpa implements IAgregadoJpa<Comentario> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "COM_ID", updatable = false)
	private @Nullable Long identificador;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "AUL_ID", nullable = false)
	private @Nullable AulaJpa aula;

	// O autor é guardado como texto, como o servidor da matrícula, porque os usuários de demonstração não
	// existem na tabela de usuários.
	@Column(name = "COM_AUTOR")
	@NotNull
	@Size(max = 100)
	private String autor = "";

	// Nulo no comentário pai; a resposta aponta para o comentário pai.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "COM_ID_PAI")
	private @Nullable ComentarioJpa pai;

	@Column(name = "COM_CONTEUDO")
	@NotNull
	@Size(max = Comentario.TAMANHO_CONTEUDO)
	private String conteudo = "";

	@Column(name = "COM_EDITADO")
	private boolean editado;

	@Column(name = "COM_INSTANTE")
	@NotNull
	private Instant instante = Instant.EPOCH;

	protected ComentarioJpa() {
	}

	public ComentarioJpa(@Nullable Long identificador, AulaJpa aula, String autor, @Nullable ComentarioJpa pai,
			String conteudo, boolean editado, Instant instante) {
		this.identificador = identificador;
		this.aula = Objects.requireNonNull(aula);
		this.autor = Objects.requireNonNull(autor);
		this.pai = pai;
		this.conteudo = Objects.requireNonNull(conteudo);
		this.editado = editado;
		this.instante = Objects.requireNonNull(instante);
	}

	public Long getIdentificador() {
		return Objects.requireNonNull(identificador);
	}

	public AulaJpa getAula() {
		return Objects.requireNonNull(aula);
	}

	public String getAutor() {
		return autor;
	}

	public @Nullable ComentarioJpa getPai() {
		return pai;
	}

	public String getConteudo() {
		return conteudo;
	}

	public boolean isEditado() {
		return editado;
	}

	public Instant getInstante() {
		return instante;
	}
}
