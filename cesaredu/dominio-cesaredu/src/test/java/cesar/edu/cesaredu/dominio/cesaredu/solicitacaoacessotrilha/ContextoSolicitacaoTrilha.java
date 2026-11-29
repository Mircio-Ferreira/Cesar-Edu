package cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.dominio.cesaredu.evento.PublicadorDeEventos;
import cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha.MatriculaTrilha;
import cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha.MatriculaTrilhaServico;
import cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha.spi.IMatriculaTrilhaRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.notificacao.Notificacao;
import cesar.edu.cesaredu.dominio.cesaredu.notificacao.NotificacaoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.notificacao.NotificadorDeGestor;
import cesar.edu.cesaredu.dominio.cesaredu.notificacao.spi.INotificacaoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.spi.ISolicitacaoAcessoTrilhaRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.AcessoGestorTrilha;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagem;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.spi.ITrilhaDeAprendizagemRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.Usuario;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioServico;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.spi.IUsuarioRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/**
 * Contexto de teste da solicitação de acesso do aluno (AMANDA-F1). Os repositórios são simulados com Mockito e
 * guardam os dados em mapas em memória. Ao contrário do contexto da ERIC-F3, o serviço é montado com o publicador
 * de eventos e o observador reais, para os cenários da RN3 testarem a notificação de ponta a ponta.
 */
public class ContextoSolicitacaoTrilha {
	public static final Instant INSTANTE = Instant.parse("2026-03-10T12:00:00Z");

	private final Map<String, Usuario> usuarios = new HashMap<>();
	private final Map<String, TrilhaDeAprendizagem> trilhas = new HashMap<>();
	private final Map<String, MatriculaTrilha> matriculas = new HashMap<>();
	private final Map<String, SolicitacaoAcessoTrilha> solicitacoes = new HashMap<>();
	private final List<Notificacao> notificacoes = new ArrayList<>();

	private final ISegurancaServico segurancaServico = mock(ISegurancaServico.class);
	private final IUsuarioRepositorio usuarioRepositorio = mock(IUsuarioRepositorio.class);
	private final ITrilhaDeAprendizagemRepositorio trilhaRepositorio = mock(ITrilhaDeAprendizagemRepositorio.class);
	private final IMatriculaTrilhaRepositorio matriculaRepositorio = mock(IMatriculaTrilhaRepositorio.class);
	private final ISolicitacaoAcessoTrilhaRepositorio solicitacaoRepositorio =
			mock(ISolicitacaoAcessoTrilhaRepositorio.class);
	private final INotificacaoRepositorio notificacaoRepositorio = mock(INotificacaoRepositorio.class);

	public final SolicitacaoAcessoTrilhaServico servico;

	private String usuarioAutenticado = "";
	private List<String> autorizacoes = List.of();
	private int proximaSolicitacao = 4000;
	private int proximaNotificacao = 5000;
	private int proximoCpf = 70000;

	public RuntimeException excecao;
	public SolicitacaoAcessoTrilha solicitacaoCriada;

