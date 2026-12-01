package cesar.edu.cesaredu.dominio.cesaredu.tentativaprova;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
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
	public static final String QUESTOES_SEM_RESPOSTA = "Todas as questões da prova devem ser respondidas";
	public static final String ALTERNATIVA_INEXISTENTE = "A alternativa marcada não existe na questão";

	private final Optional<TentativaProvaIdentificador> identificador;
	private final ProvaIdentificador prova;
	private final MatriculaCursoIdentificador matricula;
	private final int numero;
	private final int nota;
	private final int notaCorteAplicada;
	private final Optional<Instant> enviadaEm;
	private final List<RespostaDaTentativa> respostas;

	/** Tentativa registrada só com a nota, sem as respostas (histórico anterior à revisão da RN9). */
	public TentativaProva(Optional<TentativaProvaIdentificador> identificador, ProvaIdentificador prova,
			MatriculaCursoIdentificador matricula, int numero, int nota, int notaCorteAplicada) {
		this(identificador, prova, matricula, numero, nota, notaCorteAplicada, Optional.empty(), List.of());
	}

	public TentativaProva(Optional<TentativaProvaIdentificador> identificador, ProvaIdentificador prova,
			MatriculaCursoIdentificador matricula, int numero, int nota, int notaCorteAplicada,
			Optional<Instant> enviadaEm, List<RespostaDaTentativa> respostas) {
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
		this.enviadaEm = Objects.requireNonNull(enviadaEm);
		this.respostas = List.copyOf(Objects.requireNonNull(respostas));
	}

	/** Registra uma nova tentativa, aplicando a nota de corte que a prova possui neste momento. */
	public static TentativaProva registrar(Prova prova, MatriculaCursoIdentificador matricula, int numero,
			int nota) {
		Objects.requireNonNull(prova);

		return new TentativaProva(Optional.empty(), prova.getIdentificador().orElseThrow(), matricula, numero, nota,
				prova.getNotaCorte());
	}

	/**
	 * Corrige as alternativas marcadas pelo servidor com o gabarito vigente (MIRCIO-F1 RN8) e registra a tentativa com a
	 * revisão de cada questão (RN9). As alternativas são posições a partir de zero, uma por questão, na ordem da prova.
	 * A nota é a porcentagem de acertos, arredondada para baixo.
	 */
	public static TentativaProva realizar(Prova prova, MatriculaCursoIdentificador matricula, int numero,
			List<Integer> alternativasMarcadas, Instant enviadaEm) {
		Objects.requireNonNull(prova);
		Objects.requireNonNull(alternativasMarcadas);
		Objects.requireNonNull(enviadaEm);
		var questoes = prova.getQuestoes();
		Validate.isTrue(alternativasMarcadas.size() == questoes.size(), QUESTOES_SEM_RESPOSTA);

		var respostas = new ArrayList<RespostaDaTentativa>();
		var acertos = 0;
		for (var posicao = 0; posicao < questoes.size(); posicao++) {
			var questao = questoes.get(posicao);
			var marcada = Objects.requireNonNull(alternativasMarcadas.get(posicao), QUESTOES_SEM_RESPOSTA);
			Validate.isTrue(marcada >= 0 && marcada < questao.getAlternativas().size(), ALTERNATIVA_INEXISTENTE);
			var indiceCorreto = questao.indiceDaAlternativaCorreta();
			var acertou = marcada == indiceCorreto;
			if (acertou) {
				acertos++;
			}
			respostas.add(new RespostaDaTentativa(questao.getEnunciado(),
					questao.getAlternativas().get(marcada).getTexto(),
					questao.getAlternativas().get(indiceCorreto).getTexto(), acertou));
		}
		var nota = acertos * NOTA_MAXIMA / questoes.size();
		return new TentativaProva(Optional.empty(), prova.getIdentificador().orElseThrow(), matricula, numero, nota,
				prova.getNotaCorte(), Optional.of(enviadaEm), respostas);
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

	public Optional<Instant> getEnviadaEm() {
		return enviadaEm;
	}

	public List<RespostaDaTentativa> getRespostas() {
		return respostas;
	}

	public boolean isAprovada() {
		return nota >= notaCorteAplicada;
	}
}
