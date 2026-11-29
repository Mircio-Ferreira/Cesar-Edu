package cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Locale;

import cesar.edu.cesaredu.dominio.cesaredu.CadastroTrilhaCenario;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import dev.sauloaraujo.d5.framework.dominio.AgregadoExistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

public final class SolicitacaoAcessoTrilhaStepDefinitions {
	private final CadastroTrilhaCenario contexto = new CadastroTrilhaCenario();

	private RuntimeException excecaoCapturada;
	private List<SolicitacaoAcessoTrilha> fila = List.of();
	private SolicitacaoAcessoTrilha solicitacaoCriada;
	private String servidorSolicitante = "";
	private long solicitacoesAntes;

	private void executar(Runnable acao) {
		try {
			acao.run();
			excecaoCapturada = null;
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}

	private static SituacaoSolicitacaoAcessoTrilha situacao(String valor) {
		return SituacaoSolicitacaoAcessoTrilha.valueOf(valor.toUpperCase(Locale.ROOT));
	}

	@Dado("que {string} responde pela trilha {string}")
	public void gestorRespondePelaTrilha(String gestor, String trilha) {
		contexto.criarTrilha(trilha, gestor);
	}

	@Dado("que o gestor responsável ativo {string} está autenticado")
	public void gestorResponsavelAtivoAutenticado(String gestor) {
		contexto.autenticarGestor(gestor, true);
	}

	@Dado("que o servidor {string} está autenticado")
	public void servidorAutenticado(String servidor) {
		contexto.autenticarServidor(servidor);
	}

	@Dado("que há solicitação {string} do servidor {string} para a trilha {string} {word}")
	public void solicitacaoComSituacao(String identificador, String servidor, String trilha, String estado) {
		contexto.garantirServidor(servidor);
		var parecer = estado.equals("rejeitada") ? "Solicitação indeferida" : null;
		contexto.adicionarSolicitacao(identificador, servidor, trilha, situacao(estado), parecer);
	}

	@Dado("que a solicitação {string} do servidor {string} para a trilha {string} está {string}")
	public void solicitacaoJaDecidida(String identificador, String servidor, String trilha, String estado) {
		contexto.garantirServidor(servidor);
		var parecer = estado.equals("rejeitada") ? "Solicitação indeferida" : null;
		contexto.adicionarSolicitacao(identificador, servidor, trilha, situacao(estado), parecer);
	}

	@Dado("que não existe solicitação nem matrícula ativa do servidor {string} na trilha {string}")
	public void semSolicitacaoOuMatriculaAtiva(String servidor, String trilha) {
		contexto.garantirServidor(servidor);
		assertFalse(contexto.matriculaAtiva(servidor, trilha).isPresent());
	}

	@Dado("que o servidor {string} já possui {string} para a trilha {string}")
	public void servidorJaPossuiSituacao(String servidor, String estado, String trilha) {
		contexto.garantirServidor(servidor);
		if (estado.equals("solicitação pendente")) {
			contexto.adicionarSolicitacao("solicitacao-existente", servidor, trilha,
					SituacaoSolicitacaoAcessoTrilha.PENDENTE, null);
		} else {
			contexto.adicionarMatricula("matricula-existente", servidor, trilha, true);
		}
	}

	@Quando("consulto a fila de solicitações pendentes")
	public void consultoFilaPendentes() {
		executar(() -> fila = contexto.solicitacaoAcessoTrilhaServico.buscarPendentes());
	}

	@Quando("tento consultar a fila de solicitações pendentes")
	public void tentoConsultarFilaPendentes() {
		consultoFilaPendentes();
	}

	@Quando("rejeito a solicitação {string} com parecer {string}")
	public void rejeitoSolicitacao(String identificador, String parecer) {
		executar(() -> contexto.solicitacaoAcessoTrilhaServico.rejeitar(
				new SolicitacaoAcessoTrilhaIdentificador(identificador), parecer));
	}

	@Quando("tento rejeitar a solicitação {string} com parecer {string}")
	public void tentoRejeitarSolicitacao(String identificador, String parecer) {
		rejeitoSolicitacao(identificador, parecer);
	}

	@Quando("aprovo a solicitação {string}")
	public void aprovoSolicitacao(String identificador) {
		executar(() -> contexto.solicitacaoAcessoTrilhaServico.aprovar(
				new SolicitacaoAcessoTrilhaIdentificador(identificador)));
	}

	@Quando("tento aprovar a solicitação {string}")
	public void tentoAprovarSolicitacao(String identificador) {
		aprovoSolicitacao(identificador);
	}

	@Quando("solicito acesso do servidor {string} à trilha {string}")
	public void solicitoAcesso(String servidor, String trilha) {
		servidorSolicitante = servidor;
		solicitacoesAntes = contexto.quantidadeSolicitacoes();
		executar(() -> solicitacaoCriada = contexto.solicitacaoAcessoTrilhaServico.solicitar(
				new TrilhaDeAprendizagemIdentificador(trilha), "Solicito acesso à trilha"));
	}

	@Quando("tento rejeitar a solicitação {string}")
	public void tentoRejeitarJaDecidida(String identificador) {
		rejeitoSolicitacao(identificador, "Tentativa de decisão");
	}

	@Entao("a fila contém somente a solicitação {string}")
	public void filaContemSomenteSolicitacao(String identificador) {
		assertEquals(List.of(identificador), fila.stream()
				.map(solicitacao -> solicitacao.getIdentificador().orElseThrow().toString()).toList());
	}

	@Entao("a consulta é rejeitada por falta de autorização")
	public void consultaRejeitadaPorFaltaDeAutorizacao() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
	}

