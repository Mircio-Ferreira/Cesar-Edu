package cesar.edu.cesaredu.aplicacao.cesaredu.aula;

import cesar.edu.cesaredu.aplicacao.cesaredu.aula.spi.IAulaAplicacaoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.aula.Aula;
import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaAutorizacoes;
import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaServico;
import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import dev.sauloaraujo.d5.framework.aplicacao.IConsultaResultado;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import cesar.edu.cesaredu.dominio.cesaredu.modulo.ModuloServico;
import java.util.Optional;

public final class AulaAplicacaoServico extends AgregadoAplicacaoServicoAbstrato<AulaIdentificador, Aula, AulaAutorizacoes, AulaProjecao, AulaConsulta> {
	private final ModuloServico moduloServico;
	public AulaAplicacaoServico(IAulaAplicacaoRepositorio repositorio, AulaServico servico, ModuloServico moduloServico) { super(repositorio, servico); this.moduloServico = moduloServico; }
	@Override public IConsultaResultado<AulaProjecao> pesquisar(AulaConsulta consulta) {
		var modulo = consulta.getModulo().orElseThrow(() -> new NaoAutorizadoExcecao("Informe o módulo para pesquisar aulas"));
		if (!moduloServico.criarAutorizacoes(Optional.of(modulo)).getBuscar()) throw new NaoAutorizadoExcecao("Ação não autorizada");
		return super.pesquisar(consulta);
	}
}
