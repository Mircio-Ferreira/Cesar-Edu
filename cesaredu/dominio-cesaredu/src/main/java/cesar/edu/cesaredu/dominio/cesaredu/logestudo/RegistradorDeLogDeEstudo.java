package cesar.edu.cesaredu.dominio.cesaredu.logestudo;

import java.util.Objects;

import cesar.edu.cesaredu.dominio.cesaredu.evento.IObservador;
import cesar.edu.cesaredu.dominio.cesaredu.logestudo.spi.ILogEstudoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.spi.IMatriculaCursoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.AulaConcluida;

/**
 * Observador de AulaConcluida: na primeira aula concluída do dia, grava o log de estudo do servidor, que
 * alimenta a sequência de dias consecutivos (AMANDA-F2 RN3).
 */
public final class RegistradorDeLogDeEstudo implements IObservador<AulaConcluida> {
	private final IMatriculaCursoRepositorio matriculaRepositorio;
	private final ILogEstudoRepositorio logRepositorio;

	public RegistradorDeLogDeEstudo(IMatriculaCursoRepositorio matriculaRepositorio,
			ILogEstudoRepositorio logRepositorio) {
		this.matriculaRepositorio = Objects.requireNonNull(matriculaRepositorio);
		this.logRepositorio = Objects.requireNonNull(logRepositorio);
	}

	@Override
	public Class<AulaConcluida> getTipoEvento() {
		return AulaConcluida.class;
	}

	@Override
	public void notificar(AulaConcluida evento) {
		Objects.requireNonNull(evento);
		var servidor = matriculaRepositorio.buscarPorIdentificador(evento.matricula()).getServidor();
		if (!logRepositorio.existePorServidorEData(servidor, evento.data())) {
			logRepositorio.incluir(LogEstudo.registrar(servidor, evento.data()));
		}
	}
}
