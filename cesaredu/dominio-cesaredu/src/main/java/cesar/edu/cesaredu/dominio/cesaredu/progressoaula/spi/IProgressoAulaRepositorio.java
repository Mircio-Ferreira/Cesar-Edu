package cesar.edu.cesaredu.dominio.cesaredu.progressoaula.spi;

import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.ProgressoAula;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.ProgressoAulaIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IProgressoAulaRepositorio extends IAgregadoRepositorio<ProgressoAulaIdentificador, ProgressoAula> {
	boolean existeConcluida(MatriculaCursoIdentificador matricula, AulaIdentificador aula);

	int contarConcluidas(MatriculaCursoIdentificador matricula);

	/** Total de aulas ativas do curso, em todos os seus módulos. */
	int contarAulasDoCurso(CursoIdentificador curso);

	/** Verifica se a aula está ativa e pertence a um módulo do curso. */
	boolean aulaPertenceAoCurso(AulaIdentificador aula, CursoIdentificador curso);
}
