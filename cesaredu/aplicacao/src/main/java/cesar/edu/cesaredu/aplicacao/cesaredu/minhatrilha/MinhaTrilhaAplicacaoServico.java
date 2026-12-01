package cesar.edu.cesaredu.aplicacao.cesaredu.minhatrilha;

import java.util.List;
import java.util.Objects;

import cesar.edu.cesaredu.aplicacao.cesaredu.minhatrilha.spi.IMinhaTrilhaAplicacaoRepositorio;
import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

/** Lista as trilhas do servidor autenticado, para ele ler o feed de avisos de cada uma (MIRCIO-F3 RN3). */
public final class MinhaTrilhaAplicacaoServico {
	public static final String SOMENTE_SERVIDOR = "Somente servidor consulta as próprias trilhas";

	private final ISegurancaServico segurancaServico;
	private final IMinhaTrilhaAplicacaoRepositorio repositorio;

	public MinhaTrilhaAplicacaoServico(ISegurancaServico segurancaServico, IMinhaTrilhaAplicacaoRepositorio repositorio) {
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
		this.repositorio = Objects.requireNonNull(repositorio);
	}

	public List<MinhaTrilhaProjecao> listar() {
		if (!segurancaServico.possuiAutorizacao(Autorizacao.SERVIDOR.name())) {
			throw new NaoAutorizadoExcecao(SOMENTE_SERVIDOR);
		}
		return repositorio.listarDoServidor(new UsuarioIdentificador(segurancaServico.getUsuario()));
	}
}
