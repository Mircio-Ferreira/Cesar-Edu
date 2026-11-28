package cesar.edu.cesaredu.infraestrutura.cesaredu.modulo;

import org.jspecify.annotations.Nullable;
import java.util.Objects;
import cesar.edu.cesaredu.dominio.cesaredu.modulo.Modulo;
import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import cesar.edu.cesaredu.infraestrutura.cesaredu.curso.CursoJpa;

@Entity @Table(name = "MOD_MODULO")
public class ModuloJpa implements IAgregadoJpa<Modulo> {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "MOD_ID") private @Nullable Long identificador;
	@Column(name = "CUR_ID", nullable = false) private Long curso;
	@ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "CUR_ID", insertable = false, updatable = false)
	private @Nullable CursoJpa cursoRelacionamento;
	@Column(name = "MOD_TITULO", nullable = false, length = Modulo.TAMANHO_TITULO) private String titulo = "";
	@Column(name = "MOD_DESCRICAO", nullable = false, length = Modulo.TAMANHO_DESCRICAO) private String descricao = "";
	@Column(name = "MOD_POSICAO", nullable = false) private int posicao;
	protected ModuloJpa() { }
	ModuloJpa(@Nullable Long identificador, Long curso, String titulo, String descricao, int posicao) {
		this.identificador = identificador; this.curso = curso; this.titulo = titulo; this.descricao = descricao; this.posicao = posicao;
	}
	public Long getIdentificador() { return Objects.requireNonNull(identificador); }
	public Long getCurso() { return curso; }
	public String getTitulo() { return titulo; }
	public String getDescricao() { return descricao; }
	public int getPosicao() { return posicao; }
}
