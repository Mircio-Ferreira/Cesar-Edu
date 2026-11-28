package cesar.edu.cesaredu.infraestrutura.cesaredu.integracao;

import java.time.LocalDate;
import org.jspecify.annotations.Nullable;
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
@Table(name = "CER_CERTIFICADO")
public class CertificadoJpa {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "CER_ID") private Long identificador;
	@Column(name = "MTC_ID", nullable = false) private Long matricula;
	@ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "MTC_ID", insertable = false, updatable = false)
	private @Nullable MatriculaCursoJpa matriculaRelacionamento;
	@Column(name = "CER_DATA_EMISSAO", nullable = false) private LocalDate dataEmissao = LocalDate.now();
	protected CertificadoJpa() { }
	public Long getIdentificador() { return identificador; }
	public Long getMatricula() { return matricula; }
	public LocalDate getDataEmissao() { return dataEmissao; }
}
