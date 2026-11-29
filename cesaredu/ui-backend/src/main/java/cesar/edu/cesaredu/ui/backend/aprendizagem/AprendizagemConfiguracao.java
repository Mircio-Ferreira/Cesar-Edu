package cesar.edu.cesaredu.ui.backend.aprendizagem;

import java.time.Clock;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import cesar.edu.cesaredu.aplicacao.cesaredu.logestudo.SequenciaDeEstudoAplicacaoServico;
import cesar.edu.cesaredu.dominio.cesaredu.evento.IObservador;
import cesar.edu.cesaredu.dominio.cesaredu.evento.PublicadorDeEventos;
import cesar.edu.cesaredu.dominio.cesaredu.logestudo.RegistradorDeLogDeEstudo;
import cesar.edu.cesaredu.dominio.cesaredu.logestudo.spi.ILogEstudoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.spi.IMatriculaCursoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.RecalculadorDeProgresso;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.spi.IProgressoAulaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/**
 * Liga o Observer da aprendizagem (AMANDA-F2): o D5 registra sozinho apenas serviços e repositórios, por isso os
 * observadores, o publicador de eventos, o relógio e o serviço da sequência de estudo são declarados aqui.
 */
@Configuration
public class AprendizagemConfiguracao {
	@Bean
	Clock relogio() {
		return Clock.systemDefaultZone();
	}

	@Bean
	RecalculadorDeProgresso recalculadorDeProgresso(IMatriculaCursoRepositorio matriculaRepositorio,
			IProgressoAulaRepositorio progressoRepositorio) {
		return new RecalculadorDeProgresso(matriculaRepositorio, progressoRepositorio);
	}

	@Bean
	RegistradorDeLogDeEstudo registradorDeLogDeEstudo(IMatriculaCursoRepositorio matriculaRepositorio,
			ILogEstudoRepositorio logRepositorio) {
		return new RegistradorDeLogDeEstudo(matriculaRepositorio, logRepositorio);
	}

	@Bean
	PublicadorDeEventos publicadorDeEventos(List<IObservador<?>> observadores) {
		return new PublicadorDeEventos(observadores);
	}

	@Bean
	SequenciaDeEstudoAplicacaoServico sequenciaDeEstudoAplicacaoServico(ISegurancaServico segurancaServico,
			ILogEstudoRepositorio logRepositorio) {
		return new SequenciaDeEstudoAplicacaoServico(segurancaServico, logRepositorio);
	}
}
