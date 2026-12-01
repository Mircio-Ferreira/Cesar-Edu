package cesar.edu.cesaredu.aplicacao.cesaredu.minhatrilha;

import java.util.Objects;

import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;

/** Trilha em que o servidor tem matrícula ativa, com o nome do gestor responsável, para o feed de avisos. */
public final class MinhaTrilhaProjecao {
	private final TrilhaDeAprendizagemIdentificador trilha;
	private final String nome;
	private final String gestorNome;

	public MinhaTrilhaProjecao(TrilhaDeAprendizagemIdentificador trilha, String nome, String gestorNome) {
		this.trilha = Objects.requireNonNull(trilha);
		this.nome = Objects.requireNonNull(nome);
		this.gestorNome = Objects.requireNonNull(gestorNome);
	}

	public TrilhaDeAprendizagemIdentificador getTrilha() {
		return trilha;
	}

	public String getNome() {
		return nome;
	}

	public String getGestorNome() {
		return gestorNome;
	}
}
