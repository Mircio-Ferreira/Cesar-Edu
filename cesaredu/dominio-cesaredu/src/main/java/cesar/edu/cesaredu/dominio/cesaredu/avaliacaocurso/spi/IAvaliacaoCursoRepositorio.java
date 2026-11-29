package cesar.edu.cesaredu.dominio.cesaredu.avaliacaocurso.spi;

import cesar.edu.cesaredu.dominio.cesaredu.avaliacaocurso.AvaliacaoCurso;
import cesar.edu.cesaredu.dominio.cesaredu.avaliacaocurso.AvaliacaoCursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCursoIdentificador;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IAvaliacaoCursoRepositorio extends IAgregadoRepositorio<AvaliacaoCursoIdentificador, AvaliacaoCurso> {
	/** Verifica se a matrícula já avaliou o curso (RN2). */
	boolean existePorMatricula(MatriculaCursoIdentificador matricula);

	AvaliacaoCurso buscarPorMatricula(MatriculaCursoIdentificador matricula) throws AgregadoInexistenteExcecao;

	/** Soma das notas de todas as avaliações do curso, para a média (RN3). */
	int somarNotasDoCurso(CursoIdentificador curso);

	/** Quantidade de avaliações do curso, para a média e para o total (RN3). */
	int contarDoCurso(CursoIdentificador curso);
}
