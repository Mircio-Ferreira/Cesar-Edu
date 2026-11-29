package cesar.edu.cesaredu.aplicacao.cesaredu.aviso;

import cesar.edu.cesaredu.aplicacao.cesaredu.aviso.spi.IAvisoAplicacaoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.aviso.Aviso;
import cesar.edu.cesaredu.dominio.cesaredu.aviso.AvisoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.aviso.AvisoServico;
import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

public final class AvisoAplicacaoServico extends
		AgregadoAplicacaoServicoAbstrato<AvisoIdentificador, Aviso, AgregadoAutorizacoes<Aviso>, AvisoProjecao, AvisoConsulta> {
	public AvisoAplicacaoServico(IAvisoAplicacaoRepositorio repositorio, AvisoServico servico) {
		super(repositorio, servico);
	}
}
