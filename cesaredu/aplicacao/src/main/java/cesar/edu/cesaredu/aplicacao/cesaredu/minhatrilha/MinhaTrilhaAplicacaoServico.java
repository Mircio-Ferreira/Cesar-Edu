package cesar.edu.cesaredu.aplicacao.cesaredu.minhatrilha;

import java.util.List;
import java.util.Objects;

import cesar.edu.cesaredu.aplicacao.cesaredu.minhatrilha.spi.IMinhaTrilhaAplicacaoRepositorio;
import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

/**
 * Lista as trilhas do usuário autenticado (MIRCIO-F3): as do servidor, com matrícula ativa, para ele ler o feed de
 * avisos de cada uma (RN3), e as do gestor, de que ele é responsável, para ele publicar os avisos delas (RN1).
 */
public final class MinhaTrilhaAplicacaoServico {
	public static final String SOMENTE_SERVIDOR_OU_GESTOR = "Somente servidor ou gestor consulta as próprias trilhas";

	private final ISegurancaServico segurancaServico;
	private final IMinhaTrilhaAplicacaoRepositorio repositorio;

	public MinhaTrilhaAplicacaoServico(ISegurancaServico segurancaServico, IMinhaTrilhaAplicacaoRepositorio repositorio) {
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
		this.repositorio = Objects.requireNonNull(repositorio);
	}

	public List<MinhaTrilhaProjecao> listar() {
		var usuario = new UsuarioIdentificador(segurancaServico.getUsuario());
		if (segurancaServico.possuiAutorizacao(Autorizacao.SERVIDOR.name())) {
			return repositorio.listarDoServidor(usuario);
		}
		if (segurancaServico.possuiAutorizacao(Autorizacao.GESTOR.name())) {
			return repositorio.listarDoGestor(usuario);
		}
		throw new NaoAutorizadoExcecao(SOMENTE_SERVIDOR_OU_GESTOR);
	}
}
