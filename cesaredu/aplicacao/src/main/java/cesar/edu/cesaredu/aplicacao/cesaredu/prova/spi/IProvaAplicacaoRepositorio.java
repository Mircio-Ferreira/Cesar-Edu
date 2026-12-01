package cesar.edu.cesaredu.aplicacao.cesaredu.prova.spi;

import cesar.edu.cesaredu.aplicacao.cesaredu.prova.DesempenhoProvaProjecao;
import cesar.edu.cesaredu.aplicacao.cesaredu.prova.ProvaConsulta;
import cesar.edu.cesaredu.dominio.cesaredu.prova.ProvaIdentificador;
import cesar.edu.cesaredu.aplicacao.cesaredu.prova.ProvaProjecao;
import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;

public interface IProvaAplicacaoRepositorio extends IAgregadoAplicacaoRepositorio<ProvaProjecao, ProvaConsulta> {
	/** Desempenho dos servidores nas tentativas da prova (lado de leitura). */
	DesempenhoProvaProjecao desempenho(ProvaIdentificador prova);
}
