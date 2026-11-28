package cesar.edu.cesaredu.aplicacao.cesaredu.curso;

import cesar.edu.cesaredu.aplicacao.cesaredu.curso.spi.ICursoAplicacaoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.curso.Curso;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoAutorizacoes;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoServico;
import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;

public final class CursoAplicacaoServico extends AgregadoAplicacaoServicoAbstrato<CursoIdentificador, Curso, CursoAutorizacoes, CursoProjecao, CursoConsulta> {
	public CursoAplicacaoServico(ICursoAplicacaoRepositorio repositorio, CursoServico servico) { super(repositorio, servico); }
}
