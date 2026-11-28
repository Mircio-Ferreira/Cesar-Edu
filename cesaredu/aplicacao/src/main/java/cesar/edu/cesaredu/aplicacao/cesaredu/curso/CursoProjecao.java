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
}
