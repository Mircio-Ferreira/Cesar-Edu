package cesar.edu.cesaredu.infraestrutura.cesaredu.solicitacaoacessotrilha;

import java.util.List;
import java.util.Objects;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.SolicitacaoAcessoTrilha;
import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.SolicitacaoAcessoTrilhaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.SituacaoSolicitacaoAcessoTrilha;
import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.spi.ISolicitacaoAcessoTrilhaRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.AcessoGestorTrilha;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

@Component
@Primary
public final class SolicitacaoAcessoProtegida implements ISolicitacaoAcessoTrilhaRepositorio {
	private static final String SOMENTE_GESTOR_RESPONSAVEL = "Somente o gestor responsável pode acessar a solicitação";
	private static final String DECISAO_IRREVERSIVEL = "A solicitação já foi decidida e não pode ser alterada";
	private static final String DECISAO_DEFINITIVA = "A solicitação só pode receber uma decisão definitiva";

	private final SolicitacaoAcessoTrilhaRepositorio repositorioReal;
	private final AcessoGestorTrilha acessoGestorTrilha;

	public SolicitacaoAcessoProtegida(SolicitacaoAcessoTrilhaRepositorio repositorioReal,
			AcessoGestorTrilha acessoGestorTrilha) {
		this.repositorioReal = Objects.requireNonNull(repositorioReal);
		this.acessoGestorTrilha = Objects.requireNonNull(acessoGestorTrilha);
	}

	@Override
	public SolicitacaoAcessoTrilha incluir(SolicitacaoAcessoTrilha solicitacao) {
		return repositorioReal.incluir(Objects.requireNonNull(solicitacao));
	}

	@Override
	public boolean existePorIdentificador(SolicitacaoAcessoTrilhaIdentificador identificador) {
		return repositorioReal.existePorIdentificador(Objects.requireNonNull(identificador));
	}

	@Override
	public SolicitacaoAcessoTrilha buscarPorIdentificador(SolicitacaoAcessoTrilhaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		if (!repositorioReal.existePorIdentificador(identificador)) {
			throw new NaoAutorizadoExcecao(SOMENTE_GESTOR_RESPONSAVEL);
		}
		var solicitacao = repositorioReal.buscarPorIdentificador(identificador);
		validarResponsavel(solicitacao);
		return solicitacao;
	}

	@Override
	public void alterar(SolicitacaoAcessoTrilha solicitacao) {
		Objects.requireNonNull(solicitacao);
		var identificador = solicitacao.getIdentificador().orElseThrow();
		var atual = buscarPorIdentificador(identificador);
		if (atual.getSituacao() != SituacaoSolicitacaoAcessoTrilha.PENDENTE) {
			throw new IllegalArgumentException(DECISAO_IRREVERSIVEL);
		}
		if (!atual.getServidor().equals(solicitacao.getServidor())
				|| !atual.getTrilha().equals(solicitacao.getTrilha())
				|| !atual.getJustificativa().equals(solicitacao.getJustificativa())
				|| solicitacao.getSituacao() == SituacaoSolicitacaoAcessoTrilha.PENDENTE) {
			throw new IllegalArgumentException(DECISAO_DEFINITIVA);
		}
		repositorioReal.alterar(solicitacao);
	}

	@Override
	public void excluir(SolicitacaoAcessoTrilhaIdentificador identificador) {
		throw new NaoAutorizadoExcecao("Solicitações de acesso não podem ser excluídas");
	}

	@Override
	public List<SolicitacaoAcessoTrilha> pesquisarPendentesPorGestor(UsuarioIdentificador gestor) {
		Objects.requireNonNull(gestor);
		var autenticado = acessoGestorTrilha.gestorAutenticado()
				.orElseThrow(() -> new NaoAutorizadoExcecao(SOMENTE_GESTOR_RESPONSAVEL));
		if (!autenticado.equals(gestor)) {
			throw new NaoAutorizadoExcecao(SOMENTE_GESTOR_RESPONSAVEL);
		}
		return repositorioReal.pesquisarPendentesPorGestor(gestor);
	}

	@Override
	public boolean existePendentePorServidorETrilha(UsuarioIdentificador servidor,
			TrilhaDeAprendizagemIdentificador trilha) {
		return repositorioReal.existePendentePorServidorETrilha(Objects.requireNonNull(servidor),
				Objects.requireNonNull(trilha));
	}

	private void validarResponsavel(SolicitacaoAcessoTrilha solicitacao) {
		if (!acessoGestorTrilha.responsavel(solicitacao.getTrilha())) {
			throw new NaoAutorizadoExcecao(SOMENTE_GESTOR_RESPONSAVEL);
		}
	}
}
