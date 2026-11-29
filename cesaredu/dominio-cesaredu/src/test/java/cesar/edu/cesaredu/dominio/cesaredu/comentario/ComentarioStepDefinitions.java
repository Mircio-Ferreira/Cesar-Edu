package cesar.edu.cesaredu.dominio.cesaredu.comentario;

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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.dominio.cesaredu.aula.Aula;
import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.aula.SituacaoAula;
import cesar.edu.cesaredu.dominio.cesaredu.aula.spi.IAulaRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.comentario.spi.IComentarioRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.curso.Curso;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.curso.SituacaoCurso;
import cesar.edu.cesaredu.dominio.cesaredu.curso.spi.ICursoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCurso;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.SituacaoMatricula;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.spi.IMatriculaCursoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.modulo.Modulo;
import cesar.edu.cesaredu.dominio.cesaredu.modulo.ModuloIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.modulo.spi.IModuloRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.professor.ProfessorIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

public final class ComentarioStepDefinitions {
	private static final Instant INICIO = Instant.parse("2026-01-01T10:00:00Z");

	private final Map<String, Curso> cursos = new LinkedHashMap<>();
	private final Map<String, Modulo> modulos = new LinkedHashMap<>();
	private final Map<String, Aula> aulas = new LinkedHashMap<>();
	private final List<MatriculaCurso> matriculas = new ArrayList<>();
	private final Map<String, Comentario> comentarios = new LinkedHashMap<>();

	private final ISegurancaServico segurancaServico = mock(ISegurancaServico.class);
	private final IComentarioRepositorio repositorio = mock(IComentarioRepositorio.class);
	private final IAulaRepositorio aulaRepositorio = mock(IAulaRepositorio.class);
	private final IModuloRepositorio moduloRepositorio = mock(IModuloRepositorio.class);
	private final ICursoRepositorio cursoRepositorio = mock(ICursoRepositorio.class);
	private final IMatriculaCursoRepositorio matriculaRepositorio = mock(IMatriculaCursoRepositorio.class);
	private final ComentarioServico servico;

	private int segundos;
	private int proximoIdentificador = 1000;
	private String usuario = "";
	private List<String> autorizacoes = List.of();
	private Comentario publicado;
	private Discussao discussao;
	private boolean sucesso;
	private RuntimeException excecaoCapturada;

	public ComentarioStepDefinitions() {
		// Cada chamada ao relógio avança um segundo, para as mensagens terem datas crescentes.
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
		servico = new ComentarioServico(segurancaServico, repositorio, aulaRepositorio, moduloRepositorio,
				cursoRepositorio, matriculaRepositorio, relogio);

		when(segurancaServico.getUsuario()).thenAnswer(chamada -> usuario);
		when(segurancaServico.possuiAutorizacao(any()))
				.thenAnswer(chamada -> autorizacoes.contains((String) chamada.getArgument(0)));

		when(cursoRepositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> cursos.containsKey(chamada.getArgument(0).toString()));
		when(cursoRepositorio.buscarPorIdentificador(any()))
				.thenAnswer(chamada -> cursos.get(chamada.getArgument(0).toString()));
		when(moduloRepositorio.buscarPorIdentificador(any()))
				.thenAnswer(chamada -> modulos.get(chamada.getArgument(0).toString()));
		when(aulaRepositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> aulas.containsKey(chamada.getArgument(0).toString()));
		when(aulaRepositorio.buscarPorIdentificador(any()))
				.thenAnswer(chamada -> aulas.get(chamada.getArgument(0).toString()));

		when(matriculaRepositorio.existePorServidorECurso(any(), any())).thenAnswer(
				chamada -> buscarMatricula(chamada.getArgument(0), chamada.getArgument(1)).isPresent());
		when(matriculaRepositorio.buscarPorServidorECurso(any(), any())).thenAnswer(
				chamada -> buscarMatricula(chamada.getArgument(0), chamada.getArgument(1)).orElseThrow());

		when(repositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> comentarios.containsKey(chamada.getArgument(0).toString()));
		when(repositorio.buscarPorIdentificador(any())).thenAnswer(chamada -> {
			ComentarioIdentificador identificador = chamada.getArgument(0);
			var comentario = comentarios.get(identificador.toString());
			if (comentario == null) {
				throw new AgregadoInexistenteExcecao(
						String.format(ComentarioServico.IDENTIFICADOR_INEXISTENTE_MODELO, identificador));
			}
			return comentario;
		});
		when(repositorio.incluir(any())).thenAnswer(chamada -> {
			Comentario comentario = chamada.getArgument(0);
			var identificador = new ComentarioIdentificador(String.valueOf(proximoIdentificador++));
			var incluido = new Comentario(Optional.of(identificador), comentario.getAula(), comentario.getAutor(),
					comentario.getComentarioPai(), comentario.getConteudo(), comentario.isEditado(),
					comentario.getInstante());
			comentarios.put(identificador.toString(), incluido);
			return incluido;
		});
		doAnswer(chamada -> {
			Comentario comentario = chamada.getArgument(0);
			comentarios.put(comentario.getIdentificador().orElseThrow().toString(), comentario);
			return null;
		}).when(repositorio).alterar(any());
		doAnswer(chamada -> {
			comentarios.remove(chamada.getArgument(0).toString());
			return null;
		}).when(repositorio).excluir(any());
		when(repositorio.listarRespostas(any())).thenAnswer(chamada -> {
			ComentarioIdentificador pai = chamada.getArgument(0);
			return comentarios.values().stream()
					.filter(comentario -> comentario.getComentarioPai().equals(Optional.of(pai))).toList();
		});
	}

