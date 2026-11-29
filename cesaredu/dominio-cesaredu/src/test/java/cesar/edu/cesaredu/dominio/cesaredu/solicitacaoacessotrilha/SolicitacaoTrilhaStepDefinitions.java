package cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cesar.edu.cesaredu.dominio.cesaredu.notificacao.NotificadorDeGestor;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import dev.sauloaraujo.d5.framework.dominio.AgregadoExistenteExcecao;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

/** Passos da solicitação de acesso do aluno (AMANDA-F1 RN1, RN2 e RN3), com o Observer ligado de ponta a ponta. */
public class SolicitacaoTrilhaStepDefinitions {
	private static final String PARECER = "Parecer com mais de dez caracteres";

	private final ContextoSolicitacaoTrilha contexto = new ContextoSolicitacaoTrilha();

	private void solicitar(String trilha, String justificativa) {
		contexto.solicitacaoCriada = contexto.servico.solicitar(new TrilhaDeAprendizagemIdentificador(trilha),
				justificativa);
	}

	// ----- Dado -----

	@Dado("que a trilha {string} tem o gestor {string}")
	public void trilhaTemGestor(String trilha, String gestor) {
		contexto.criarTrilha(trilha, gestor);
	}

	@Dado("que sou o servidor {string}")
	public void souOServidor(String servidor) {
		contexto.autenticarServidor(servidor);
	}

	@Dado("que já tenho uma solicitação pendente para a trilha {string}")
	public void jaTenhoSolicitacaoPendente(String trilha) {
		contexto.adicionarSolicitacao("pendente-" + trilha, contexto.servidorAtual(), trilha,
				SituacaoSolicitacaoAcessoTrilha.PENDENTE, null);
	}

	@Dado("que tive uma solicitação rejeitada para a trilha {string}")
	public void tiveSolicitacaoRejeitada(String trilha) {
		contexto.adicionarSolicitacao("rejeitada-" + trilha, contexto.servidorAtual(), trilha,
				SituacaoSolicitacaoAcessoTrilha.REJEITADA, PARECER);
	}

	// ----- Quando -----

	@Quando("eu solicito acesso à trilha {string} com a justificativa {string}")
	public void euSolicito(String trilha, String justificativa) {
		solicitar(trilha, justificativa);
	}

	@Quando("eu tento solicitar acesso à trilha {string} com a justificativa {string}")
	public void euTentoSolicitar(String trilha, String justificativa) {
		contexto.tentar(() -> solicitar(trilha, justificativa));
	}

	@Quando("eu solicito acesso à trilha {string} com uma justificativa de {int} caracteres válidos")
	public void euSolicitoComTamanho(String trilha, int tamanho) {
		solicitar(trilha, "a".repeat(tamanho));
	}

	@Quando("eu tento solicitar acesso à trilha {string} com uma justificativa de {int} caracteres válidos")
	public void euTentoSolicitarComTamanho(String trilha, int tamanho) {
		contexto.tentar(() -> solicitar(trilha, "a".repeat(tamanho)));
	}

	// ----- Então -----

	@Entao("a solicitação é registrada como pendente para a trilha {string}")
	public void registradaComoPendente(String trilha) {
		var pedidos = contexto.solicitacoesDe(contexto.servidorAtual(), trilha).stream()
				.filter(pedido -> pedido.getSituacao() == SituacaoSolicitacaoAcessoTrilha.PENDENTE).toList();
		assertEquals(1, pedidos.size());
		assertEquals(contexto.solicitacaoCriada.getIdentificador(), pedidos.get(0).getIdentificador());
	}

	@Entao("o pedido é recusado porque a justificativa deve ter entre {int} e {int} caracteres")
	public void recusadoPorJustificativa(int minimo, int maximo) {
		assertEquals(Justificativa.TAMANHO_MINIMO, minimo);
		assertEquals(Justificativa.TAMANHO_MAXIMO, maximo);
		assertInstanceOf(IllegalArgumentException.class, contexto.excecao);
		assertEquals(Justificativa.TAMANHO_INVALIDO, contexto.excecao.getMessage());
	}

	@Entao("o pedido é recusado porque já existe solicitação pendente para a trilha")
	public void recusadoPorDuplicidade() {
		assertInstanceOf(AgregadoExistenteExcecao.class, contexto.excecao);
		assertEquals(String.format(SolicitacaoAcessoTrilhaServico.SOLICITACAO_PENDENTE_EXISTENTE,
				contexto.servidorAtual()), contexto.excecao.getMessage());
	}

	@Entao("nenhuma solicitação é registrada para a trilha {string}")
	public void nenhumaSolicitacao(String trilha) {
		assertTrue(contexto.solicitacoesDe(contexto.servidorAtual(), trilha).isEmpty());
	}

	@Entao("o gestor {string} recebe uma notificação sobre a solicitação do servidor {string} para a trilha {string}")
	public void gestorRecebeNotificacao(String gestor, String servidor, String trilha) {
		var notificacoes = contexto.notificacoesDe(gestor);
		assertEquals(1, notificacoes.size());
		var notificacao = notificacoes.get(0);
		assertEquals(NotificadorDeGestor.MENSAGEM_MODELO.formatted(contexto.nomeDe(servidor), "Trilha " + trilha),
				notificacao.getMensagem());
		assertEquals(ContextoSolicitacaoTrilha.INSTANTE, notificacao.getInstante());
		assertFalse(notificacao.isLida());
	}

	@Entao("o gestor {string} não recebe notificação")
	public void gestorNaoRecebeNotificacao(String gestor) {
		assertTrue(contexto.notificacoesDe(gestor).isEmpty());
	}
}
