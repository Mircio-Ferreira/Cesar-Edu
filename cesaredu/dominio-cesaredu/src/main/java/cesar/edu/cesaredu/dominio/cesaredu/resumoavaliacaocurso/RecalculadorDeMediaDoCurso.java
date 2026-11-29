package cesar.edu.cesaredu.dominio.cesaredu.resumoavaliacaocurso;

import java.util.Objects;
import java.util.Optional;

import cesar.edu.cesaredu.dominio.cesaredu.avaliacaocurso.AvaliacaoEnviada;
import cesar.edu.cesaredu.dominio.cesaredu.avaliacaocurso.spi.IAvaliacaoCursoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.evento.IObservador;
import cesar.edu.cesaredu.dominio.cesaredu.resumoavaliacaocurso.spi.IResumoAvaliacaoCursoRepositorio;

/**
 * Observador de AvaliacaoEnviada: recalcula a média aritmética e o total de avaliações do curso, criando o resumo
 * na primeira avaliação (AMANDA-F3 RN3). Ao alterar a própria avaliação, a média muda e o total não.
 */
public final class RecalculadorDeMediaDoCurso implements IObservador<AvaliacaoEnviada> {
	private final IAvaliacaoCursoRepositorio avaliacaoRepositorio;
	private final IResumoAvaliacaoCursoRepositorio resumoRepositorio;

	public RecalculadorDeMediaDoCurso(IAvaliacaoCursoRepositorio avaliacaoRepositorio,
			IResumoAvaliacaoCursoRepositorio resumoRepositorio) {
		this.avaliacaoRepositorio = Objects.requireNonNull(avaliacaoRepositorio);
		this.resumoRepositorio = Objects.requireNonNull(resumoRepositorio);
	}

	@Override
	public Class<AvaliacaoEnviada> getTipoEvento() {
		return AvaliacaoEnviada.class;
	}

	@Override
	public void notificar(AvaliacaoEnviada evento) {
		Objects.requireNonNull(evento);
		var curso = evento.curso();
		var soma = avaliacaoRepositorio.somarNotasDoCurso(curso);
		var total = avaliacaoRepositorio.contarDoCurso(curso);
		if (resumoRepositorio.existePorCurso(curso)) {
			var atual = resumoRepositorio.buscarPorCurso(curso);
			resumoRepositorio.alterar(ResumoAvaliacaoCurso.calcular(atual.getIdentificador(), curso, soma, total));
		} else {
			resumoRepositorio.incluir(ResumoAvaliacaoCurso.calcular(Optional.empty(), curso, soma, total));
		}
	}
}
