package cesar.edu.cesaredu.dominio.cesaredu.tentativaprova;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCurso;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.SituacaoMatricula;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.spi.IMatriculaCursoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.prova.Alternativa;
import cesar.edu.cesaredu.dominio.cesaredu.prova.Prova;
import cesar.edu.cesaredu.dominio.cesaredu.prova.ProvaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.prova.Questao;
import cesar.edu.cesaredu.dominio.cesaredu.prova.spi.IProvaRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.tentativaprova.spi.ITentativaProvaRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

/** Realização da prova pelo servidor (MIRCIO-F1 RN7 a RN9), com repositórios em memória simulados com Mockito. */
public final class TentativaProvaStepDefinitions {
	private static final Instant ENVIO = Instant.parse("2026-12-01T12:00:00Z");

	private final Map<String, Prova> provasPorCurso = new HashMap<>();
	private final Map<String, MatriculaCurso> matriculas = new HashMap<>();
	private final Map<String, TentativaProva> tentativas = new HashMap<>();
	private final ISegurancaServico segurancaServico = mock(ISegurancaServico.class);
	private final IProvaRepositorio provaRepositorio = mock(IProvaRepositorio.class);
	private final IMatriculaCursoRepositorio matriculaRepositorio = mock(IMatriculaCursoRepositorio.class);
	private final ITentativaProvaRepositorio repositorio = mock(ITentativaProvaRepositorio.class);
	private final TentativaProvaServico servico;

	private String usuario = "";
	private List<String> autorizacoes = List.of(Autorizacao.SERVIDOR.name());
	private int proximaMatricula = 1;
	private int proximaTentativa = 1;
	private TentativaProva tentativaRealizada;
	private Prova provaLida;
	private int proximoNumeroLido;
	private RuntimeException excecao;

	public TentativaProvaStepDefinitions() {
		when(segurancaServico.getUsuario()).thenAnswer(chamada -> usuario);
		when(segurancaServico.possuiAutorizacao(any()))
				.thenAnswer(chamada -> autorizacoes.contains((String) chamada.getArgument(0)));

		when(provaRepositorio.existePorCurso(any(), any()))
				.thenAnswer(chamada -> provasPorCurso.containsKey(chamada.getArgument(0).toString()));
		when(provaRepositorio.buscarPorCurso(any())).thenAnswer(chamada -> {
			var prova = provasPorCurso.get(chamada.getArgument(0).toString());
			if (prova == null) {
				throw new AgregadoInexistenteExcecao("Prova inexistente");
			}
			return prova;
		});

		when(matriculaRepositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> matriculas.containsKey(chamada.getArgument(0).toString()));
		when(matriculaRepositorio.buscarPorIdentificador(any()))
				.thenAnswer(chamada -> matriculas.get(chamada.getArgument(0).toString()));
		when(matriculaRepositorio.existePorServidorECurso(any(), any()))
				.thenAnswer(chamada -> matriculaDe(chamada.getArgument(0), chamada.getArgument(1)) != null);
		when(matriculaRepositorio.buscarPorServidorECurso(any(), any()))
				.thenAnswer(chamada -> matriculaDe(chamada.getArgument(0), chamada.getArgument(1)));

		when(repositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> tentativas.containsKey(chamada.getArgument(0).toString()));
		when(repositorio.buscarPorIdentificador(any()))
				.thenAnswer(chamada -> tentativas.get(chamada.getArgument(0).toString()));
		when(repositorio.contarPorMatricula(any()))
				.thenAnswer(chamada -> listarPorMatricula(chamada.getArgument(0)).size());
		when(repositorio.listarPorMatricula(any()))
				.thenAnswer(chamada -> listarPorMatricula(chamada.getArgument(0)));
		when(repositorio.incluir(any())).thenAnswer(chamada -> guardar(chamada.getArgument(0)));

		servico = new TentativaProvaServico(segurancaServico, repositorio, provaRepositorio, matriculaRepositorio,
				Clock.fixed(ENVIO, ZoneOffset.UTC));
	}

	// Apoio

	private MatriculaCurso matriculaDe(UsuarioIdentificador servidor, CursoIdentificador curso) {
		return matriculas.values().stream()
				.filter(m -> m.getServidor().equals(servidor) && m.getCurso().equals(curso)).findFirst().orElse(null);
	}

