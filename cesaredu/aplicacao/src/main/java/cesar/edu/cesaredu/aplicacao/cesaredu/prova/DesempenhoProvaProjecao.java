package cesar.edu.cesaredu.aplicacao.cesaredu.prova;

import org.jspecify.annotations.Nullable;

/**
 * Desempenho dos servidores em uma prova, para o card "Desempenho" da tela da prova (MIRCIO-F1). É uma projeção de
 * leitura calculada sobre as tentativas já registradas; não altera a prova nem as tentativas.
 */
public final class DesempenhoProvaProjecao {
	private final long alunosQueFizeram;
	private final long aprovacaoPrimeiraTentativa;
	private final double mediaNotas;

	/**
	 * Construtor chamado pela consulta JPQL (select new).
	 *
	 * @param alunosQueFizeram servidores distintos com ao menos uma tentativa
	 * @param primeirasTentativas quantidade de primeiras tentativas
	 * @param aprovadasNaPrimeira primeiras tentativas com nota maior ou igual à nota de corte da época
	 * @param media média das notas (0 a 100) de todas as tentativas; ausente quando não há tentativas
	 */
	public DesempenhoProvaProjecao(Long alunosQueFizeram, Long primeirasTentativas, Long aprovadasNaPrimeira,
			@Nullable Double media) {
		this.alunosQueFizeram = alunosQueFizeram;
		this.aprovacaoPrimeiraTentativa = primeirasTentativas == 0 ? 0
				: Math.round(100.0 * aprovadasNaPrimeira / primeirasTentativas);
		this.mediaNotas = media == null ? 0 : Math.round(media * 10) / 10.0;
	}

	public long getAlunosQueFizeram() {
		return alunosQueFizeram;
	}

	/** Percentual (0 a 100) de aprovação na primeira tentativa. */
	public long getAprovacaoPrimeiraTentativa() {
		return aprovacaoPrimeiraTentativa;
	}

	/** Média das notas, de 0 a 100, com uma casa decimal. */
	public double getMediaNotas() {
		return mediaNotas;
	}
}
