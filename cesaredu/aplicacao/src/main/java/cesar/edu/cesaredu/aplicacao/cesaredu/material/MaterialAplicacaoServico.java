package cesar.edu.cesaredu.aplicacao.cesaredu.material;

import cesar.edu.cesaredu.aplicacao.cesaredu.material.spi.IMaterialAplicacaoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.material.Material;
import cesar.edu.cesaredu.dominio.cesaredu.material.MaterialIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.material.MaterialServico;
import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import dev.sauloaraujo.d5.framework.aplicacao.IConsultaResultado;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaServico;
import java.util.Optional;

public final class MaterialAplicacaoServico extends AgregadoAplicacaoServicoAbstrato<MaterialIdentificador, Material, AgregadoAutorizacoes<Material>, MaterialProjecao, MaterialConsulta> {
	private final AulaServico aulaServico;
	public MaterialAplicacaoServico(IMaterialAplicacaoRepositorio repositorio, MaterialServico servico, AulaServico aulaServico) { super(repositorio, servico); this.aulaServico = aulaServico; }
	@Override public IConsultaResultado<MaterialProjecao> pesquisar(MaterialConsulta consulta) {
		var aula = consulta.getAula().orElseThrow(() -> new NaoAutorizadoExcecao("Informe a aula para pesquisar materiais"));
		if (!aulaServico.criarAutorizacoes(Optional.of(aula)).getBuscar()) throw new NaoAutorizadoExcecao("Ação não autorizada");
		return super.pesquisar(consulta);
	}
}