	private List<TentativaProva> listarPorMatricula(MatriculaCursoIdentificador matricula) {
		return tentativas.values().stream().filter(t -> t.getMatricula().equals(matricula))
				.sorted((a, b) -> Integer.compare(a.getNumero(), b.getNumero())).toList();
	}

	private TentativaProva guardar(TentativaProva tentativa) {
		var identificador = new TentativaProvaIdentificador(String.valueOf(proximaTentativa++));
		var guardada = new TentativaProva(Optional.of(identificador), tentativa.getProva(), tentativa.getMatricula(),
				tentativa.getNumero(), tentativa.getNota(), tentativa.getNotaCorteAplicada(), tentativa.getEnviadaEm(),
				tentativa.getRespostas());
		tentativas.put(identificador.toString(), guardada);
		return guardada;
	}

	private MatriculaCurso matricular(String servidor, String curso, SituacaoMatricula situacao) {
		var existente = matriculaDe(new UsuarioIdentificador(servidor), new CursoIdentificador(curso));
		if (existente != null) {
			matriculas.remove(existente.getIdentificador().orElseThrow().toString());
		}
		var identificador = new MatriculaCursoIdentificador(String.valueOf(proximaMatricula++));
		var matricula = new MatriculaCurso(Optional.of(identificador), new UsuarioIdentificador(servidor),
				new CursoIdentificador(curso), situacao, situacao == SituacaoMatricula.CONCLUIDA ? 100 : 0);
		matriculas.put(identificador.toString(), matricula);
		return matricula;
	}

	private static Prova prova(String curso, int notaCorte, List<Questao> questoes) {
		return new Prova(Optional.of(new ProvaIdentificador("p" + curso)), new CursoIdentificador(curso), notaCorte,
				questoes);
	}

	private static List<Questao> questoes(int quantidade) {
		var lista = new ArrayList<Questao>();
		for (var i = 1; i <= quantidade; i++) {
			lista.add(new Questao("Enunciado da questão " + i,
					List.of(new Alternativa("Alternativa 1", true), new Alternativa("Alternativa 2", false))));
		}
		return lista;
	}

	private static List<Integer> alternativas(String marcadas) {
		var lista = new ArrayList<Integer>();
		for (var marcada : marcadas.split(",")) {
			lista.add(Integer.parseInt(marcada.trim()) - 1);
		}
		return lista;
	}

	private void fazerTentativas(String servidor, String curso, int quantidade) {
		var matricula = matriculaDe(new UsuarioIdentificador(servidor), new CursoIdentificador(curso));
		var prova = provasPorCurso.get(curso);
		for (var numero = 1; numero <= quantidade; numero++) {
			guardar(TentativaProva.realizar(prova, matricula.getIdentificador().orElseThrow(), numero,
					alternativas("1,1,1,1,1").subList(0, prova.getQuestoes().size()), ENVIO));
		}
	}

	private void tentar(Runnable acao) {
		excecao = null;
		try {
			acao.run();
		} catch (RuntimeException e) {
			excecao = e;
		}
	}

	private TentativaProva tentativaDe(String servidor, String curso, int numero) {
		var matricula = matriculaDe(new UsuarioIdentificador(servidor), new CursoIdentificador(curso));
		return listarPorMatricula(matricula.getIdentificador().orElseThrow()).get(numero - 1);
	}

	private TentativaProva minhaTentativa(int numero) {
		return tentativas.values().stream().filter(t -> t.getNumero() == numero && matriculas
				.get(t.getMatricula().toString()).getServidor().equals(new UsuarioIdentificador(usuario)))
				.findFirst().orElseThrow();
	}

	// Dado

	@Dado("que o curso {string} tem a prova com nota de corte {int} e {int} questões, todas com a alternativa 1 correta")
	public void cursoComProva(String curso, int notaCorte, int quantidade) {
		provasPorCurso.put(curso, prova(curso, notaCorte, questoes(quantidade)));
	}

	@Dado("que sou o servidor {string} com matrícula ativa no curso {string}")
	public void souServidorComMatricula(String servidor, String curso) {
		usuario = servidor;
		autorizacoes = List.of(Autorizacao.SERVIDOR.name());
		matricular(servidor, curso, SituacaoMatricula.ATIVA);
	}

	@Dado("que sou o servidor {string} sem matrícula no curso {string}")
	public void souServidorSemMatricula(String servidor, String curso) {
		usuario = servidor;
		autorizacoes = List.of(Autorizacao.SERVIDOR.name());
	}

