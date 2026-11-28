package cesar.edu.cesaredu.infraestrutura.cesaredu.aula;

import org.jspecify.annotations.Nullable;
import java.util.Objects;
import cesar.edu.cesaredu.dominio.cesaredu.aula.Aula;
import cesar.edu.cesaredu.dominio.cesaredu.aula.SituacaoAula;
import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import cesar.edu.cesaredu.infraestrutura.cesaredu.modulo.ModuloJpa;

@Entity @Table(name = "AUL_AULA")
public class AulaJpa implements IAgregadoJpa<Aula> {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "AUL_ID") private @Nullable Long identificador;
	@Column(name = "MOD_ID", nullable = false) private Long modulo;
	@ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "MOD_ID", insertable = false, updatable = false)
	private @Nullable ModuloJpa moduloRelacionamento;
	@Column(name = "AUL_TITULO", nullable = false, length = Aula.TAMANHO_TITULO) private String titulo = "";
	@Column(name = "AUL_DESCRICAO", nullable = false, length = Aula.TAMANHO_DESCRICAO) private String descricao = "";
	@Column(name = "AUL_DURACAO_MINUTOS", nullable = false) private int duracaoMinutos;
	@Column(name = "AUL_CONTEUDO", nullable = false, length = Aula.TAMANHO_CONTEUDO) private String conteudo = "";
	@Column(name = "AUL_POSICAO", nullable = false) private int posicao;
	@Enumerated(EnumType.STRING) @Column(name = "AUL_SITUACAO", nullable = false, length = 20) private SituacaoAula situacao = SituacaoAula.ATIVA;
	protected AulaJpa() { }
	AulaJpa(@Nullable Long identificador, Long modulo, String titulo, String descricao, int duracaoMinutos, String conteudo, int posicao, SituacaoAula situacao) {
		this.identificador = identificador; this.modulo = modulo; this.titulo = titulo; this.descricao = descricao;
		this.duracaoMinutos = duracaoMinutos; this.conteudo = conteudo; this.posicao = posicao; this.situacao = situacao;
	}
	public Long getIdentificador() { return Objects.requireNonNull(identificador); }
	public Long getModulo() { return modulo; }
	public String getTitulo() { return titulo; }
	public String getDescricao() { return descricao; }
	public int getDuracaoMinutos() { return duracaoMinutos; }
	public String getConteudo() { return conteudo; }
	public int getPosicao() { return posicao; }
	public SituacaoAula getSituacao() { return situacao; }
}
