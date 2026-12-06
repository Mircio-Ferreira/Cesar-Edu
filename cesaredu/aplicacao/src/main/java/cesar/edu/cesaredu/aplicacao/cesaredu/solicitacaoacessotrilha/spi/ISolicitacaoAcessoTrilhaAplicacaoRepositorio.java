package cesar.edu.cesaredu.aplicacao.cesaredu.solicitacaoacessotrilha.spi;

import java.util.List;

import cesar.edu.cesaredu.aplicacao.cesaredu.solicitacaoacessotrilha.SolicitacaoAcessoTrilhaPendenteProjecao;
import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.SolicitacaoAcessoTrilha;

/** Consulta os dados de leitura que não pertencem ao agregado da solicitação. */
public interface ISolicitacaoAcessoTrilhaAplicacaoRepositorio {
	List<SolicitacaoAcessoTrilhaPendenteProjecao> detalharPendentes(List<SolicitacaoAcessoTrilha> solicitacoes);
}