	@Entao("a solicitação {string} fica rejeitada com o parecer {string}")
	public void solicitacaoFicaRejeitada(String identificador, String parecer) {
		assertEquals(SituacaoSolicitacaoAcessoTrilha.REJEITADA, contexto.solicitacao(identificador).getSituacao());
		assertEquals(parecer, contexto.solicitacao(identificador).getParecer().orElseThrow());
	}

	@Entao("nenhuma matrícula é criada para a solicitação {string}")
	public void nenhumaMatriculaCriada(String identificador) {
		var solicitacao = contexto.solicitacao(identificador);
		assertFalse(contexto.matriculaAtiva(solicitacao.getServidor().toString(),
				solicitacao.getTrilha().toString()).isPresent());
	}

	@Entao("a decisão é rejeitada por parecer inválido")
	public void decisaoRejeitadaPorParecerInvalido() {
		assertInstanceOf(IllegalArgumentException.class, excecaoCapturada);
	}

	@Entao("a solicitação {string} continua pendente")
	public void solicitacaoContinuaPendente(String identificador) {
		assertEquals(SituacaoSolicitacaoAcessoTrilha.PENDENTE, contexto.solicitacao(identificador).getSituacao());
	}

	@Entao("a solicitação {string} fica aprovada")
	public void solicitacaoFicaAprovada(String identificador) {
		assertEquals(SituacaoSolicitacaoAcessoTrilha.APROVADA, contexto.solicitacao(identificador).getSituacao());
	}

	@Entao("uma matrícula ativa é criada para o servidor {string} na trilha {string}")
	public void matriculaAtivaCriada(String servidor, String trilha) {
		assertTrue(contexto.matriculaAtiva(servidor, trilha).isPresent());
	}

	@Entao("a decisão é rejeitada por falta de autorização")
	public void decisaoRejeitadaPorFaltaDeAutorizacao() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
	}

	@Entao("uma solicitação pendente é criada para o servidor {string} na trilha {string}")
	public void solicitacaoPendenteCriada(String servidor, String trilha) {
		assertEquals(SituacaoSolicitacaoAcessoTrilha.PENDENTE, solicitacaoCriada.getSituacao());
		assertEquals(servidorSolicitante, servidor);
		assertEquals(servidorSolicitante, solicitacaoCriada.getServidor().toString());
		assertEquals(trilha, solicitacaoCriada.getTrilha().toString());
		assertEquals(1, contexto.quantidadeSolicitacoes());
	}

	@Entao("a nova solicitação é rejeitada por duplicidade")
	public void novaSolicitacaoRejeitadaPorDuplicidade() {
		assertInstanceOf(AgregadoExistenteExcecao.class, excecaoCapturada);
		assertEquals(solicitacoesAntes, contexto.quantidadeSolicitacoes());
	}

	@Entao("a decisão é rejeitada porque a solicitação já foi decidida")
	public void decisaoRejeitadaPorqueJaFoiDecidida() {
		assertInstanceOf(IllegalArgumentException.class, excecaoCapturada);
	}

	@Entao("a solicitação {string} continua {string}")
	public void solicitacaoContinua(String identificador, String estado) {
		assertEquals(situacao(estado), contexto.solicitacao(identificador).getSituacao());
	}
}
