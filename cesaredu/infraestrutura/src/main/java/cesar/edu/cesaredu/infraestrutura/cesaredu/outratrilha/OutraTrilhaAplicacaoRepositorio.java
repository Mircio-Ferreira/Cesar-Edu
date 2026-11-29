package cesar.edu.cesaredu.infraestrutura.cesaredu.outratrilha;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import cesar.edu.cesaredu.aplicacao.cesaredu.outratrilha.OutraTrilhaProjecao;
import cesar.edu.cesaredu.aplicacao.cesaredu.outratrilha.SituacaoDoPedido;
import cesar.edu.cesaredu.aplicacao.cesaredu.outratrilha.spi.IOutraTrilhaAplicacaoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.SituacaoSolicitacaoAcessoTrilha;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;

/** Não é um repositório de agregado do D5, então o registro automático dele não o encontra: vira bean por `@Component`. */
@Component
public final class OutraTrilhaAplicacaoRepositorio implements IOutraTrilhaAplicacaoRepositorio {
	private final OutraTrilhaJpaRepositorio repositorioJpa;

	public OutraTrilhaAplicacaoRepositorio(OutraTrilhaJpaRepositorio repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	public List<OutraTrilhaProjecao> listarParaServidor(UsuarioIdentificador servidor) {
		Objects.requireNonNull(servidor);
		return converter(servidor.toString()).map(this::listar).orElseGet(List::of);
	}

	private List<OutraTrilhaProjecao> listar(Long servidor) {
		var pedidos = repositorioJpa.pedidosDoServidor(servidor);
		var comPendente = trilhasComPedido(pedidos, SituacaoSolicitacaoAcessoTrilha.PENDENTE);
		var comRejeitada = trilhasComPedido(pedidos, SituacaoSolicitacaoAcessoTrilha.REJEITADA);
		return repositorioJpa.trilhasSemMatriculaAtiva(servidor).stream().map(trilha -> {
			var id = trilha.getIdentificador();
			// Um pedido pendente pesa mais que um rejeitado antigo; pedido aprovado sem matrícula ativa libera a trilha.
			var situacao = comPendente.contains(id) ? SituacaoDoPedido.PENDENTE
					: comRejeitada.contains(id) ? SituacaoDoPedido.REJEITADA : SituacaoDoPedido.DISPONIVEL;
			return new OutraTrilhaProjecao(new TrilhaDeAprendizagemIdentificador(id.toString()), trilha.getNome(),
					situacao);
		}).toList();
	}

	private static Set<Long> trilhasComPedido(List<PedidoDaTrilha> pedidos, SituacaoSolicitacaoAcessoTrilha situacao) {
		return pedidos.stream().filter(pedido -> pedido.situacao() == situacao).map(PedidoDaTrilha::trilha)
				.collect(Collectors.toSet());
	}

	private static Optional<Long> converter(String valor) {
		try {
			return Optional.of(Long.valueOf(valor));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}
}
