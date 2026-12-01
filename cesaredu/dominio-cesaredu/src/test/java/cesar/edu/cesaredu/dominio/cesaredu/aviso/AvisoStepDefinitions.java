package cesar.edu.cesaredu.dominio.cesaredu.aviso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.dominio.cesaredu.aviso.spi.IAvisoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha.spi.IMatriculaTrilhaRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.AcessoGestorTrilha;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.spi.ITrilhaDeAprendizagemRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

public final class AvisoStepDefinitions {
	private static final Instant INICIO = Instant.parse("2026-01-01T10:00:00Z");

	private final Map<String, String> gestoresDasTrilhas = new HashMap<>();
	private final Set<String> vinculosAtivos = new HashSet<>();
	private final Map<String, Aviso> avisos = new LinkedHashMap<>();
	private final Map<String, Instant> publicacoes = new HashMap<>();

	private final ISegurancaServico segurancaServico = mock(ISegurancaServico.class);
	private final IAvisoRepositorio repositorio = mock(IAvisoRepositorio.class);
	private final ITrilhaDeAprendizagemRepositorio trilhaRepositorio = mock(ITrilhaDeAprendizagemRepositorio.class);
	private final IMatriculaTrilhaRepositorio matriculaRepositorio = mock(IMatriculaTrilhaRepositorio.class);
	private final AvisoServico servico;

	private int segundos;
	private int proximoIdentificador = 1000;
	private String usuario = "";
	private List<String> autorizacoes = List.of();
	private Aviso publicado;
	private Aviso consultado;
	private FeedDeAvisos feed;
	private boolean sucesso;
	private RuntimeException excecaoCapturada;

	public AvisoStepDefinitions() {
		// Cada chamada ao relógio avança um segundo, para os avisos terem datas crescentes.
		var relogio = new Clock() {
			@Override
			public ZoneId getZone() {
				return ZoneId.of("UTC");
			}

			@Override
			public Clock withZone(ZoneId zona) {
				return this;
			}

			@Override
			public Instant instant() {
				return proximoInstante();
			}
		};
		servico = new AvisoServico(segurancaServico, repositorio, trilhaRepositorio,
				new AcessoGestorTrilha(segurancaServico, trilhaRepositorio), matriculaRepositorio, relogio);

		when(segurancaServico.getUsuario()).thenAnswer(chamada -> usuario);
		when(segurancaServico.possuiAutorizacao(any()))
				.thenAnswer(chamada -> autorizacoes.contains((String) chamada.getArgument(0)));

		when(trilhaRepositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> gestoresDasTrilhas.containsKey(chamada.getArgument(0).toString()));
		when(trilhaRepositorio.pertenceAoGestor(any(), any())).thenAnswer(chamada -> {
			var gestor = gestoresDasTrilhas.get(chamada.getArgument(0).toString());
			return gestor != null && gestor.equals(chamada.getArgument(1).toString());
		});
		when(matriculaRepositorio.existeAtivaPorServidorETrilha(any(), any()))
				.thenAnswer(chamada -> vinculosAtivos.contains(chamada.getArgument(0) + "|" + chamada.getArgument(1)));

		when(repositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> avisos.containsKey(chamada.getArgument(0).toString()));
		when(repositorio.buscarPorIdentificador(any())).thenAnswer(chamada -> {
			AvisoIdentificador identificador = chamada.getArgument(0);
			var aviso = avisos.get(identificador.toString());
			if (aviso == null) {
				throw new AgregadoInexistenteExcecao(
						String.format(AvisoServico.IDENTIFICADOR_INEXISTENTE_MODELO, identificador));
			}
			return aviso;
		});
		when(repositorio.incluir(any())).thenAnswer(chamada -> {
			Aviso aviso = chamada.getArgument(0);
			var identificador = new AvisoIdentificador(String.valueOf(proximoIdentificador++));
			var incluido = new Aviso(Optional.of(identificador), aviso.getTrilha(), aviso.getGestor(),
					aviso.getConteudo(), aviso.getInstante(), aviso.getAtualizadoEm());
			avisos.put(identificador.toString(), incluido);
			return incluido;
		});
		doAnswer(chamada -> {
			Aviso aviso = chamada.getArgument(0);
			avisos.put(aviso.getIdentificador().orElseThrow().toString(), aviso);
			return null;
		}).when(repositorio).alterar(any());
		doAnswer(chamada -> {
			avisos.remove(chamada.getArgument(0).toString());
			return null;
		}).when(repositorio).excluir(any());
		when(repositorio.listarPorTrilha(any())).thenAnswer(chamada -> {
			TrilhaDeAprendizagemIdentificador trilha = chamada.getArgument(0);
			return avisos.values().stream().filter(aviso -> aviso.getTrilha().equals(trilha)).toList();
		});
	}

