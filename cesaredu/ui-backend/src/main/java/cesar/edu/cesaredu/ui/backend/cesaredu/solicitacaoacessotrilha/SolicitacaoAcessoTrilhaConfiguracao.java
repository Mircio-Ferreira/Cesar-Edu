package cesar.edu.cesaredu.ui.backend.cesaredu.solicitacaoacessotrilha;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import cesar.edu.cesaredu.aplicacao.cesaredu.solicitacaoacessotrilha.SolicitacaoAcessoTrilhaAplicacaoServico;
import cesar.edu.cesaredu.aplicacao.cesaredu.solicitacaoacessotrilha.spi.ISolicitacaoAcessoTrilhaAplicacaoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.SolicitacaoAcessoTrilhaServico;

@Configuration
public class SolicitacaoAcessoTrilhaConfiguracao {
	@Bean
	SolicitacaoAcessoTrilhaAplicacaoServico solicitacaoAcessoTrilhaAplicacaoServico(
			SolicitacaoAcessoTrilhaServico solicitacaoServico,
			ISolicitacaoAcessoTrilhaAplicacaoRepositorio repositorio) {
		return new SolicitacaoAcessoTrilhaAplicacaoServico(solicitacaoServico, repositorio);
	}
}
