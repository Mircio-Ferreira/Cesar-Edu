package cesar.edu.cesaredu.infraestrutura.cesaredu.prova;

import org.jspecify.annotations.Nullable;

import cesar.edu.cesaredu.dominio.cesaredu.prova.Alternativa;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "ALT_ALTERNATIVA")
public class AlternativaJpa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ALT_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "ALT_TEXTO")
	@NotNull
	@Size(max = Alternativa.TAMANHO_TEXTO)
	private String texto;

	@Column(name = "ALT_CORRETA")
	private boolean correta;

	protected AlternativaJpa() {
	}

	public AlternativaJpa(String texto, boolean correta) {
		this.texto = texto;
		this.correta = correta;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public String getTexto() {
		return texto;
	}

	public boolean isCorreta() {
		return correta;
	}
}
