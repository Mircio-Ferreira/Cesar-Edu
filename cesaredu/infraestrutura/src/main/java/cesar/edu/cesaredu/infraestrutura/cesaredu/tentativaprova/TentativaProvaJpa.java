package cesar.edu.cesaredu.infraestrutura.cesaredu.tentativaprova;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import cesar.edu.cesaredu.dominio.cesaredu.tentativaprova.TentativaProva;
import cesar.edu.cesaredu.infraestrutura.cesaredu.integracao.MatriculaCursoJpa;
import cesar.edu.cesaredu.infraestrutura.cesaredu.prova.ProvaJpa;
import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "TEN_TENTATIVA_PROVA", uniqueConstraints = @UniqueConstraint(columnNames = { "PRO_ID", "MTC_ID",
		"TEN_NUMERO" }))
public class TentativaProvaJpa implements IAgregadoJpa<TentativaProva> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "TEN_ID", updatable = false)
	private @Nullable Long identificador;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "PRO_ID")
	@NotNull
	private ProvaJpa prova;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "MTC_ID")
	@NotNull
	private MatriculaCursoJpa matricula;

	@Column(name = "TEN_NUMERO")
	private int numero;

	@Column(name = "TEN_NOTA")
	private int nota;

	@Column(name = "TEN_NOTA_CORTE_APLICADA")
	private int notaCorteAplicada;

	@Column(name = "TEN_ENVIADA_EM")
	private @Nullable Instant enviadaEm;

	// A tentativa é carregada por inteiro: as consultas GET não executam em transação.
	@OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
	@JoinColumn(name = "TEN_ID", nullable = false)
	@OrderColumn(name = "RTP_INDICE")
	private List<RespostaTentativaJpa> respostas = new ArrayList<>();

	protected TentativaProvaJpa() {
	}

	public TentativaProvaJpa(@Nullable Long identificador, ProvaJpa prova, MatriculaCursoJpa matricula, int numero,
			int nota, int notaCorteAplicada, @Nullable Instant enviadaEm, List<RespostaTentativaJpa> respostas) {
		this.identificador = identificador;
		this.prova = prova;
		this.matricula = matricula;
		this.numero = numero;
		this.nota = nota;
		this.notaCorteAplicada = notaCorteAplicada;
		this.enviadaEm = enviadaEm;
		this.respostas = new ArrayList<>(respostas);
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public ProvaJpa getProva() {
		return prova;
	}

	public MatriculaCursoJpa getMatricula() {
		return matricula;
	}

	public int getNumero() {
		return numero;
	}

	public int getNota() {
		return nota;
	}

	public int getNotaCorteAplicada() {
		return notaCorteAplicada;
	}

	public @Nullable Instant getEnviadaEm() {
		return enviadaEm;
	}

	public List<RespostaTentativaJpa> getRespostas() {
		return respostas;
	}
}
