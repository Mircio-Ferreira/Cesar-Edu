package cesar.edu.cesaredu.ui.backend.cesaredu.contas;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import cesar.edu.cesaredu.aplicacao.cesaredu.contas.CadastroContasAplicacaoServico;
import cesar.edu.cesaredu.aplicacao.cesaredu.contas.ICredencialProvisoriaServico;
import cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha.MatriculaTrilhaServico;
import cesar.edu.cesaredu.dominio.cesaredu.professor.ProfessorServico;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.AcessoGestorTrilha;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.spi.ITrilhaDeAprendizagemRepositorio;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

@Configuration
public class CadastroContasConfiguracao {
	@Bean
	AcessoGestorTrilha acessoGestorTrilha(ISegurancaServico segurancaServico,
			ITrilhaDeAprendizagemRepositorio repositorio) {
		return new AcessoGestorTrilha(segurancaServico, repositorio);
	}

	@Bean
	CadastroContasAplicacaoServico cadastroContasAplicacaoServico(ProfessorServico professorServico,
			MatriculaTrilhaServico matriculaTrilhaServico,
			ICredencialProvisoriaServico credencialProvisoriaServico) {
		return new CadastroContasAplicacaoServico(professorServico, matriculaTrilhaServico,
				credencialProvisoriaServico);
	}
}