	@Dado("que tenho matrícula ativa no curso {string}")
	public void tenhoMatriculaAtiva(String curso) {
		matricular(usuario, curso, SituacaoMatricula.ATIVA);
	}

	@Dado("que o curso {string} não tem prova e eu tenho matrícula ativa nele")
	public void cursoSemProva(String curso) {
		matricular(usuario, curso, SituacaoMatricula.ATIVA);
	}

	@Dado("que minha matrícula no curso {string} está concluída")
	public void minhaMatriculaConcluida(String curso) {
		matricular(usuario, curso, SituacaoMatricula.CONCLUIDA);
	}

	@Dado("que minha matrícula no curso {string} está inativa")
	public void minhaMatriculaInativa(String curso) {
		matricular(usuario, curso, SituacaoMatricula.INATIVA);
	}

	@Dado("que sou o usuário {string} com o perfil {string}")
	public void souUsuarioComPerfil(String login, String perfil) {
		usuario = login;
		autorizacoes = List.of(perfil.toUpperCase());
	}

	@Dado("que o servidor {string} tem matrícula ativa no curso {string} e já fez {int} tentativa(s)")
	public void outroServidorComTentativas(String servidor, String curso, int quantidade) {
		matricular(servidor, curso, SituacaoMatricula.ATIVA);
		fazerTentativas(servidor, curso, quantidade);
	}

	@Dado("que eu já fiz {int} tentativa(s) no curso {string}")
	public void euJaFizTentativas(int quantidade, String curso) {
		fazerTentativas(usuario, curso, quantidade);
	}

	@Dado("que o professor altera a nota de corte da prova do curso {string} para {int}")
	public void professorAlteraNotaDeCorte(String curso, int notaCorte) {
		var atual = provasPorCurso.get(curso);
		provasPorCurso.put(curso, prova(curso, notaCorte, atual.getQuestoes()));
	}

	// Quando

	@Quando("eu envio a prova do curso {string} marcando as alternativas {string}")
	public void euEnvioAProva(String curso, String marcadas) {
		tentativaRealizada = servico.realizar(new CursoIdentificador(curso), alternativas(marcadas));
	}

	@Quando("eu tento enviar a prova do curso {string} marcando as alternativas {string}")
	public void euTentoEnviarAProva(String curso, String marcadas) {
		tentar(() -> euEnvioAProva(curso, marcadas));
	}

	@Quando("eu abro a prova do curso {string} para responder")
	public void euAbroAProva(String curso) {
		provaLida = servico.buscarProvaDoCurso(new CursoIdentificador(curso));
		proximoNumeroLido = servico.proximoNumero(new CursoIdentificador(curso));
	}

	@Quando("eu tento abrir a prova do curso {string} para responder")
	public void euTentoAbrirAProva(String curso) {
		tentar(() -> euAbroAProva(curso));
	}

	@Quando("o professor troca o enunciado da questão {int} do curso {string} para {string}")
	public void professorTrocaEnunciado(int questao, String curso, String enunciado) {
		var atual = provasPorCurso.get(curso);
		var novas = new ArrayList<>(atual.getQuestoes());
		novas.set(questao - 1, new Questao(enunciado, novas.get(questao - 1).getAlternativas()));
		provasPorCurso.put(curso, prova(curso, atual.getNotaCorte(), novas));
	}

	@Quando("eu tento consultar a tentativa de {string} no curso {string}")
	public void euTentoConsultarTentativaDeOutro(String servidor, String curso) {
		var tentativa = tentativaDe(servidor, curso, 1);
		tentar(() -> servico.buscar(tentativa.getIdentificador().orElseThrow()));
	}

	@Quando("eu tento alterar a tentativa {int}")
	public void euTentoAlterarATentativa(int numero) {
		var tentativa = minhaTentativa(numero);
		tentar(() -> servico.alterar(tentativa));
	}

	@Quando("eu tento excluir a tentativa {int}")
	public void euTentoExcluirATentativa(int numero) {
		var tentativa = minhaTentativa(numero);
		tentar(() -> servico.excluir(tentativa.getIdentificador().orElseThrow()));
	}

	// Então: RN7

	@Entao("a tentativa é registrada com o número {int}")
	public void tentativaRegistradaComNumero(int numero) {
		assertNotNull(tentativaRealizada);
		assertEquals(numero, tentativaRealizada.getNumero());
		assertEquals(Optional.of(ENVIO), tentativaRealizada.getEnviadaEm());
	}