	private Instant proximoInstante() {
		return INICIO.plusSeconds(segundos++);
	}

	private void executar(Runnable acao) {
		try {
			acao.run();
			sucesso = true;
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}

	private void publicar(String trilha, Supplier<String> texto) {
		publicarEmNomeDe(trilha, usuario, texto);
	}

	private void publicarEmNomeDe(String trilha, String gestor, Supplier<String> texto) {
		executar(() -> publicado = servico.incluir(new Aviso(Optional.empty(), new TrilhaDeAprendizagemIdentificador(trilha),
				new UsuarioIdentificador(gestor), texto.get(), Optional.empty(), Optional.empty())));
	}

	private void editar(String identificador, String texto) {
		var atual = avisos.get(identificador);
		executar(() -> servico.alterar(new Aviso(atual.getIdentificador(), atual.getTrilha(), atual.getGestor(), texto,
				atual.getInstante(), atual.getAtualizadoEm())));
	}

	private void consultarFeed(String trilha) {
		executar(() -> feed = servico.feed(new TrilhaDeAprendizagemIdentificador(trilha)));
	}

	private void consultarAviso(String identificador) {
		executar(() -> consultado = servico.buscar(new AvisoIdentificador(identificador)));
	}

	// Dado

	@Dado("que a trilha de avisos {string} pertence ao gestor {string}")
	public void trilhaDoGestor(String trilha, String gestor) {
		gestoresDasTrilhas.put(trilha, gestor);
	}

	@Dado("que o aluno {string} tem vínculo {string} com a trilha de avisos {string}")
	public void vinculoDoAluno(String aluno, String situacao, String trilha) {
		switch (situacao) {
		case "ativo" -> vinculosAtivos.add(aluno + "|" + trilha);
		case "inativo" -> vinculosAtivos.remove(aluno + "|" + trilha);
		default -> throw new IllegalArgumentException("Situação de vínculo desconhecida: " + situacao);
		}
	}

	@Dado("que estou logado como o gestor {string}")
	public void logadoComoGestor(String gestor) {
		usuario = gestor;
		autorizacoes = List.of(Autorizacao.GESTOR.name());
	}

	@Dado("que estou logado como o aluno {string}")
	public void logadoComoAluno(String aluno) {
		usuario = aluno;
		autorizacoes = List.of(Autorizacao.SERVIDOR.name());
	}

	@Dado("que estou logado como o professor {string}")
	public void logadoComoProfessor(String professor) {
		usuario = professor;
		autorizacoes = List.of(Autorizacao.PROFESSOR.name());
	}

	@Dado("que existe o aviso {string} da trilha {string} publicado por {string} com o texto {string}")
	public void existeAviso(String identificador, String trilha, String gestor, String texto) {
		var publicacao = proximoInstante();
		publicacoes.put(identificador, publicacao);
		avisos.put(identificador, new Aviso(Optional.of(new AvisoIdentificador(identificador)),
				new TrilhaDeAprendizagemIdentificador(trilha), new UsuarioIdentificador(gestor), texto,
				Optional.of(publicacao), Optional.empty()));
	}

	// Quando

	@Quando("eu publico na trilha {string} o aviso com o texto {string}")
	public void publico(String trilha, String texto) {
		publicar(trilha, () -> texto);
	}

	@Quando("eu tento publicar na trilha {string} o aviso com o texto {string}")
	public void tentoPublicar(String trilha, String texto) {
		publicar(trilha, () -> texto);
	}

	@Quando("eu tento publicar na trilha {string} o aviso com o texto {string} em nome do gestor {string}")
	public void tentoPublicarEmNomeDe(String trilha, String texto, String gestor) {
		publicarEmNomeDe(trilha, gestor, () -> texto);
	}

	@Quando("eu tento mover o aviso {string} para a trilha {string}")
	public void tentoMover(String identificador, String trilha) {
		var atual = avisos.get(identificador);
		executar(() -> servico.alterar(new Aviso(atual.getIdentificador(), new TrilhaDeAprendizagemIdentificador(trilha),
				atual.getGestor(), atual.getConteudo(), atual.getInstante(), atual.getAtualizadoEm())));
	}

	@Quando("eu publico na trilha {string} um aviso de {int} caracteres")
	public void publicoComTamanho(String trilha, int tamanho) {
		publicar(trilha, () -> "a".repeat(tamanho));
	}

	@Quando("eu tento publicar na trilha {string} um aviso de {int} caracteres")
	public void tentoPublicarComTamanho(String trilha, int tamanho) {
		publicar(trilha, () -> "a".repeat(tamanho));
	}

	@Quando("eu edito o aviso {string} para o texto {string}")
	public void edito(String identificador, String texto) {
		editar(identificador, texto);
	}

	@Quando("eu tento editar o aviso {string} para o texto {string}")
	public void tentoEditar(String identificador, String texto) {
		editar(identificador, texto);
	}

	@Quando("eu excluo o aviso {string}")
	public void excluo(String identificador) {
		executar(() -> servico.excluir(new AvisoIdentificador(identificador)));
	}

	@Quando("eu tento excluir o aviso {string}")
	public void tentoExcluir(String identificador) {
		excluo(identificador);
	}

	@Quando("eu consulto o feed da trilha {string}")
	public void consultoOFeed(String trilha) {
		consultarFeed(trilha);
	}

	@Quando("eu tento consultar o feed da trilha {string}")
	public void tentoConsultarOFeed(String trilha) {
		consultarFeed(trilha);
	}

	@Quando("eu consulto o aviso {string}")
	public void consultoOAviso(String identificador) {
		consultarAviso(identificador);
	}

	@Quando("eu tento consultar o aviso {string}")
	public void tentoConsultarOAviso(String identificador) {
		consultarAviso(identificador);
	}

	// Então: sucesso e estado

	@Entao("o aviso é publicado com sucesso")
	public void avisoPublicado() {
		assertNull(excecaoCapturada);
		assertTrue(sucesso);
		assertNotNull(publicado);
		assertTrue(publicado.getIdentificador().isPresent());
	}

	@Entao("o aviso publicado tem o texto {string}")
	public void avisoPublicadoTemTexto(String texto) {
		assertNull(excecaoCapturada);
		assertEquals(texto, publicado.getConteudo());
	}

	@Entao("o aviso {string} tem o texto {string}")
	public void avisoTemTexto(String identificador, String texto) {
		assertEquals(texto, avisos.get(identificador).getConteudo());
	}

	@Entao("o aviso consultado tem o texto {string}")
	public void avisoConsultadoTemTexto(String texto) {
		assertNull(excecaoCapturada);
		assertEquals(texto, consultado.getConteudo());
	}

	@Entao("o aviso {string} aparece como editado")
	public void avisoEditado(String identificador) {
		assertNull(excecaoCapturada);
		assertTrue(avisos.get(identificador).isEditado());
	}

	@Entao("o feed mostra o aviso {string} sem a marca de editado")
	public void feedMostraSemEditado(String identificador) {
		assertNull(excecaoCapturada);
		var encontrado = false;
		for (var aviso : feed) {
			if (aviso.getIdentificador().orElseThrow().toString().equals(identificador)) {
				encontrado = true;
				assertFalse(aviso.isEditado());
				assertTrue(aviso.getAtualizadoEm().isEmpty());
			}
		}
		assertTrue(encontrado, "O aviso " + identificador + " não está no feed");
	}

	@Entao("a data de atualização do aviso {string} é posterior à da publicação")
	public void atualizacaoPosterior(String identificador) {
		var aviso = avisos.get(identificador);
		assertTrue(aviso.getAtualizadoEm().orElseThrow().isAfter(aviso.getInstante().orElseThrow()));
	}

	@Entao("a data de publicação do aviso {string} não muda")
	public void publicacaoNaoMuda(String identificador) {
		assertEquals(Optional.of(publicacoes.get(identificador)), avisos.get(identificador).getInstante());
	}

	@Entao("o aviso {string} continua na trilha {string} e do gestor {string}")
	public void avisoPreservaTrilhaEGestor(String identificador, String trilha, String gestor) {
		var aviso = avisos.get(identificador);
		assertEquals(new TrilhaDeAprendizagemIdentificador(trilha), aviso.getTrilha());
		assertEquals(new UsuarioIdentificador(gestor), aviso.getGestor());
	}

	@Entao("o aviso {string} deixa de existir")
	public void avisoDeixaDeExistir(String identificador) {
		assertNull(excecaoCapturada);
		assertFalse(avisos.containsKey(identificador));
	}

	@Entao("o aviso {string} continua existindo")
	public void avisoContinuaExistindo(String identificador) {
		assertTrue(avisos.containsKey(identificador));
	}

	// Então: feed (RN3 e Iterator)

	@Entao("o feed lista os avisos na ordem {string}")
	public void feedNaOrdem(String ordem) {
		assertNull(excecaoCapturada);
		var identificadores = new ArrayList<String>();
		for (var aviso : feed) {
			identificadores.add(aviso.getIdentificador().orElseThrow().toString());
		}
		assertEquals(ordem, String.join(", ", identificadores));
	}

	@Entao("o feed está vazio")
	public void feedVazio() {
		assertNull(excecaoCapturada);
		assertFalse(feed.iterator().hasNext());
	}

	// Então: rejeições

	@Entao("a ação não é autorizada")
	public void acaoNaoAutorizada() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
	}

