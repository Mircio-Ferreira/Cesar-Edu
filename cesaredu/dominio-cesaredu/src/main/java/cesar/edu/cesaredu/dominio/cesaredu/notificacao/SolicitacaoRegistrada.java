package cesar.edu.cesaredu.dominio.cesaredu.notificacao;

import java.time.Instant;
import java.util.Objects;

import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.SolicitacaoAcessoTrilhaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;

/** Evento do Observer publicado pelo serviço da solicitação de acesso depois de gravar o pedido do aluno. */
public record SolicitacaoRegistrada(SolicitacaoAcessoTrilhaIdentificador solicitacao, UsuarioIdentificador servidor,
		TrilhaDeAprendizagemIdentificador trilha, Instant instante) {
	public SolicitacaoRegistrada {
		Objects.requireNonNull(solicitacao);
		Objects.requireNonNull(servidor);
		Objects.requireNonNull(trilha);
		Objects.requireNonNull(instante);
	}
}
