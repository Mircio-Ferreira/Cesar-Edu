package cesar.edu.cesaredu.infraestrutura.cesaredu.tentativaprova;

import org.jspecify.annotations.Nullable;

import cesar.edu.cesaredu.dominio.cesaredu.prova.Alternativa;
import cesar.edu.cesaredu.dominio.cesaredu.prova.Questao;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Revisão de uma questão da tentativa (MIRCIO-F1 RN9). A posição vem da coluna de ordem da coleção da tentativa. */
@Entity
@Table(name = "RTP_RESPOSTA_TENTATIVA")
public class RespostaTentativaJpa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "RTP_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "RTP_ENUNCIADO")
	@NotNull
	@Size(max = Questao.TAMANHO_ENUNCIADO)
	private String enunciado;

	@Column(name = "RTP_MARCADA")
	@NotNull
	@Size(max = Alternativa.TAMANHO_TEXTO)
	private String marcada;

	@Column(name = "RTP_CORRETA")
	@NotNull
	@Size(max = Alternativa.TAMANHO_TEXTO)
	private String correta;

	@Column(name = "RTP_ACERTOU")
	private boolean acertou;

	protected RespostaTentativaJpa() {
	}

	public RespostaTentativaJpa(String enunciado, String marcada, String correta, boolean acertou) {
		this.enunciado = enunciado;
		this.marcada = marcada;
		this.correta = correta;
		this.acertou = acertou;
	}

	public String getEnunciado() {
		return enunciado;
	}

	public String getMarcada() {
		return marcada;
	}

	public String getCorreta() {
		return correta;
	}

	public boolean isAcertou() {
		return acertou;
	}
}
