package cesar.edu.cesaredu.ui.backend.aprendizagem;

import java.time.Clock;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import cesar.edu.cesaredu.aplicacao.cesaredu.logestudo.SequenciaDeEstudoAplicacaoServico;
import cesar.edu.cesaredu.aplicacao.cesaredu.notificacao.NotificacaoAplicacaoServico;
import cesar.edu.cesaredu.aplicacao.cesaredu.outratrilha.OutraTrilhaAplicacaoServico;
import cesar.edu.cesaredu.aplicacao.cesaredu.outratrilha.spi.IOutraTrilhaAplicacaoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.evento.IObservador;
import cesar.edu.cesaredu.dominio.cesaredu.notificacao.NotificadorDeGestor;
import cesar.edu.cesaredu.dominio.cesaredu.notificacao.spi.INotificacaoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.spi.ITrilhaDeAprendizagemRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.spi.IUsuarioRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.evento.PublicadorDeEventos;
import cesar.edu.cesaredu.dominio.cesaredu.logestudo.RegistradorDeLogDeEstudo;
import cesar.edu.cesaredu.dominio.cesaredu.logestudo.spi.ILogEstudoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.spi.IMatriculaCursoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.RecalculadorDeProgresso;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.spi.IProgressoAulaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/**
 * Liga o Observer da aprendizagem (AMANDA-F1 e AMANDA-F2): o D5 registra sozinho apenas serviços e repositórios, por
 * isso os observadores, o publicador de eventos, o relógio e os serviços de leitura são declarados aqui.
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

	// ----- AMANDA-F1: solicitação de acesso a trilhas -----

	/** Observador de SolicitacaoRegistrada: notifica o gestor da trilha (AMANDA-F1 RN3). */
	@Bean
	NotificadorDeGestor notificadorDeGestor(ITrilhaDeAprendizagemRepositorio trilhaRepositorio,
			IUsuarioRepositorio usuarioRepositorio, INotificacaoRepositorio notificacaoRepositorio) {
		return new NotificadorDeGestor(trilhaRepositorio, usuarioRepositorio, notificacaoRepositorio);
	}

	@Bean
	NotificacaoAplicacaoServico notificacaoAplicacaoServico(ISegurancaServico segurancaServico,
			INotificacaoRepositorio notificacaoRepositorio) {
		return new NotificacaoAplicacaoServico(segurancaServico, notificacaoRepositorio);
	}

	@Bean
	OutraTrilhaAplicacaoServico outraTrilhaAplicacaoServico(ISegurancaServico segurancaServico,
			IOutraTrilhaAplicacaoRepositorio repositorio) {
		return new OutraTrilhaAplicacaoServico(segurancaServico, repositorio);
	}
}