	@Entao("a ação é rejeitada porque o usuário não é o gestor responsável pela trilha")
	public void rejeitadaSemResponsavel() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
		assertEquals(AvisoServico.SEM_RESPONSAVEL, excecaoCapturada.getMessage());
	}

	@Entao("a ação é rejeitada porque o usuário não possui vínculo ativo com a trilha")
	public void rejeitadaSemVinculoAtivo() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
		assertEquals(AvisoServico.SEM_VINCULO_ATIVO, excecaoCapturada.getMessage());
	}

	@Entao("a ação é rejeitada porque o gestor do aviso deve ser o usuário autenticado")
	public void rejeitadaAutorDiferente() {
		assertInstanceOf(IllegalArgumentException.class, excecaoCapturada);
		assertEquals(AvisoServico.AUTOR_DIFERENTE, excecaoCapturada.getMessage());
	}

	@Entao("a ação é rejeitada porque a trilha {string} não existe")
	public void rejeitadaTrilhaInexistente(String trilha) {
		assertInstanceOf(AgregadoInexistenteExcecao.class, excecaoCapturada);
		assertEquals(String.format(AvisoServico.TRILHA_INEXISTENTE_MODELO, trilha), excecaoCapturada.getMessage());
	}

	@Entao("a ação é rejeitada porque a trilha e o gestor do aviso não podem ser alterados")
	public void rejeitadaAvisoImutavel() {
		assertInstanceOf(IllegalArgumentException.class, excecaoCapturada);
		assertEquals(AvisoServico.AVISO_IMUTAVEL, excecaoCapturada.getMessage());
	}

	@Entao("a ação é rejeitada porque o conteúdo do aviso deve ter entre 1 e 2000 caracteres")
	public void rejeitadaConteudo() {
		assertInstanceOf(IllegalArgumentException.class, excecaoCapturada);
		assertEquals(Aviso.CONTEUDO_INVALIDO, excecaoCapturada.getMessage());
	}
}
