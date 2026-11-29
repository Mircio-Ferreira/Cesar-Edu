package cesar.edu.cesaredu.dominio.cesaredu.prova;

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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.dominio.cesaredu.curso.Curso;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.curso.SituacaoCurso;
import cesar.edu.cesaredu.dominio.cesaredu.curso.spi.ICursoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.professor.ProfessorIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.prova.spi.IProvaRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.tentativaprova.TentativaProva;
import cesar.edu.cesaredu.dominio.cesaredu.tentativaprova.TentativaProvaIdentificador;
import dev.sauloaraujo.d5.framework.dominio.AgregadoExistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

public final class ProvaStepDefinitions {
	private static final MatriculaCursoIdentificador MATRICULA = new MatriculaCursoIdentificador("1");

	private final Map<String, Curso> cursos = new HashMap<>();
	private final Map<String, Prova> provas = new HashMap<>();
	private final Map<String, TentativaProva> tentativas = new HashMap<>();
	private final ISegurancaServico segurancaServico = mock(ISegurancaServico.class);
	private final IProvaRepositorio repositorio = mock(IProvaRepositorio.class);
	private final ICursoRepositorio cursoRepositorio = mock(ICursoRepositorio.class);
	private final ProvaServico servico = new ProvaServico(segurancaServico, repositorio, cursoRepositorio);

	private String usuario = "";
	private List<String> autorizacoes = List.of();
	private int proximoIdentificador = 1000;
	private Prova provaIncluida;
	private Prova provaEncontrada;
	private TentativaProva novaTentativa;
	private boolean sucesso;
	private RuntimeException excecaoCapturada;

	public ProvaStepDefinitions() {
		when(segurancaServico.getUsuario()).thenAnswer(chamada -> usuario);
		when(segurancaServico.possuiAutorizacao(any()))
				.thenAnswer(chamada -> autorizacoes.contains((String) chamada.getArgument(0)));

		when(cursoRepositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> cursos.containsKey(chamada.getArgument(0).toString()));
		when(cursoRepositorio.buscarPorIdentificador(any()))
				.thenAnswer(chamada -> cursos.get(chamada.getArgument(0).toString()));

		when(repositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> provas.containsKey(chamada.getArgument(0).toString()));
		when(repositorio.buscarPorIdentificador(any())).thenAnswer(chamada -> {
			ProvaIdentificador identificador = chamada.getArgument(0);
			var prova = provas.get(identificador.toString());
			if (prova == null) {
				throw new AgregadoInexistenteExcecao(
						String.format(ProvaServico.IDENTIFICADOR_INEXISTENTE_MODELO, identificador));
			}
			return prova;
		});
		when(repositorio.existePorCurso(any(), any())).thenAnswer(chamada -> {
			CursoIdentificador curso = chamada.getArgument(0);
			Optional<ProvaIdentificador> ignorado = chamada.getArgument(1);
			return provas.values().stream()
					.anyMatch(prova -> prova.getCurso().equals(curso) && !prova.getIdentificador().equals(ignorado));
		});
		when(repositorio.incluir(any())).thenAnswer(chamada -> {
			Prova prova = chamada.getArgument(0);
			var identificador = new ProvaIdentificador(String.valueOf(proximoIdentificador++));
			var incluida = new Prova(Optional.of(identificador), prova.getCurso(), prova.getNotaCorte(),
					prova.getQuestoes());
			provas.put(identificador.toString(), incluida);
			return incluida;
		});
		doAnswer(chamada -> {
			Prova prova = chamada.getArgument(0);
			provas.put(prova.getIdentificador().orElseThrow().toString(), prova);
			return null;
		}).when(repositorio).alterar(any());
		doAnswer(chamada -> {
			provas.remove(chamada.getArgument(0).toString());
			return null;
		}).when(repositorio).excluir(any());
	}

	// Montagem de questões

	private static Questao questao(int alternativas, int corretas) {
		var lista = new ArrayList<Alternativa>();
		for (var i = 1; i <= alternativas; i++) {
			lista.add(new Alternativa("Alternativa " + i, i <= corretas));
		}
		return new Questao("Enunciado da questão", lista);
	}

	private static List<Questao> questoesValidas(int quantidade) {
		var lista = new ArrayList<Questao>();
		for (var i = 0; i < quantidade; i++) {
			lista.add(questao(2, 1));
		}
		return lista;
	}

