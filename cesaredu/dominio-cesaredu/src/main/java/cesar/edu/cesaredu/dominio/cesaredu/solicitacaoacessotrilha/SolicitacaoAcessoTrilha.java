package cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

public final class SolicitacaoAcessoTrilha implements IAgregado<SolicitacaoAcessoTrilhaIdentificador> {
	public static final int TAMANHO_MINIMO_PARECER = 10;

	private final Optional<SolicitacaoAcessoTrilhaIdentificador> identificador;
	private final UsuarioIdentificador servidor;
	private final TrilhaDeAprendizagemIdentificador trilha;
	private final String justificativa;
	private final SituacaoSolicitacaoAcessoTrilha situacao;
	private final Optional<String> parecer;

	public SolicitacaoAcessoTrilha(Optional<SolicitacaoAcessoTrilhaIdentificador> identificador,
			UsuarioIdentificador servidor, TrilhaDeAprendizagemIdentificador trilha, String justificativa,
			SituacaoSolicitacaoAcessoTrilha situacao, Optional<String> parecer) {
		this.identificador = Objects.requireNonNull(identificador);
		this.servidor = Objects.requireNonNull(servidor);
		this.trilha = Objects.requireNonNull(trilha);
		this.justificativa = validarTexto(justificativa, "Justificativa");
		this.situacao = Objects.requireNonNull(situacao);
		this.parecer = Objects.requireNonNull(parecer).map(texto -> validarTexto(texto, "Parecer"));
		validarSituacaoEParecer();
	}

	private static String validarTexto(String valor, String campo) {
		Validate.notBlank(valor, "%s em branco", campo);
		return valor.trim();
	}

	private void validarSituacaoEParecer() {
		if (situacao == SituacaoSolicitacaoAcessoTrilha.REJEITADA) {
			Validate.isTrue(parecer.isPresent(), "Solicitação rejeitada exige parecer");
			Validate.isTrue(parecer.orElseThrow().length() >= TAMANHO_MINIMO_PARECER,
					"O parecer deve ter no mínimo 10 caracteres");
		} else {
			Validate.isTrue(parecer.isEmpty(), "Somente solicitação rejeitada pode ter parecer");
		}
	}

	@Override
	public Optional<SolicitacaoAcessoTrilhaIdentificador> getIdentificador() {
		return identificador;
	}

	public UsuarioIdentificador getServidor() {
		return servidor;
	}

	public TrilhaDeAprendizagemIdentificador getTrilha() {
		return trilha;
	}

	public String getJustificativa() {
		return justificativa;
	}

	public SituacaoSolicitacaoAcessoTrilha getSituacao() {
		return situacao;
	}

	public Optional<String> getParecer() {
		return parecer;
	}

	public SolicitacaoAcessoTrilha aprovar() {
		validarPendente();
		return new SolicitacaoAcessoTrilha(identificador, servidor, trilha, justificativa,
				SituacaoSolicitacaoAcessoTrilha.APROVADA, Optional.empty());
	}

	public SolicitacaoAcessoTrilha rejeitar(String parecer) {
		validarPendente();
		return new SolicitacaoAcessoTrilha(identificador, servidor, trilha, justificativa,
				SituacaoSolicitacaoAcessoTrilha.REJEITADA,
				Optional.of(validarTexto(parecer, "Parecer")));
	}

	private void validarPendente() {
		Validate.isTrue(situacao == SituacaoSolicitacaoAcessoTrilha.PENDENTE,
				"A solicitação já foi decidida e não pode ser alterada");
	}
}
