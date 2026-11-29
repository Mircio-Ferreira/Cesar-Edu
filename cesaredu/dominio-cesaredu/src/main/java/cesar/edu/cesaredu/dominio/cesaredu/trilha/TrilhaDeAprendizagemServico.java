package cesar.edu.cesaredu.dominio.cesaredu.trilha;

import java.util.Objects;
import java.util.Optional;

import cesar.edu.cesaredu.dominio.cesaredu.trilha.spi.ITrilhaDeAprendizagemRepositorio;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

public final class TrilhaDeAprendizagemServico extends
		AgregadoServicoAbstrato<TrilhaDeAprendizagemIdentificador, TrilhaDeAprendizagem, AgregadoAutorizacoes<TrilhaDeAprendizagem>> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe trilha com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe trilha com o identificador %s";

	private final AcessoGestorTrilha acessoGestorTrilha;
	public TrilhaDeAprendizagemServico(ISegurancaServico segurancaServico,
			ITrilhaDeAprendizagemRepositorio repositorio, AcessoGestorTrilha acessoGestorTrilha) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		Objects.requireNonNull(repositorio);
		this.acessoGestorTrilha = Objects.requireNonNull(acessoGestorTrilha);
	}

	@Override
	public AgregadoAutorizacoes<TrilhaDeAprendizagem> criarAutorizacoes(
			Optional<TrilhaDeAprendizagemIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var buscar = identificador.map(acessoGestorTrilha::responsavel).orElseGet(acessoGestorTrilha::gestorAtivo);
		return new AgregadoAutorizacoes<>(false, buscar, false, false);
	}
}
