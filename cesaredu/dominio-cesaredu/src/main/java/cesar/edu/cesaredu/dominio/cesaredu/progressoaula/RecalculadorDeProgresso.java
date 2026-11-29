package cesar.edu.cesaredu.dominio.cesaredu.progressoaula;

import java.util.Objects;

import cesar.edu.cesaredu.dominio.cesaredu.evento.IObservador;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.spi.IMatriculaCursoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.spi.IProgressoAulaRepositorio;

/** Observador de AulaConcluida: recalcula o percentual da matrícula e a conclui em 100% (AMANDA-F2 RN2). */
public final class RecalculadorDeProgresso implements IObservador<AulaConcluida> {
	private final IMatriculaCursoRepositorio matriculaRepositorio;
	private final IProgressoAulaRepositorio progressoRepositorio;

	public RecalculadorDeProgresso(IMatriculaCursoRepositorio matriculaRepositorio,
			IProgressoAulaRepositorio progressoRepositorio) {
		this.matriculaRepositorio = Objects.requireNonNull(matriculaRepositorio);
		this.progressoRepositorio = Objects.requireNonNull(progressoRepositorio);
	}

	@Override
	public Class<AulaConcluida> getTipoEvento() {
		return AulaConcluida.class;
	}

	@Override
	public void notificar(AulaConcluida evento) {
		Objects.requireNonNull(evento);
		var matricula = matriculaRepositorio.buscarPorIdentificador(evento.matricula());
		var totalAulas = progressoRepositorio.contarAulasDoCurso(matricula.getCurso());
		var aulasConcluidas = progressoRepositorio.contarConcluidas(evento.matricula());
		matriculaRepositorio.alterar(matricula.atualizarProgresso(aulasConcluidas, totalAulas));
	}
}
