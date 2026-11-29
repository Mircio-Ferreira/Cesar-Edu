package cesar.edu.cesaredu.aplicacao.cesaredu.aviso;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import cesar.edu.cesaredu.dominio.cesaredu.aviso.Aviso;
import cesar.edu.cesaredu.dominio.cesaredu.aviso.AvisoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

/** Aviso do feed de uma trilha, com a sinalização de "editado" e a data da última atualização (RN4). */
public final class AvisoProjecao implements IProjecao<Aviso> {
	private final AvisoIdentificador identificador;
	private final TrilhaDeAprendizagemIdentificador trilha;
	private final UsuarioIdentificador gestor;
	private final String conteudo;
	private final Instant instante;
	private final Optional<Instant> atualizadoEm;

	public AvisoProjecao(AvisoIdentificador identificador, TrilhaDeAprendizagemIdentificador trilha,
			UsuarioIdentificador gestor, String conteudo, Instant instante, Optional<Instant> atualizadoEm) {
		this.identificador = Objects.requireNonNull(identificador);
		this.trilha = Objects.requireNonNull(trilha);
		this.gestor = Objects.requireNonNull(gestor);
		this.conteudo = Objects.requireNonNull(conteudo);
		this.instante = Objects.requireNonNull(instante);
		this.atualizadoEm = Objects.requireNonNull(atualizadoEm);
	}

	public AvisoProjecao(Long identificador, Long trilha, Long gestor, String conteudo, Instant instante,
			@Nullable Instant atualizadoEm) {
		this(new AvisoIdentificador(identificador.toString()),
				new TrilhaDeAprendizagemIdentificador(trilha.toString()), new UsuarioIdentificador(gestor.toString()),
				conteudo, instante, Optional.ofNullable(atualizadoEm));
	}

	public AvisoIdentificador getIdentificador() {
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

	public Instant getInstante() {
		return instante;
	}

	public Optional<Instant> getAtualizadoEm() {
		return atualizadoEm;
	}

	public boolean isEditado() {
		return atualizadoEm.isPresent();
	}
}
