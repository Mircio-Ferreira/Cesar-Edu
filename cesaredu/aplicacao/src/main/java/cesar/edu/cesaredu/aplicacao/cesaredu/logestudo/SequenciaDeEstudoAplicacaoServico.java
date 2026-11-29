package cesar.edu.cesaredu.aplicacao.cesaredu.logestudo;

import java.util.Objects;

import cesar.edu.cesaredu.dominio.cesaredu.logestudo.SequenciaDeEstudo;
import cesar.edu.cesaredu.dominio.cesaredu.logestudo.spi.ILogEstudoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/** Consulta, sem alterar nada, a sequência de dias consecutivos de estudo do usuário autenticado (AMANDA-F2 RN3). */
public final class SequenciaDeEstudoAplicacaoServico {
	private final ISegurancaServico segurancaServico;
	private final ILogEstudoRepositorio logRepositorio;

	public SequenciaDeEstudoAplicacaoServico(ISegurancaServico segurancaServico, ILogEstudoRepositorio logRepositorio) {
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
		this.logRepositorio = Objects.requireNonNull(logRepositorio);
	}

	public SequenciaDeEstudo buscar() {
		var servidor = new UsuarioIdentificador(segurancaServico.getUsuario());
		return SequenciaDeEstudo.de(logRepositorio.listarDatas(servidor));
	}
}
