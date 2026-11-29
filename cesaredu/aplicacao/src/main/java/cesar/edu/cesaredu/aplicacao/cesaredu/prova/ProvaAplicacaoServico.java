package cesar.edu.cesaredu.aplicacao.cesaredu.prova;

import cesar.edu.cesaredu.aplicacao.cesaredu.prova.spi.IProvaAplicacaoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.prova.Prova;
import cesar.edu.cesaredu.dominio.cesaredu.prova.ProvaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.prova.ProvaServico;
import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

public final class ProvaAplicacaoServico extends
		AgregadoAplicacaoServicoAbstrato<ProvaIdentificador, Prova, AgregadoAutorizacoes<Prova>, ProvaProjecao, ProvaConsulta> {
	public ProvaAplicacaoServico(IProvaAplicacaoRepositorio repositorio, ProvaServico servico) {
		super(repositorio, servico);
	}
}
