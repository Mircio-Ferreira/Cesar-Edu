package cesar.edu.cesaredu.dominio.cesaredu.comentario;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/**
 * Mensagem da discussão de uma aula (MIRCIO-F2). O comentário pai não tem {@code comentarioPai}; a resposta aponta
 * para o comentário pai. Há um único nível: uma resposta não pode ser respondida (RN6, validada pelo serviço).
 */
public final class Comentario implements IAgregado<ComentarioIdentificador> {
	public static final int TAMANHO_CONTEUDO = 1000;
	public static final String CONTEUDO_INVALIDO = "O conteúdo deve ter entre 1 e 1000 caracteres";

	private final Optional<ComentarioIdentificador> identificador;
	private final AulaIdentificador aula;
	private final UsuarioIdentificador autor;
	private final Optional<ComentarioIdentificador> comentarioPai;
	private final String conteudo;
	private final boolean editado;
	private final Optional<Instant> instante;

	public Comentario(Optional<ComentarioIdentificador> identificador, AulaIdentificador aula,
			UsuarioIdentificador autor, Optional<ComentarioIdentificador> comentarioPai, String conteudo,
			boolean editado, Optional<Instant> instante) {
		this.identificador = Objects.requireNonNull(identificador);
		this.aula = Objects.requireNonNull(aula);
		this.autor = Objects.requireNonNull(autor);
		this.comentarioPai = Objects.requireNonNull(comentarioPai);
		this.conteudo = validarConteudo(conteudo);
		this.editado = editado;
		this.instante = Objects.requireNonNull(instante);
	}

	/** RN2: de 1 a 1.000 caracteres válidos, sem contar os espaços das extremidades. */
	private static String validarConteudo(String conteudo) {
		Objects.requireNonNull(conteudo);
		var texto = conteudo.trim();
		Validate.isTrue(!texto.isEmpty() && texto.length() <= TAMANHO_CONTEUDO, CONTEUDO_INVALIDO);
		return texto;
	}

	@Override
	public Optional<ComentarioIdentificador> getIdentificador() {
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

	public Optional<Instant> getInstante() {
		return instante;
	}

	public boolean ehResposta() {
		return comentarioPai.isPresent();
	}

	/**
	 * Mensagem nova, publicada em {@code publicacao}: a data é definida pelo servidor, e não pelo cliente, e uma
	 * mensagem nova nunca é "editada", seja qual for o valor recebido.
	 */
	public Comentario publicadoEm(Instant publicacao) {
		return new Comentario(identificador, aula, autor, comentarioPai, conteudo, false,
				Optional.of(Objects.requireNonNull(publicacao)));
	}

	/** RN4: a mensagem com o novo conteúdo passa a ser "editada". A autoria é conferida pelo serviço. */
	public Comentario editar(String novoConteudo) {
		return new Comentario(identificador, aula, autor, comentarioPai, novoConteudo, true, instante);
	}
}
