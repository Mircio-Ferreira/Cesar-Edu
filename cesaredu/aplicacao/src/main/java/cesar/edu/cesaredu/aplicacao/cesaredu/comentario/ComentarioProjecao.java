package cesar.edu.cesaredu.aplicacao.cesaredu.comentario;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.comentario.Comentario;
import cesar.edu.cesaredu.dominio.cesaredu.comentario.ComentarioIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

/** Mensagem da discussão de uma aula, com o indicador de que o autor é o professor responsável (RN3). */
public final class ComentarioProjecao implements IProjecao<Comentario> {
	private final ComentarioIdentificador identificador;
	private final AulaIdentificador aula;
	private final UsuarioIdentificador autor;
	private final Optional<ComentarioIdentificador> comentarioPai;
	private final String conteudo;
	private final boolean editado;
	private final Instant instante;
	private final boolean professor;
	private final long quantidadeRespostas;
	private final Optional<String> autorNome;

	public ComentarioProjecao(ComentarioIdentificador identificador, AulaIdentificador aula,
			UsuarioIdentificador autor, Optional<ComentarioIdentificador> comentarioPai, String conteudo,
			boolean editado, Instant instante, boolean professor, long quantidadeRespostas,
			Optional<String> autorNome) {
		this.identificador = Objects.requireNonNull(identificador);
		this.aula = Objects.requireNonNull(aula);
		this.autor = Objects.requireNonNull(autor);
		this.comentarioPai = Objects.requireNonNull(comentarioPai);
		this.conteudo = Objects.requireNonNull(conteudo);
		this.editado = editado;
		this.instante = Objects.requireNonNull(instante);
		this.professor = professor;
		this.quantidadeRespostas = quantidadeRespostas;
		this.autorNome = Objects.requireNonNull(autorNome);
	}

	public ComentarioProjecao(Long identificador, Long aula, String autor, Long comentarioPai, String conteudo,
			boolean editado, Instant instante, boolean professor, long quantidadeRespostas,
			@Nullable String autorNome) {
		this(new ComentarioIdentificador(identificador.toString()), new AulaIdentificador(aula.toString()),
				new UsuarioIdentificador(autor),
				Optional.ofNullable(comentarioPai).map(pai -> new ComentarioIdentificador(pai.toString())), conteudo,
				editado, instante, professor, quantidadeRespostas, Optional.ofNullable(autorNome));
	}

	public ComentarioIdentificador getIdentificador() {
		return identificador;
	}

	public AulaIdentificador getAula() {
		return aula;
	}

	public UsuarioIdentificador getAutor() {
		return autor;
	}

	public Optional<ComentarioIdentificador> getComentarioPai() {
		return comentarioPai;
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

	public boolean isProfessor() {
		return professor;
	}

	public long getQuantidadeRespostas() {
		return quantidadeRespostas;
	}

	/** Nome da conta do autor; ausente para as contas de demonstração, que não têm cadastro. */
	public Optional<String> getAutorNome() {
		return autorNome;
	}
}