	private Instant proximoInstante() {
		return INICIO.plusSeconds(segundos++);
	}

	private Optional<MatriculaCurso> buscarMatricula(UsuarioIdentificador servidor, CursoIdentificador curso) {
		return matriculas.stream().filter(m -> m.getServidor().equals(servidor) && m.getCurso().equals(curso))
				.findFirst();
	}

	private void executar(Runnable acao) {
		try {
			acao.run();
			sucesso = true;
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}

	private void publicar(Supplier<Comentario> comentario) {
		executar(() -> publicado = servico.incluir(comentario.get()));
	}

	private Comentario novoComentario(String aula, Optional<ComentarioIdentificador> pai, String texto) {
		return new Comentario(Optional.empty(), new AulaIdentificador(aula), new UsuarioIdentificador(usuario), pai,
				texto, false, Optional.empty());
	}

	private void comentar(String aula, Supplier<String> texto) {
		publicar(() -> novoComentario(aula, Optional.empty(), texto.get()));
	}

	private void responder(String pai, Optional<String> aula, String texto) {
		var aulaDaResposta = aula.orElseGet(() -> comentarios.get(pai).getAula().toString());
		publicar(() -> novoComentario(aulaDaResposta, Optional.of(new ComentarioIdentificador(pai)), texto));
	}

	private void editar(String identificador, String texto) {
		var atual = comentarios.get(identificador);
		executar(() -> servico.alterar(new Comentario(atual.getIdentificador(), atual.getAula(), atual.getAutor(),
				atual.getComentarioPai(), texto, false, atual.getInstante())));
	}

	private void consultar(String identificador) {
		executar(() -> discussao = servico.discussao(new ComentarioIdentificador(identificador)));
	}

	// Dado

	@Dado("que a aula {string} pertence ao curso {string}, cujo professor responsável é {string}")
	public void aulaDoCurso(String aula, String curso, String professor) {
		cursos.put(curso, new Curso(Optional.of(new CursoIdentificador(curso)), "Curso " + curso, "Descrição",
				SituacaoCurso.PUBLICADO, new ProfessorIdentificador(professor)));
		var modulo = "modulo-" + curso;
		modulos.put(modulo, new Modulo(Optional.of(new ModuloIdentificador(modulo)), new CursoIdentificador(curso),
				"Módulo", "Descrição", 1));
		aulas.put(aula, new Aula(Optional.of(new AulaIdentificador(aula)), new ModuloIdentificador(modulo), "Aula " + aula,
				"Descrição", 10, "https://cesar.school/aulas/" + aula, 1, SituacaoAula.ATIVA));
	}

	@Dado("que o aluno {string} tem matrícula {string} no curso {string}")
	public void matriculaDoAluno(String aluno, String situacao, String curso) {
		var situacaoMatricula = switch (situacao) {
		case "ativa" -> SituacaoMatricula.ATIVA;
		case "concluída" -> SituacaoMatricula.CONCLUIDA;
		case "inativa" -> SituacaoMatricula.INATIVA;
		default -> throw new IllegalArgumentException("Situação de matrícula desconhecida: " + situacao);
		};
		var percentual = situacaoMatricula == SituacaoMatricula.CONCLUIDA ? 100 : 0;
		matriculas.add(new MatriculaCurso(Optional.of(new MatriculaCursoIdentificador("m" + matriculas.size())),
				new UsuarioIdentificador(aluno), new CursoIdentificador(curso), situacaoMatricula, percentual));
	}

	@Dado("que estou autenticado como o professor {string}")
	public void autenticadoComoProfessor(String professor) {
		usuario = professor;
		autorizacoes = List.of(Autorizacao.PROFESSOR.name());
	}

	@Dado("que estou autenticado como o aluno {string}")
	public void autenticadoComoAluno(String aluno) {
		usuario = aluno;
		autorizacoes = List.of(Autorizacao.SERVIDOR.name());
	}

	@Dado("que estou autenticado como um gestor")
	public void autenticadoComoGestor() {
		usuario = "gestor1";
		autorizacoes = List.of(Autorizacao.GESTOR.name());
	}

	@Dado("que existe o comentário {string} de {string} na aula {string} com o texto {string}")
	public void existeComentario(String identificador, String autor, String aula, String texto) {
		comentarios.put(identificador, new Comentario(Optional.of(new ComentarioIdentificador(identificador)),
				new AulaIdentificador(aula), new UsuarioIdentificador(autor), Optional.empty(), texto, false,
				Optional.of(proximoInstante())));
	}

	@Dado("que existe a resposta {string} de {string} ao comentário {string} com o texto {string}")
	public void existeResposta(String identificador, String autor, String pai, String texto) {
		comentarios.put(identificador, new Comentario(Optional.of(new ComentarioIdentificador(identificador)),
				comentarios.get(pai).getAula(), new UsuarioIdentificador(autor),
				Optional.of(new ComentarioIdentificador(pai)), texto, false, Optional.of(proximoInstante())));
	}

	// Quando

	@Quando("eu comento na aula {string} com o texto {string}")
	public void comento(String aula, String texto) {
		comentar(aula, () -> texto);
	}

	@Quando("eu tento comentar na aula {string} com o texto {string}")
	public void tentoComentar(String aula, String texto) {
		comentar(aula, () -> texto);
	}

	@Quando("eu comento na aula {string} com um texto de {int} caracteres")
	public void comentoComTamanho(String aula, int tamanho) {
		comentar(aula, () -> "a".repeat(tamanho));
	}

	@Quando("eu tento comentar na aula {string} com um texto de {int} caracteres")
	public void tentoComentarComTamanho(String aula, int tamanho) {
		comentar(aula, () -> "a".repeat(tamanho));
	}

	@Quando("eu respondo ao comentário {string} com o texto {string}")
	public void respondo(String pai, String texto) {
		responder(pai, Optional.empty(), texto);
	}

	@Quando("eu tento responder ao comentário {string} com o texto {string}")
	public void tentoResponder(String pai, String texto) {
		responder(pai, Optional.empty(), texto);
	}

	@Quando("eu tento responder ao comentário {string} na aula {string} com o texto {string}")
	public void tentoResponderNaAula(String pai, String aula, String texto) {
		responder(pai, Optional.of(aula), texto);
	}

	@Quando("eu edito a mensagem {string} para o texto {string}")
	public void edito(String identificador, String texto) {
		editar(identificador, texto);
	}

	@Quando("eu tento editar a mensagem {string} para o texto {string}")
	public void tentoEditar(String identificador, String texto) {
		editar(identificador, texto);
	}

	@Quando("eu excluo a mensagem {string}")
	public void excluo(String identificador) {
		executar(() -> servico.excluir(new ComentarioIdentificador(identificador)));
	}

	@Quando("eu tento excluir a mensagem {string}")
	public void tentoExcluir(String identificador) {
		excluo(identificador);
	}

	@Quando("eu consulto a discussão do comentário {string}")
	public void consulto(String identificador) {
		consultar(identificador);
	}

	@Quando("eu tento consultar a discussão do comentário {string}")
	public void tentoConsultar(String identificador) {
		consultar(identificador);
	}

	// Então: sucesso e estado

	@Entao("a mensagem é publicada com sucesso")
	public void mensagemPublicada() {
		assertNull(excecaoCapturada);
		assertTrue(sucesso);
		assertNotNull(publicado);
		assertTrue(publicado.getIdentificador().isPresent());
	}

	@Entao("a mensagem publicada tem o texto {string}")
	public void mensagemPublicadaTemTexto(String texto) {
		assertNull(excecaoCapturada);
		assertEquals(texto, publicado.getConteudo());
	}

	@Entao("a mensagem {string} tem o texto {string}")
	public void mensagemTemTexto(String identificador, String texto) {
		assertEquals(texto, comentarios.get(identificador).getConteudo());
	}

	@Entao("a mensagem {string} aparece como editada")
	public void mensagemEditada(String identificador) {
		assertTrue(comentarios.get(identificador).isEditado());
	}

	@Entao("a mensagem {string} não aparece como editada")
	public void mensagemNaoEditada(String identificador) {
		assertNull(excecaoCapturada);
		assertFalse(comentarios.get(identificador).isEditado());
	}

	@Entao("a mensagem {string} deixa de existir")
	public void mensagemDeixaDeExistir(String identificador) {
		assertNull(excecaoCapturada);
		assertFalse(comentarios.containsKey(identificador));
	}

	@Entao("a mensagem {string} continua existindo")
	public void mensagemContinuaExistindo(String identificador) {
		assertTrue(comentarios.containsKey(identificador));
	}

	// Então: discussão (RN3 e Iterator)

	private Comentario mensagemDaDiscussao(String identificador) {
		assertNull(excecaoCapturada);
		for (var mensagem : discussao) {
			if (mensagem.getIdentificador().orElseThrow().toString().equals(identificador)) {
				return mensagem;
			}
		}
		throw new AssertionError("A mensagem " + identificador + " não está na discussão");
	}

	@Entao("a mensagem {string} é do professor")
	public void mensagemDoProfessor(String identificador) {
		assertTrue(discussao.doProfessor(mensagemDaDiscussao(identificador)));
	}

	@Entao("a mensagem {string} não é do professor")
	public void mensagemNaoDoProfessor(String identificador) {
		assertFalse(discussao.doProfessor(mensagemDaDiscussao(identificador)));
	}

	@Entao("a discussão lista as mensagens na ordem {string}")
	public void discussaoNaOrdem(String ordem) {
		assertNull(excecaoCapturada);
		var identificadores = new ArrayList<String>();
		for (var mensagem : discussao) {
			identificadores.add(mensagem.getIdentificador().orElseThrow().toString());
		}
		assertEquals(ordem, identificadores.stream().collect(Collectors.joining(", ")));
	}

	// Então: rejeições

	@Entao("a ação é rejeitada porque o usuário não possui vínculo com o curso da aula")
	public void rejeitadaSemVinculo() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
	}

	@Entao("a ação é rejeitada porque o conteúdo deve ter entre 1 e 1000 caracteres")
	public void rejeitadaConteudo() {
		rejeitadaPorArgumento(Comentario.CONTEUDO_INVALIDO);
	}

	@Entao("a ação é rejeitada porque somente o autor pode editar a mensagem")
	public void rejeitadaEdicaoDeOutro() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
	}

	@Entao("a ação é rejeitada porque somente o autor pode excluir a mensagem")
	public void rejeitadaExclusaoDeOutro() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
	}

	@Entao("a ação é rejeitada porque uma resposta não pode ser respondida")
	public void rejeitadaRespostaDeResposta() {
		rejeitadaPorArgumento(ComentarioServico.RESPOSTA_NAO_RESPONDIVEL);
	}

	@Entao("a ação é rejeitada porque a resposta deve pertencer à mesma aula do comentário")
	public void rejeitadaAulaDiferente() {
		rejeitadaPorArgumento(ComentarioServico.AULA_DIFERENTE);
	}

	private void rejeitadaPorArgumento(String mensagem) {
		assertInstanceOf(IllegalArgumentException.class, excecaoCapturada);
		assertEquals(mensagem, excecaoCapturada.getMessage());
	}
}