	private static Prova novaProva(String curso, int notaCorte, Supplier<List<Questao>> questoes) {
		return new Prova(Optional.empty(), new CursoIdentificador(curso), notaCorte, questoes.get());
	}

	private Prova provaAlterada(String identificador, int notaCorte, Supplier<List<Questao>> questoes) {
		var atual = provas.get(identificador);
		return new Prova(Optional.of(new ProvaIdentificador(identificador)), atual.getCurso(), notaCorte,
				questoes.get());
	}

	private void executar(Runnable acao) {
		try {
			acao.run();
			sucesso = true;
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}

	private void incluir(Supplier<Prova> prova) {
		executar(() -> provaIncluida = servico.incluir(prova.get()));
	}

	private void alterar(Supplier<Prova> prova) {
		executar(() -> servico.alterar(prova.get()));
	}

	// Dado

	@Dado("que existe o curso de identificador {string} cujo professor responsável é {string}")
	public void existeCurso(String identificador, String professor) {
		cursos.put(identificador, new Curso(Optional.of(new CursoIdentificador(identificador)),
				"Curso " + identificador, "Descrição do curso", SituacaoCurso.PUBLICADO,
				new ProfessorIdentificador(professor)));
	}

	@Dado("que o curso {string} não possui prova")
	public void cursoSemProva(String curso) {
		provas.values().removeIf(prova -> prova.getCurso().toString().equals(curso));
	}

	@Dado("que sou o professor {string}")
	public void souProfessor(String professor) {
		usuario = professor;
		autorizacoes = List.of(Autorizacao.PROFESSOR.name());
	}

	@Dado("que sou um gestor")
	public void souGestor() {
		usuario = "gestor1";
		autorizacoes = List.of(Autorizacao.GESTOR.name());
	}

	@Dado("que sou um servidor")
	public void souServidor() {
		usuario = "servidor1";
		autorizacoes = List.of(Autorizacao.SERVIDOR.name());
	}

	@Dado("que o curso {string} possui a prova {string} com nota de corte {int} e {int} questões válidas")
	public void cursoPossuiProva(String curso, String identificador, int notaCorte, int questoes) {
		provas.put(identificador, new Prova(Optional.of(new ProvaIdentificador(identificador)),
				new CursoIdentificador(curso), notaCorte, questoesValidas(questoes)));
	}

	@Dado("que existe a tentativa {string} da prova {string} com nota {int} e nota de corte aplicada {int}")
	public void existeTentativa(String identificador, String prova, int nota, int notaCorteAplicada) {
		tentativas.put(identificador,
				new TentativaProva(Optional.of(new TentativaProvaIdentificador(identificador)),
						new ProvaIdentificador(prova), MATRICULA, 1, nota, notaCorteAplicada));
	}

	// Quando: inclusão

	@Quando("eu incluo para o curso {string} uma prova com nota de corte {int} e {int} questão/questões válida(s)")
	public void incluoProvaValida(String curso, int notaCorte, int questoes) {
		incluir(() -> novaProva(curso, notaCorte, () -> questoesValidas(questoes)));
	}

	@Quando("eu tento incluir para o curso {string} uma prova com nota de corte {int} e {int} questão/questões válida(s)")
	public void tentoIncluirProvaValida(String curso, int notaCorte, int questoes) {
		incluoProvaValida(curso, notaCorte, questoes);
	}

	@Quando("eu tento incluir para o curso {string} uma prova com nota de corte {int} e sem questões")
	public void tentoIncluirSemQuestoes(String curso, int notaCorte) {
		incluir(() -> novaProva(curso, notaCorte, List::of));
	}

	@Quando("eu tento incluir para o curso {string} uma prova com nota de corte {int} e uma questão com {int} alternativa")
	public void tentoIncluirQuestaoComUmaAlternativa(String curso, int notaCorte, int alternativas) {
		incluir(() -> novaProva(curso, notaCorte, () -> List.of(questao(alternativas, 1))));
	}

	@Quando("eu tento incluir para o curso {string} uma prova com nota de corte {int} e uma questão com {int} alternativas e nenhuma correta")
	public void tentoIncluirQuestaoSemCorreta(String curso, int notaCorte, int alternativas) {
		incluir(() -> novaProva(curso, notaCorte, () -> List.of(questao(alternativas, 0))));
	}

	@Quando("eu tento incluir para o curso {string} uma prova com nota de corte {int} e uma questão com {int} alternativas e {int} corretas")
	public void tentoIncluirQuestaoComVariasCorretas(String curso, int notaCorte, int alternativas, int corretas) {
		incluir(() -> novaProva(curso, notaCorte, () -> List.of(questao(alternativas, corretas))));
	}

	// Quando: alteração

	@Quando("eu altero a prova {string} para nota de corte {int} e {int} questões válidas")
	public void alteroProva(String identificador, int notaCorte, int questoes) {
		alterar(() -> provaAlterada(identificador, notaCorte, () -> questoesValidas(questoes)));
	}

	@Quando("eu tento alterar a prova {string} para nota de corte {int} e {int} questões válidas")
	public void tentoAlterarProva(String identificador, int notaCorte, int questoes) {
		alteroProva(identificador, notaCorte, questoes);
	}

	@Quando("eu tento alterar a prova {string} para nota de corte {int} e sem questões")
	public void tentoAlterarSemQuestoes(String identificador, int notaCorte) {
		alterar(() -> provaAlterada(identificador, notaCorte, List::of));
	}

	@Quando("eu tento alterar a prova {string} para nota de corte {int} e uma questão com {int} alternativa")
	public void tentoAlterarQuestaoComUmaAlternativa(String identificador, int notaCorte, int alternativas) {
		alterar(() -> provaAlterada(identificador, notaCorte, () -> List.of(questao(alternativas, 1))));
	}

	@Quando("eu tento alterar a prova {string} para nota de corte {int} e uma questão com {int} alternativas e nenhuma correta")
	public void tentoAlterarQuestaoSemCorreta(String identificador, int notaCorte, int alternativas) {
		alterar(() -> provaAlterada(identificador, notaCorte, () -> List.of(questao(alternativas, 0))));
	}

	@Quando("eu tento alterar a prova {string} para o curso {string}")
	public void tentoAlterarCurso(String identificador, String curso) {
		var atual = provas.get(identificador);
		alterar(() -> new Prova(atual.getIdentificador(), new CursoIdentificador(curso), atual.getNotaCorte(),
				atual.getQuestoes()));
	}

	@Quando("eu tento alterar a prova {string}")
	public void tentoAlterarSemMudancas(String identificador) {
		alterar(() -> provaAlterada(identificador, 80, () -> questoesValidas(2)));
	}

	// Quando: busca, exclusão e tentativa

	@Quando("eu busco a prova {string}")
	public void buscoProva(String identificador) {
		executar(() -> provaEncontrada = servico.buscar(new ProvaIdentificador(identificador)));
	}

	@Quando("eu tento buscar a prova {string}")
	public void tentoBuscarProva(String identificador) {
		buscoProva(identificador);
	}

	@Quando("eu excluo a prova {string}")
	public void excluoProva(String identificador) {
		executar(() -> servico.excluir(new ProvaIdentificador(identificador)));
	}

	@Quando("eu tento excluir a prova {string}")
	public void tentoExcluirProva(String identificador) {
		excluoProva(identificador);
	}

	@Quando("é registrada uma nova tentativa da prova {string} com nota {int}")
	public void registradaNovaTentativa(String identificador, int nota) {
		novaTentativa = TentativaProva.registrar(provas.get(identificador), MATRICULA, tentativas.size() + 1, nota);
	}

	// Então: sucesso

	@Entao("a prova é incluída com sucesso")
	public void provaIncluidaComSucesso() {
		assertNull(excecaoCapturada);
		assertNotNull(provaIncluida);
		assertTrue(provaIncluida.getIdentificador().isPresent());
	}

	@Entao("a prova é alterada com sucesso")
	public void provaAlteradaComSucesso() {
		assertNull(excecaoCapturada);
		assertTrue(sucesso);
	}

	@Entao("a prova é excluída com sucesso")
	public void provaExcluidaComSucesso() {
		assertNull(excecaoCapturada);
		assertTrue(sucesso);
	}

	@Entao("a prova é encontrada com nota de corte {int}")
	public void provaEncontradaComNotaCorte(int notaCorte) {
		assertNull(excecaoCapturada);
		assertNotNull(provaEncontrada);
		assertEquals(notaCorte, provaEncontrada.getNotaCorte());
	}

	// Então: estado depois da operação

	@Entao("o curso {string} passa a possuir uma prova com nota de corte {int}")
	public void cursoPassaAPossuirProva(String curso, int notaCorte) {
		var prova = provas.values().stream().filter(p -> p.getCurso().toString().equals(curso)).findFirst();
		assertTrue(prova.isPresent());
		assertEquals(notaCorte, prova.get().getNotaCorte());
	}

	@Entao("o curso {string} passa a não possuir prova")
	public void cursoPassaANaoPossuirProva(String curso) {
		assertFalse(provas.values().stream().anyMatch(p -> p.getCurso().toString().equals(curso)));
	}

	@Entao("a prova {string} passa a ter nota de corte {int} e {int} questões")
	public void provaPassaATer(String identificador, int notaCorte, int questoes) {
		provaTem(identificador, notaCorte, questoes);
	}

	@Entao("a prova {string} continua com nota de corte {int} e {int} questões")
	public void provaContinuaCom(String identificador, int notaCorte, int questoes) {
		provaTem(identificador, notaCorte, questoes);
	}

	private void provaTem(String identificador, int notaCorte, int questoes) {
		var prova = provas.get(identificador);
		assertNotNull(prova);
		assertEquals(notaCorte, prova.getNotaCorte());
		assertEquals(questoes, prova.getQuestoes().size());
	}

	// Então: RN4

	@Entao("a tentativa {string} continua com nota de corte aplicada {int}")
	public void tentativaContinuaComNotaCorte(String identificador, int notaCorteAplicada) {
		assertEquals(notaCorteAplicada, tentativas.get(identificador).getNotaCorteAplicada());
	}

	@Entao("a tentativa {string} continua aprovada")
	public void tentativaContinuaAprovada(String identificador) {
		assertTrue(tentativas.get(identificador).isAprovada());
	}

	@Entao("a nova tentativa registra nota de corte aplicada {int}")
	public void novaTentativaRegistraNotaCorte(int notaCorteAplicada) {
		assertEquals(notaCorteAplicada, novaTentativa.getNotaCorteAplicada());
	}

	@Entao("a nova tentativa é reprovada")
	public void novaTentativaReprovada() {
		assertFalse(novaTentativa.isAprovada());
	}

	// Então: rejeições

	@Entao("a operação é rejeitada porque a prova deve possuir ao menos uma questão")
	public void rejeitadaSemQuestoes() {
		rejeitadaPorArgumento(Prova.SEM_QUESTOES_MENSAGEM);
	}

	@Entao("a operação é rejeitada porque cada questão deve possuir ao menos 2 alternativas")
	public void rejeitadaPoucasAlternativas() {
		rejeitadaPorArgumento(Questao.MINIMO_ALTERNATIVAS_MENSAGEM);
	}

	@Entao("a operação é rejeitada porque cada questão deve possuir exatamente uma alternativa correta")
	public void rejeitadaSemUmaCorreta() {
		rejeitadaPorArgumento(Questao.UMA_CORRETA_MENSAGEM);
	}

	@Entao("a operação é rejeitada porque a nota de corte deve ser superior a 50")
	public void rejeitadaNotaCorteMinima() {
		rejeitadaPorArgumento(Prova.NOTA_CORTE_MINIMA_MENSAGEM);
	}

	@Entao("a operação é rejeitada porque a nota de corte deve ser no máximo 100")
	public void rejeitadaNotaCorteMaxima() {
		rejeitadaPorArgumento(Prova.NOTA_CORTE_MAXIMA_MENSAGEM);
	}

	@Entao("a operação é rejeitada porque o curso da prova não pode ser alterado")
	public void rejeitadaCursoImutavel() {
		rejeitadaPorArgumento(ProvaServico.CURSO_IMUTAVEL);
	}

	private void rejeitadaPorArgumento(String mensagem) {
		assertInstanceOf(IllegalArgumentException.class, excecaoCapturada);
		assertEquals(mensagem, excecaoCapturada.getMessage());
	}

	@Entao("a operação é rejeitada porque o curso {string} já possui prova")
	public void rejeitadaCursoComProva(String curso) {
		assertInstanceOf(AgregadoExistenteExcecao.class, excecaoCapturada);
		assertEquals(String.format(ProvaServico.CURSO_COM_PROVA_MODELO, curso), excecaoCapturada.getMessage());
	}

	@Entao("a operação é rejeitada por falta de autorização")
	public void rejeitadaPorFaltaDeAutorizacao() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
	}
}
