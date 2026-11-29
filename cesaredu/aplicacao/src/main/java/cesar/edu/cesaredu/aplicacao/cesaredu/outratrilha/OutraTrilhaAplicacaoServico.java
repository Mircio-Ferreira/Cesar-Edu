package cesar.edu.cesaredu.aplicacao.cesaredu.outratrilha;

import java.util.List;
import java.util.Objects;

import cesar.edu.cesaredu.aplicacao.cesaredu.outratrilha.spi.IOutraTrilhaAplicacaoRepositorio;
import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

/** Lista as trilhas que o aluno pode solicitar (AMANDA-F1). Só o servidor consulta; o pedido em si é do `solicitar`. */
public final class OutraTrilhaAplicacaoServico {
	public static final String SOMENTE_SERVIDOR = "Somente servidor consulta as trilhas disponíveis para solicitação";

	private final ISegurancaServico segurancaServico;
	private final IOutraTrilhaAplicacaoRepositorio repositorio;

	public OutraTrilhaAplicacaoServico(ISegurancaServico segurancaServico, IOutraTrilhaAplicacaoRepositorio repositorio) {
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
		this.repositorio = Objects.requireNonNull(repositorio);
	}

	public List<OutraTrilhaProjecao> listar() {
		if (!segurancaServico.possuiAutorizacao(Autorizacao.SERVIDOR.name())) {
			throw new NaoAutorizadoExcecao(SOMENTE_SERVIDOR);
		}
		return repositorio.listarParaServidor(new UsuarioIdentificador(segurancaServico.getUsuario()));
	}
}
