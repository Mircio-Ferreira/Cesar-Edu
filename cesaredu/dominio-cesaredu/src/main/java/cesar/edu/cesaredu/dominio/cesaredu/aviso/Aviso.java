package cesar.edu.cesaredu.dominio.cesaredu.aviso;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/**
 * Aviso do gestor da trilha para os alunos com vínculo ativo nela (MIRCIO-F3). O aviso é "editado" quando tem uma data
 * de atualização, e essa data é a da última edição.
 */
public final class Aviso implements IAgregado<AvisoIdentificador> {
	public static final int TAMANHO_CONTEUDO = 2000;
	public static final String CONTEUDO_INVALIDO = "O conteúdo do aviso deve ter entre 1 e 2000 caracteres";

	private final Optional<AvisoIdentificador> identificador;
	private final TrilhaDeAprendizagemIdentificador trilha;
	private final UsuarioIdentificador gestor;
	private final String conteudo;
	private final Optional<Instant> instante;
	private final Optional<Instant> atualizadoEm;

	public Aviso(Optional<AvisoIdentificador> identificador, TrilhaDeAprendizagemIdentificador trilha,
			UsuarioIdentificador gestor, String conteudo, Optional<Instant> instante,
			Optional<Instant> atualizadoEm) {
		this.identificador = Objects.requireNonNull(identificador);
		this.trilha = Objects.requireNonNull(trilha);
		this.gestor = Objects.requireNonNull(gestor);
		this.conteudo = validarConteudo(conteudo);
		this.instante = Objects.requireNonNull(instante);
		this.atualizadoEm = Objects.requireNonNull(atualizadoEm);
	}

	/** RN2: de 1 a 2.000 caracteres válidos, sem contar os espaços das extremidades. */
	private static String validarConteudo(String conteudo) {
		Objects.requireNonNull(conteudo);
		var texto = conteudo.trim();
		Validate.isTrue(!texto.isEmpty() && texto.length() <= TAMANHO_CONTEUDO, CONTEUDO_INVALIDO);
		return texto;
	}

	@Override
	public Optional<AvisoIdentificador> getIdentificador() {
		return identificador;
	}

	public TrilhaDeAprendizagemIdentificador getTrilha() {
		return trilha;
	}

	public UsuarioIdentificador getGestor() {
		return gestor;
	}

	public String getConteudo() {
		return conteudo;
	}

	public Optional<Instant> getInstante() {
		return instante;
	}

	public Optional<Instant> getAtualizadoEm() {
		return atualizadoEm;
	}

	/** RN4: o aviso é "editado" quando já foi atualizado. */
	public boolean isEditado() {
		return atualizadoEm.isPresent();
	}

	/**
	 * Aviso novo, publicado em {@code publicacao}: a data é definida pelo servidor, e não pelo cliente, e um aviso novo
	 * nunca é "editado", seja qual for o valor recebido.
	 */
	public Aviso publicadoEm(Instant publicacao) {
		return new Aviso(identificador, trilha, gestor, conteudo, Optional.of(Objects.requireNonNull(publicacao)),
				Optional.empty());
	}

	/** RN4: o aviso com o novo conteúdo passa a ser "editado", com a data da atualização. */
	public Aviso editar(String novoConteudo, Instant atualizacao) {
		return new Aviso(identificador, trilha, gestor, novoConteudo, instante,
				Optional.of(Objects.requireNonNull(atualizacao)));
	}
}
