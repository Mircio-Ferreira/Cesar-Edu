package cesar.edu.cesaredu.infraestrutura.cesaredu.outratrilha;

import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.SituacaoSolicitacaoAcessoTrilha;

/** Resultado da consulta de pedidos do servidor: a trilha e a situação de um pedido dele (`select new`). */
public record PedidoDaTrilha(Long trilha, SituacaoSolicitacaoAcessoTrilha situacao) {
}
