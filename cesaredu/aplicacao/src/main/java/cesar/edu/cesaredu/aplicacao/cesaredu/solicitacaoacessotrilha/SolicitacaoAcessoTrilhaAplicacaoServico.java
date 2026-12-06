package cesar.edu.cesaredu.aplicacao.cesaredu.solicitacaoacessotrilha;

import java.util.List;
import java.util.Objects;

import cesar.edu.cesaredu.aplicacao.cesaredu.solicitacaoacessotrilha.spi.ISolicitacaoAcessoTrilhaAplicacaoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.SolicitacaoAcessoTrilhaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.SolicitacaoAcessoTrilhaServico;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;

public final class SolicitacaoAcessoTrilhaAplicacaoServico {
	private final SolicitacaoAcessoTrilhaServico solicitacaoServico;
	private final ISolicitacaoAcessoTrilhaAplicacaoRepositorio repositorio;

	public SolicitacaoAcessoTrilhaAplicacaoServico(SolicitacaoAcessoTrilhaServico solicitacaoServico,
			ISolicitacaoAcessoTrilhaAplicacaoRepositorio repositorio) {
		this.solicitacaoServico = Objects.requireNonNull(solicitacaoServico);
		this.repositorio = Objects.requireNonNull(repositorio);
	}

	public List<SolicitacaoAcessoTrilhaPendenteProjecao> buscarPendentes() {
		return repositorio.detalharPendentes(solicitacaoServico.buscarPendentes());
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
