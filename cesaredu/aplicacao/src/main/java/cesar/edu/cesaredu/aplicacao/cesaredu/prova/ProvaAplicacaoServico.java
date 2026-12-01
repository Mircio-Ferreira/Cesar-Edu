package cesar.edu.cesaredu.aplicacao.cesaredu.prova;

import java.util.Objects;
import java.util.Optional;

import cesar.edu.cesaredu.aplicacao.cesaredu.prova.spi.IProvaAplicacaoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.prova.Prova;
import cesar.edu.cesaredu.dominio.cesaredu.prova.ProvaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.prova.ProvaServico;
import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

public final class ProvaAplicacaoServico extends
		AgregadoAplicacaoServicoAbstrato<ProvaIdentificador, Prova, AgregadoAutorizacoes<Prova>, ProvaProjecao, ProvaConsulta> {
	private final IProvaAplicacaoRepositorio repositorio;
	private final ProvaServico servico;

	public ProvaAplicacaoServico(IProvaAplicacaoRepositorio repositorio, ProvaServico servico) {
		super(repositorio, servico);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.servico = Objects.requireNonNull(servico);
	}

	/**
	 * Desempenho dos servidores na prova. Só o professor responsável pelo curso da prova o consulta (MIRCIO-F1 RN6).
	 *
	 * @throws java.util.NoSuchElementException se a prova não existe
	 * @throws NaoAutorizadoExcecao se o usuário não é o professor responsável
	 */
	public DesempenhoProvaProjecao desempenho(ProvaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		servico.buscar(identificador);
		if (!servico.criarAutorizacoes(Optional.of(identificador)).getAlterar()) {
			throw new NaoAutorizadoExcecao("Ação não autorizada");
		}
		return repositorio.desempenho(identificador);
	}
}
