package cesar.edu.cesaredu.infraestrutura.cesaredu.material;

import org.jspecify.annotations.Nullable;
import java.util.Objects;
import cesar.edu.cesaredu.dominio.cesaredu.material.Material;
import cesar.edu.cesaredu.dominio.cesaredu.material.TipoMaterial;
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
import cesar.edu.cesaredu.infraestrutura.cesaredu.aula.AulaJpa;

@Entity @Table(name = "MAT_MATERIAL")
public class MaterialJpa implements IAgregadoJpa<Material> {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "MAT_ID") private @Nullable Long identificador;
	@Column(name = "AUL_ID", nullable = false) private Long aula;
	@ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "AUL_ID", insertable = false, updatable = false)
	private @Nullable AulaJpa aulaRelacionamento;
	@Column(name = "MAT_TITULO", nullable = false, length = Material.TAMANHO_TITULO) private String titulo = "";
	@Column(name = "MAT_DESCRICAO", nullable = false, length = Material.TAMANHO_DESCRICAO) private String descricao = "";
	@Enumerated(EnumType.STRING) @Column(name = "MAT_TIPO", nullable = false, length = 30) private TipoMaterial tipo = TipoMaterial.LINK_EXTERNO;
	@Column(name = "MAT_REFERENCIA", nullable = false, length = Material.TAMANHO_REFERENCIA) private String referencia = "";
	protected MaterialJpa() { }
	MaterialJpa(@Nullable Long identificador, Long aula, String titulo, String descricao, TipoMaterial tipo, String referencia) {
		this.identificador = identificador; this.aula = aula; this.titulo = titulo; this.descricao = descricao; this.tipo = tipo; this.referencia = referencia;
	}
	public Long getIdentificador() { return Objects.requireNonNull(identificador); }
	public Long getAula() { return aula; }
	public String getTitulo() { return titulo; }
	public String getDescricao() { return descricao; }
	public TipoMaterial getTipo() { return tipo; }
	public String getReferencia() { return referencia; }
}
