package cesar.edu.cesaredu.aplicacao.cesaredu.aviso;

import cesar.edu.cesaredu.aplicacao.cesaredu.aviso.spi.IAvisoAplicacaoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.aviso.Aviso;
import cesar.edu.cesaredu.dominio.cesaredu.aviso.AvisoIdentificador;
import java.util.Objects;

import cesar.edu.cesaredu.dominio.cesaredu.aviso.AvisoServico;
import dev.sauloaraujo.d5.framework.aplicacao.IConsultaResultado;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

public final class AvisoAplicacaoServico extends
		AgregadoAplicacaoServicoAbstrato<AvisoIdentificador, Aviso, AgregadoAutorizacoes<Aviso>, AvisoProjecao, AvisoConsulta> {
	private final AvisoServico servico;

	public AvisoAplicacaoServico(IAvisoAplicacaoRepositorio repositorio, AvisoServico servico) {
		super(repositorio, servico);

		this.servico = Objects.requireNonNull(servico);
	}

	/**
	 * A pesquisa segue a mesma regra do feed (RN3): quem não é o gestor responsável nem aluno com vínculo ativo na
	 * trilha recebe 403, e não uma lista vazia.
	 */
	@Override
	public IConsultaResultado<AvisoProjecao> pesquisar(AvisoConsulta consulta) {
		Objects.requireNonNull(consulta);

		consulta.getTrilha().map(TrilhaDeAprendizagemIdentificador::new).ifPresent(servico::validarLeitura);
		return super.pesquisar(consulta);
	}
}
