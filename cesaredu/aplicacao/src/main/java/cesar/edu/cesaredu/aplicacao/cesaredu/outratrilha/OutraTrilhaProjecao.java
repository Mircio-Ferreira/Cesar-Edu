package cesar.edu.cesaredu.aplicacao.cesaredu.outratrilha;

import java.util.Objects;

import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;

/** Trilha em que o aluno ainda não tem matrícula ativa, com a situação do pedido de acesso dele. */
public final class OutraTrilhaProjecao {
	private final TrilhaDeAprendizagemIdentificador trilha;
	private final String nome;
	private final SituacaoDoPedido situacaoDoPedido;

	public OutraTrilhaProjecao(TrilhaDeAprendizagemIdentificador trilha, String nome,
			SituacaoDoPedido situacaoDoPedido) {
		this.trilha = Objects.requireNonNull(trilha);
		this.nome = Objects.requireNonNull(nome);
		this.situacaoDoPedido = Objects.requireNonNull(situacaoDoPedido);
	}

	public TrilhaDeAprendizagemIdentificador getTrilha() {
		return trilha;
	}

	public String getNome() {
		return nome;
	}

	public SituacaoDoPedido getSituacaoDoPedido() {
		return situacaoDoPedido;
	}
}