	public ContextoSolicitacaoTrilha() {
		when(segurancaServico.getUsuario()).thenAnswer(chamada -> usuarioAutenticado);
		when(segurancaServico.possuiAutorizacao(anyString()))
				.thenAnswer(chamada -> autorizacoes.contains((String) chamada.getArgument(0)));

		when(usuarioRepositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> usuarios.containsKey(chamada.getArgument(0).toString()));
		when(usuarioRepositorio.buscarPorIdentificador(any())).thenAnswer(chamada -> {
			UsuarioIdentificador identificador = chamada.getArgument(0);
			var usuario = usuarios.get(identificador.toString());
			if (usuario == null) {
				throw new AgregadoInexistenteExcecao(
						String.format(UsuarioServico.IDENTIFICADOR_INEXISTENTE_MODELO, identificador));
			}
			return usuario;
		});

		when(trilhaRepositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> trilhas.containsKey(chamada.getArgument(0).toString()));
		when(trilhaRepositorio.buscarPorIdentificador(any())).thenAnswer(chamada -> {
			var trilha = trilhas.get(chamada.getArgument(0).toString());
			if (trilha == null) {
				throw new AgregadoInexistenteExcecao("Não existe trilha com o identificador " + chamada.getArgument(0));
			}
			return trilha;
		});
		when(trilhaRepositorio.pertenceAoGestor(any(), any())).thenAnswer(chamada -> {
			var trilha = trilhas.get(chamada.getArgument(0).toString());
			return trilha != null && trilha.getGestor().equals(chamada.getArgument(1));
		});

		when(matriculaRepositorio.existeAtivaPorServidorETrilha(any(), any()))
				.thenAnswer(chamada -> matriculas.values().stream().anyMatch(matricula -> matricula.isAtiva()
						&& matricula.getServidor().equals(chamada.getArgument(0))
						&& matricula.getTrilha().equals(chamada.getArgument(1))));

		when(solicitacaoRepositorio.existePendentePorServidorETrilha(any(), any()))
				.thenAnswer(chamada -> solicitacoes.values().stream()
						.anyMatch(solicitacao -> solicitacao.getSituacao() == SituacaoSolicitacaoAcessoTrilha.PENDENTE
								&& solicitacao.getServidor().equals(chamada.getArgument(0))
								&& solicitacao.getTrilha().equals(chamada.getArgument(1))));
		when(solicitacaoRepositorio.incluir(any())).thenAnswer(chamada -> {
			SolicitacaoAcessoTrilha solicitacao = chamada.getArgument(0);
			var identificador = new SolicitacaoAcessoTrilhaIdentificador(String.valueOf(proximaSolicitacao++));
			var incluida = new SolicitacaoAcessoTrilha(Optional.of(identificador), solicitacao.getServidor(),
					solicitacao.getTrilha(), solicitacao.getJustificativa(), solicitacao.getSituacao(),
					solicitacao.getParecer());
			solicitacoes.put(identificador.toString(), incluida);
			return incluida;
		});

		when(notificacaoRepositorio.incluir(any())).thenAnswer(chamada -> {
			Notificacao notificacao = chamada.getArgument(0);
			var incluida = new Notificacao(
					Optional.of(new NotificacaoIdentificador(String.valueOf(proximaNotificacao++))),
					notificacao.getDestinatario(), notificacao.getMensagem(), notificacao.getInstante(),
					notificacao.isLida());
			notificacoes.add(incluida);
			return incluida;
		});
		when(notificacaoRepositorio.listarPorDestinatario(any())).thenAnswer(chamada -> notificacoes.stream()
				.filter(notificacao -> notificacao.getDestinatario().equals(chamada.getArgument(0)))
				.sorted(Comparator.comparing(Notificacao::getInstante).reversed()).toList());
		doAnswer(chamada -> null).when(notificacaoRepositorio).alterar(any());

		var acessoGestorTrilha = new AcessoGestorTrilha(segurancaServico, trilhaRepositorio);
		var usuarioServico = new UsuarioServico(segurancaServico, usuarioRepositorio);
		var matriculaTrilhaServico = new MatriculaTrilhaServico(segurancaServico, matriculaRepositorio,
				usuarioRepositorio, acessoGestorTrilha, usuarioServico);
		var publicador = new PublicadorDeEventos(
				List.of(new NotificadorDeGestor(trilhaRepositorio, usuarioRepositorio, notificacaoRepositorio)));
		servico = new SolicitacaoAcessoTrilhaServico(segurancaServico, solicitacaoRepositorio, usuarioRepositorio,
				trilhaRepositorio, matriculaRepositorio, acessoGestorTrilha, matriculaTrilhaServico, publicador,
				Clock.fixed(INSTANTE, ZoneOffset.UTC));
	}

	// ----- apoio aos passos -----

	public void criarTrilha(String identificador, String gestor) {
		trilhas.put(identificador, new TrilhaDeAprendizagem(
				Optional.of(new TrilhaDeAprendizagemIdentificador(identificador)), "Trilha " + identificador,
				new UsuarioIdentificador(gestor)));
	}

	/** Autentica o servidor, criando a conta ativa dele se ainda não existir. */
	public void autenticarServidor(String servidor) {
		if (!usuarios.containsKey(servidor)) {
			usuarios.put(servidor, new Usuario(Optional.of(new UsuarioIdentificador(servidor)), "Servidor " + servidor,
					String.format("%011d", proximoCpf++), servidor + "@exemplo.org", Autorizacao.SERVIDOR, true,
					"hash-servidor", false));
		}
		usuarioAutenticado = servidor;
		autorizacoes = List.of(Autorizacao.SERVIDOR.name());
	}

	public String nomeDe(String login) {
		return usuarios.get(login).getNome();
	}

	public String servidorAtual() {
		return usuarioAutenticado;
	}

	public SolicitacaoAcessoTrilha adicionarSolicitacao(String identificador, String servidor, String trilha,
			SituacaoSolicitacaoAcessoTrilha situacao, String parecer) {
		var solicitacao = new SolicitacaoAcessoTrilha(Optional.of(new SolicitacaoAcessoTrilhaIdentificador(identificador)),
				new UsuarioIdentificador(servidor), new TrilhaDeAprendizagemIdentificador(trilha),
				"Solicito acesso à trilha", situacao, Optional.ofNullable(parecer));
		solicitacoes.put(identificador, solicitacao);
		return solicitacao;
	}

	public List<SolicitacaoAcessoTrilha> solicitacoesDe(String servidor, String trilha) {
		return solicitacoes.values().stream().filter(solicitacao -> solicitacao.getServidor().toString().equals(servidor)
				&& solicitacao.getTrilha().toString().equals(trilha)).toList();
	}

	public List<Notificacao> notificacoesDe(String gestor) {
		return notificacaoRepositorio.listarPorDestinatario(new UsuarioIdentificador(gestor));
	}

	public void tentar(Runnable operacao) {
		excecao = null;
		try {
			operacao.run();
		} catch (RuntimeException e) {
			excecao = e;
		}
	}
}
