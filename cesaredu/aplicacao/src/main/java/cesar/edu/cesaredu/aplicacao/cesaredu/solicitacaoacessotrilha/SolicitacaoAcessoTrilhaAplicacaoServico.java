package cesar.edu.cesaredu.aplicacao.cesaredu.solicitacaoacessotrilha;

import java.util.List;
import java.util.Objects;

import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.SolicitacaoAcessoTrilhaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.SolicitacaoAcessoTrilhaServico;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;

public final class SolicitacaoAcessoTrilhaAplicacaoServico {
	private final SolicitacaoAcessoTrilhaServico solicitacaoServico;

	public SolicitacaoAcessoTrilhaAplicacaoServico(SolicitacaoAcessoTrilhaServico solicitacaoServico) {
		this.solicitacaoServico = Objects.requireNonNull(solicitacaoServico);
	}

	public List<SolicitacaoAcessoTrilhaProjecao> buscarPendentes() {
		return solicitacaoServico.buscarPendentes().stream().map(SolicitacaoAcessoTrilhaProjecao::new).toList();
	}

	public SolicitacaoAcessoTrilhaProjecao solicitar(String trilha, String justificativa) {
		Objects.requireNonNull(trilha);
		Objects.requireNonNull(justificativa);
		return new SolicitacaoAcessoTrilhaProjecao(
				solicitacaoServico.solicitar(new TrilhaDeAprendizagemIdentificador(trilha), justificativa));
	}

	public void aprovar(String identificador) {
		solicitacaoServico.aprovar(new SolicitacaoAcessoTrilhaIdentificador(Objects.requireNonNull(identificador)));
	}

	public void rejeitar(String identificador, String parecer) {
		Objects.requireNonNull(parecer);
		solicitacaoServico.rejeitar(
				new SolicitacaoAcessoTrilhaIdentificador(Objects.requireNonNull(identificador)), parecer);
	}
}
