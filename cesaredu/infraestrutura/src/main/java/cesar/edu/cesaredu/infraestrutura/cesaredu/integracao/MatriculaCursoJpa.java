package cesar.edu.cesaredu.infraestrutura.cesaredu.integracao;

import org.jspecify.annotations.Nullable;
import cesar.edu.cesaredu.infraestrutura.cesaredu.curso.CursoJpa;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "MTC_MATRICULA_CURSO")
public class MatriculaCursoJpa {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "MTC_ID") private Long identificador;
	@Column(name = "CUR_ID", nullable = false) private Long curso;
	@ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "CUR_ID", insertable = false, updatable = false)
	private @Nullable CursoJpa cursoRelacionamento;
	@Column(name = "MTC_SERVIDOR", nullable = false, length = 100) private String servidor = "";
	@Column(name = "MTC_SITUACAO", nullable = false, length = 20) private String situacao = "ATIVA";
	protected MatriculaCursoJpa() { }
	public Long getIdentificador() { return identificador; }
	public Long getCurso() { return curso; }
	public String getServidor() { return servidor; }
	public String getSituacao() { return situacao; }
}
