package cesar.edu.cesaredu.aplicacao.cesaredu.solicitacaoacessotrilha;

import java.util.Objects;

import org.jspecify.annotations.Nullable;

import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.SolicitacaoAcessoTrilha;
import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.SituacaoSolicitacaoAcessoTrilha;
import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

public final class SolicitacaoAcessoTrilhaProjecao implements IProjecao<SolicitacaoAcessoTrilha> {
	private final String identificador;
	private final String servidorId;
	private final String trilhaId;
	private final String justificativa;
	private final SituacaoSolicitacaoAcessoTrilha situacao;
	private final @Nullable String parecer;

	public SolicitacaoAcessoTrilhaProjecao(SolicitacaoAcessoTrilha solicitacao) {
		Objects.requireNonNull(solicitacao);
		identificador = solicitacao.getIdentificador().orElseThrow().toString();
		servidorId = solicitacao.getServidor().toString();
		trilhaId = solicitacao.getTrilha().toString();
		justificativa = solicitacao.getJustificativa();
		situacao = solicitacao.getSituacao();
		parecer = solicitacao.getParecer().orElse(null);
	}

	public String getIdentificador() {
		return identificador;
	}

	public String getServidorId() {
		return servidorId;
	}

	public String getTrilhaId() {
		return trilhaId;
	}

	public String getJustificativa() {
		return justificativa;
	}

	public SituacaoSolicitacaoAcessoTrilha getSituacao() {
		return situacao;
	}

	public @Nullable String getParecer() {
		return parecer;
	}
}
