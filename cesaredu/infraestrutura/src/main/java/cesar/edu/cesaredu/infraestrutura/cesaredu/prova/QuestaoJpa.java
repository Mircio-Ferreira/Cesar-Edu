package cesar.edu.cesaredu.infraestrutura.cesaredu.prova;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import cesar.edu.cesaredu.dominio.cesaredu.prova.Questao;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "QUE_QUESTAO")
public class QuestaoJpa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "QUE_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "QUE_ENUNCIADO")
	@NotNull
	@Size(max = Questao.TAMANHO_ENUNCIADO)
	private String enunciado;

	// O agregado é carregado por inteiro: as consultas GET não executam em transação.
	@OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
	@JoinColumn(name = "QUE_ID", nullable = false)
	@OrderColumn(name = "ALT_INDICE")
	private List<AlternativaJpa> alternativas = new ArrayList<>();

	protected QuestaoJpa() {
	}

	public QuestaoJpa(String enunciado, List<AlternativaJpa> alternativas) {
		this.enunciado = enunciado;
		this.alternativas = new ArrayList<>(alternativas);
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public String getEnunciado() {
		return enunciado;
	}

	public List<AlternativaJpa> getAlternativas() {
		return alternativas;
	}
}
