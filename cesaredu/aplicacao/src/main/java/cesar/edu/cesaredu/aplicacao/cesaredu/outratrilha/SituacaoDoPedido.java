package cesar.edu.cesaredu.aplicacao.cesaredu.outratrilha;

/** Situação do pedido de acesso do aluno a uma trilha em que ele ainda não tem matrícula ativa. */
public enum SituacaoDoPedido {
	/** Nenhum pedido em andamento: o aluno pode solicitar acesso. */
	DISPONIVEL,
	/** Há um pedido aguardando a análise do gestor. */
	PENDENTE,
	/** O último pedido foi rejeitado; o aluno pode solicitar de novo. */
	REJEITADA
}
