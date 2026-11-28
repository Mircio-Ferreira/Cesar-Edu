package cesar.edu.cesaredu.infraestrutura.cesaredu.curso;

import cesar.edu.cesaredu.dominio.cesaredu.curso.Curso;
import cesar.edu.cesaredu.dominio.cesaredu.curso.SituacaoCurso;
import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import org.jspecify.annotations.Nullable;
import java.util.Objects;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CUR_CURSO")
public class CursoJpa implements IAgregadoJpa<Curso> {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "CUR_ID")
	private @Nullable Long identificador;
	@Column(name = "CUR_TITULO", nullable = false, length = Curso.TAMANHO_TITULO) private String titulo = "";
	@Column(name = "CUR_DESCRICAO", nullable = false, length = Curso.TAMANHO_DESCRICAO) private String descricao = "";
	@Enumerated(EnumType.STRING) @Column(name = "CUR_SITUACAO", nullable = false, length = 20) private SituacaoCurso situacao = SituacaoCurso.RASCUNHO;
	@Column(name = "CUR_PROFESSOR", nullable = false, length = 100) private String professorResponsavel = "";

	protected CursoJpa() { }
	CursoJpa(@Nullable Long identificador, String titulo, String descricao, SituacaoCurso situacao, String professorResponsavel) {
		this.identificador = identificador; this.titulo = titulo; this.descricao = descricao;
		this.situacao = situacao; this.professorResponsavel = professorResponsavel;
	}
	public Long getIdentificador() { return Objects.requireNonNull(identificador); }
	public String getTitulo() { return titulo; }
	public String getDescricao() { return descricao; }
	public SituacaoCurso getSituacao() { return situacao; }
	public String getProfessorResponsavel() { return professorResponsavel; }
}
