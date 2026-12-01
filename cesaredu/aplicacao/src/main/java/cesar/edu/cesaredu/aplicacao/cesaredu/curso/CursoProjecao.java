package cesar.edu.cesaredu.aplicacao.cesaredu.curso;

import cesar.edu.cesaredu.dominio.cesaredu.curso.Curso;
import cesar.edu.cesaredu.dominio.cesaredu.curso.SituacaoCurso;
import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

public interface CursoProjecao extends IProjecao<Curso> {
	Long getIdentificador();
	String getTitulo();
	String getDescricao();
	SituacaoCurso getSituacao();
	String getProfessorResponsavel();
	/** Quantidade de módulos do curso (lado de leitura da tela do professor). */
	Long getQuantidadeModulos();
	/** Quantidade de aulas ativas do curso. */
	Long getQuantidadeAulas();
	/** Soma da duração, em minutos, das aulas ativas. */
	Long getDuracaoMinutos();
	/** Quantidade de servidores matriculados no curso. */
	Long getQuantidadeAlunos();
}
