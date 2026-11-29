package cesar.edu.cesaredu.aplicacao.cesaredu.progressoaula;

import cesar.edu.cesaredu.aplicacao.cesaredu.progressoaula.spi.IProgressoAulaAplicacaoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.ProgressoAula;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.ProgressoAulaAutorizacoes;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.ProgressoAulaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.ProgressoAulaServico;
import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;

public final class ProgressoAulaAplicacaoServico extends
		AgregadoAplicacaoServicoAbstrato<ProgressoAulaIdentificador, ProgressoAula, ProgressoAulaAutorizacoes, ProgressoAulaProjecao, ProgressoAulaConsulta> {
	public ProgressoAulaAplicacaoServico(IProgressoAulaAplicacaoRepositorio repositorio, ProgressoAulaServico servico) {
		super(repositorio, servico);
	}
}
