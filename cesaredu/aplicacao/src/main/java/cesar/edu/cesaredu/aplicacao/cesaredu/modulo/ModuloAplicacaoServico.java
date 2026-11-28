package cesar.edu.cesaredu.aplicacao.cesaredu.modulo;

import cesar.edu.cesaredu.aplicacao.cesaredu.modulo.spi.IModuloAplicacaoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.modulo.Modulo;
import cesar.edu.cesaredu.dominio.cesaredu.modulo.ModuloIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.modulo.ModuloServico;
import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import dev.sauloaraujo.d5.framework.aplicacao.IConsultaResultado;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoServico;

public final class ModuloAplicacaoServico extends AgregadoAplicacaoServicoAbstrato<ModuloIdentificador, Modulo, AgregadoAutorizacoes<Modulo>, ModuloProjecao, ModuloConsulta> {
	private final CursoServico cursoServico;
	public ModuloAplicacaoServico(IModuloAplicacaoRepositorio repositorio, ModuloServico servico, CursoServico cursoServico) { super(repositorio, servico); this.cursoServico = cursoServico; }
	@Override public IConsultaResultado<ModuloProjecao> pesquisar(ModuloConsulta consulta) {
		var curso = consulta.getCurso().orElseThrow(() -> new NaoAutorizadoExcecao("Informe o curso para pesquisar módulos"));
		if (!cursoServico.podeVisualizar(curso)) throw new NaoAutorizadoExcecao("Ação não autorizada");
		return super.pesquisar(consulta);
	}
}
