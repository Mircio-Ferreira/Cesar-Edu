package cesar.edu.cesaredu.dominio.cesaredu.tentativaprova;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.prova.Prova;
import cesar.edu.cesaredu.dominio.cesaredu.prova.ProvaIdentificador;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/**
 * Resultado de uma tentativa de prova. Guarda a nota de corte vigente no momento da tentativa, de modo que
 * alterar depois a nota de corte da prova não muda o resultado das tentativas anteriores.
 */
public final class TentativaProva implements IAgregado<TentativaProvaIdentificador> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe tentativa de prova com o identificador %s";
	public static final int NOTA_MINIMA = 0;
	public static final int NOTA_MAXIMA = 100;

	private final Optional<TentativaProvaIdentificador> identificador;
	private final ProvaIdentificador prova;
	private final MatriculaCursoIdentificador matricula;
	private final int numero;
	private final int nota;
	private final int notaCorteAplicada;

	public TentativaProva(Optional<TentativaProvaIdentificador> identificador, ProvaIdentificador prova,
			MatriculaCursoIdentificador matricula, int numero, int nota, int notaCorteAplicada) {
		this.identificador = Objects.requireNonNull(identificador);
		this.prova = Objects.requireNonNull(prova);
		this.matricula = Objects.requireNonNull(matricula);
		Validate.isTrue(numero >= 1, "O número da tentativa deve ser no mínimo 1");
		this.numero = numero;
		Validate.inclusiveBetween(NOTA_MINIMA, NOTA_MAXIMA, nota, "A nota da tentativa deve estar entre 0 e 100");
		this.nota = nota;
		Validate.isTrue(notaCorteAplicada > Prova.NOTA_CORTE_MINIMA_EXCLUSIVA, Prova.NOTA_CORTE_MINIMA_MENSAGEM);
		Validate.isTrue(notaCorteAplicada <= Prova.NOTA_CORTE_MAXIMA, Prova.NOTA_CORTE_MAXIMA_MENSAGEM);
		this.notaCorteAplicada = notaCorteAplicada;
	}

	/** Registra uma nova tentativa, aplicando a nota de corte que a prova possui neste momento. */
	public static TentativaProva registrar(Prova prova, MatriculaCursoIdentificador matricula, int numero,
			int nota) {
		Objects.requireNonNull(prova);

		return new TentativaProva(Optional.empty(), prova.getIdentificador().orElseThrow(), matricula, numero, nota,
				prova.getNotaCorte());
	}

	@Override
	public Optional<TentativaProvaIdentificador> getIdentificador() {
		return identificador;
	}

	public ProvaIdentificador getProva() {
		return prova;
	}

	public MatriculaCursoIdentificador getMatricula() {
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

	public boolean isAprovada() {
		return nota >= notaCorteAplicada;
	}
}
