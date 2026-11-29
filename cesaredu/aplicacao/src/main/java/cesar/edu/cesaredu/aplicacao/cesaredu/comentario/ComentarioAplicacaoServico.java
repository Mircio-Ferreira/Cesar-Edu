package cesar.edu.cesaredu.aplicacao.cesaredu.comentario;

import cesar.edu.cesaredu.aplicacao.cesaredu.comentario.spi.IComentarioAplicacaoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.comentario.Comentario;
import cesar.edu.cesaredu.dominio.cesaredu.comentario.ComentarioIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.comentario.ComentarioServico;
import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

public final class ComentarioAplicacaoServico extends
		AgregadoAplicacaoServicoAbstrato<ComentarioIdentificador, Comentario, AgregadoAutorizacoes<Comentario>, ComentarioProjecao, ComentarioConsulta> {
	public ComentarioAplicacaoServico(IComentarioAplicacaoRepositorio repositorio, ComentarioServico servico) {
		super(repositorio, servico);
	}
}
