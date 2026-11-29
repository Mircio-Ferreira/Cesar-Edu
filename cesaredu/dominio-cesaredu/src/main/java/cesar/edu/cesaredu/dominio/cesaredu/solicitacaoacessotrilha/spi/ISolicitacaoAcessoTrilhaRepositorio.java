package cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.spi;

import java.util.List;

import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.SolicitacaoAcessoTrilha;
import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.SolicitacaoAcessoTrilhaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface ISolicitacaoAcessoTrilhaRepositorio
		extends IAgregadoRepositorio<SolicitacaoAcessoTrilhaIdentificador, SolicitacaoAcessoTrilha> {
	List<SolicitacaoAcessoTrilha> pesquisarPendentesPorGestor(UsuarioIdentificador gestor);

	boolean existePendentePorServidorETrilha(UsuarioIdentificador servidor,
			TrilhaDeAprendizagemIdentificador trilha);
}
