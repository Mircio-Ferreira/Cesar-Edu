package cesar.edu.cesaredu.dominio.cesaredu.curso;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import cesar.edu.cesaredu.dominio.cesaredu.professor.ProfessorIdentificador;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

public final class Curso implements IAgregado<CursoIdentificador> {
	public static final int TAMANHO_TITULO = 150;
	public static final int TAMANHO_DESCRICAO = 1000;

	private final Optional<CursoIdentificador> identificador;
	private final String titulo;
	private final String descricao;
	private final SituacaoCurso situacao;
	private final ProfessorIdentificador professorResponsavel;

	public Curso(Optional<CursoIdentificador> identificador, String titulo, String descricao,
			SituacaoCurso situacao, ProfessorIdentificador professorResponsavel) {
		this.identificador = Objects.requireNonNull(identificador);
		this.titulo = validarTexto(titulo, TAMANHO_TITULO, "Título do curso");
		this.descricao = validarTexto(descricao, TAMANHO_DESCRICAO, "Descrição do curso");
		this.situacao = Objects.requireNonNull(situacao);
		this.professorResponsavel = Objects.requireNonNull(professorResponsavel);
	}

	private static String validarTexto(String valor, int tamanho, String nome) {
		Validate.notBlank(valor, "%s em branco", nome);
		Validate.isTrue(valor.length() <= tamanho, "%s deve possuir no máximo %d caracteres", nome, tamanho);
		return valor.trim();
	}

	@Override public Optional<CursoIdentificador> getIdentificador() { return identificador; }
	public String getTitulo() { return titulo; }
	public String getDescricao() { return descricao; }
	public SituacaoCurso getSituacao() { return situacao; }
	public ProfessorIdentificador getProfessorResponsavel() { return professorResponsavel; }

	public Curso arquivar() {
		return new Curso(identificador, titulo, descricao, SituacaoCurso.ARQUIVADO, professorResponsavel);
	}
}
