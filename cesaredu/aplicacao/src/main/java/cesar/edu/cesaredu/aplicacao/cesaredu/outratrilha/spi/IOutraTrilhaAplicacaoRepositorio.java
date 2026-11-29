package cesar.edu.cesaredu.aplicacao.cesaredu.outratrilha.spi;

import java.util.List;

import cesar.edu.cesaredu.aplicacao.cesaredu.outratrilha.OutraTrilhaProjecao;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;

public interface IOutraTrilhaAplicacaoRepositorio {
	/** Trilhas sem matrícula ativa do servidor, por nome, cada uma com a situação do pedido dele. */
	List<OutraTrilhaProjecao> listarParaServidor(UsuarioIdentificador servidor);
}
