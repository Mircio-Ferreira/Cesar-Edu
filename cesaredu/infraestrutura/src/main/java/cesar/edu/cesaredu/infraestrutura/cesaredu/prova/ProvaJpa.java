package cesar.edu.cesaredu.infraestrutura.cesaredu.prova;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import cesar.edu.cesaredu.dominio.cesaredu.prova.Prova;
import cesar.edu.cesaredu.infraestrutura.cesaredu.curso.CursoJpa;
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
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "PRO_PROVA")
public class ProvaJpa implements IAgregadoJpa<Prova> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "PRO_ID", updatable = false)
	private @Nullable Long identificador;

	// A unicidade de CUR_ID garante, sob concorrência, no máximo uma prova por curso.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "CUR_ID", unique = true)
	@NotNull
	private CursoJpa curso;

	@Column(name = "PRO_NOTA_CORTE")
	private int notaCorte;

	// O agregado é carregado por inteiro: as consultas GET não executam em transação.
	@OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
	@JoinColumn(name = "PRO_ID", nullable = false)
	@OrderColumn(name = "QUE_INDICE")
	private List<QuestaoJpa> questoes = new ArrayList<>();

	protected ProvaJpa() {
	}

	public ProvaJpa(@Nullable Long identificador, CursoJpa curso, int notaCorte, List<QuestaoJpa> questoes) {
		this.identificador = identificador;
		this.curso = curso;
		this.notaCorte = notaCorte;
		this.questoes = new ArrayList<>(questoes);
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public CursoJpa getCurso() {
		return curso;
	}

	public int getNotaCorte() {
		return notaCorte;
	}

	public List<QuestaoJpa> getQuestoes() {
		return questoes;
	}
}