	@Entao("o curso {string} passa a ter {int} tentativas minhas")
	public void cursoPassaATerTentativas(String curso, int quantidade) {
		var matricula = matriculaDe(new UsuarioIdentificador(usuario), new CursoIdentificador(curso));
		assertEquals(quantidade, listarPorMatricula(matricula.getIdentificador().orElseThrow()).size());
	}

	@Entao("a operação é rejeitada porque a prova exige matrícula do servidor no curso")
	public void rejeitadaSemMatricula() {
		assertInstanceOf(IllegalStateException.class, excecao);
		assertEquals(MatriculaCurso.ACESSO_NEGADO, excecao.getMessage());
	}

	@Entao("a operação é rejeitada porque o curso não possui prova")
	public void rejeitadaSemProva() {
		assertInstanceOf(IllegalStateException.class, excecao);
		assertEquals(String.format(TentativaProvaServico.CURSO_SEM_PROVA_MODELO, "20"), excecao.getMessage());
	}

	@Entao("a operação é rejeitada porque somente o servidor realiza a prova")
	public void rejeitadaNaoServidor() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecao);
		assertEquals(TentativaProvaServico.SOMENTE_SERVIDOR, excecao.getMessage());
	}

	@Entao("a prova mostra {int} questões com {int} alternativas cada")
	public void provaMostraQuestoes(int questoes, int alternativas) {
		assertEquals(questoes, provaLida.getQuestoes().size());
		assertTrue(provaLida.getQuestoes().stream().allMatch(q -> q.getAlternativas().size() == alternativas));
	}

	@Entao("a prova mostra que a próxima tentativa é a {int}")
	public void provaMostraProximaTentativa(int numero) {
		assertEquals(numero, proximoNumeroLido);
	}

	// Então: RN8

	@Entao("a tentativa tem nota {int} e nota de corte aplicada {int}")
	public void tentativaTemNota(int nota, int notaCorte) {
		assertEquals(nota, tentativaRealizada.getNota());
		assertEquals(notaCorte, tentativaRealizada.getNotaCorteAplicada());
	}

	@Entao("a tentativa é aprovada")
	public void tentativaAprovada() {
		assertTrue(tentativaRealizada.isAprovada());
	}

	@Entao("a tentativa é reprovada")
	public void tentativaReprovada() {
		assertFalse(tentativaRealizada.isAprovada());
	}

	@Entao("a operação é rejeitada porque todas as questões devem ser respondidas")
	public void rejeitadaIncompleta() {
		assertInstanceOf(IllegalArgumentException.class, excecao);
		assertEquals(TentativaProva.QUESTOES_SEM_RESPOSTA, excecao.getMessage());
	}

	@Entao("a operação é rejeitada porque a alternativa marcada não existe")
	public void rejeitadaAlternativaInexistente() {
		assertInstanceOf(IllegalArgumentException.class, excecao);
		assertEquals(TentativaProva.ALTERNATIVA_INEXISTENTE, excecao.getMessage());
	}

	// Então: RN9

	@Entao("a revisão da tentativa {int} mostra que a questão {int} foi acertada")
	public void revisaoMostraAcerto(int tentativa, int questao) {
		assertTrue(minhaTentativa(tentativa).getRespostas().get(questao - 1).isAcertou());
	}

	@Entao("a revisão da tentativa {int} mostra que a questão {int} foi errada, com resposta marcada {string} e correta {string}")
	public void revisaoMostraErro(int tentativa, int questao, String marcada, String correta) {
		var resposta = minhaTentativa(tentativa).getRespostas().get(questao - 1);
		assertFalse(resposta.isAcertou());
		assertEquals(marcada, resposta.getTextoMarcada());
		assertEquals(correta, resposta.getTextoCorreta());
	}

	@Entao("a revisão da tentativa {int} mostra o enunciado {string} na questão {int}")
	public void revisaoMostraEnunciado(int tentativa, String enunciado, int questao) {
		assertEquals(enunciado, minhaTentativa(tentativa).getRespostas().get(questao - 1).getEnunciado());
	}

	@Entao("posso consultar a tentativa {int} do curso {string}")
	public void possoConsultarATentativa(int numero, String curso) {
		var tentativa = tentativaDe(usuario, curso, numero);
		assertEquals(tentativa, servico.buscar(tentativa.getIdentificador().orElseThrow()));
	}

	@Entao("a operação é rejeitada porque somente o autor consulta a tentativa")
	public void rejeitadaNaoAutor() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecao);
	}
}
