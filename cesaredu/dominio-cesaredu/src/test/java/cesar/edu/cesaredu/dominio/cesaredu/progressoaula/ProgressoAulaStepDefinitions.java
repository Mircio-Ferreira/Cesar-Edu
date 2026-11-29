package cesar.edu.cesaredu.dominio.cesaredu.progressoaula;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.logestudo.SequenciaDeEstudo;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.ContextoAluno;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.SituacaoMatricula;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

/** Steps da conclusão de aulas (AMANDA-F2 RN1 e RN2) e do log de estudo e da sequência de dias (RN3). */
public class ProgressoAulaStepDefinitions {
	private static final Map<String, Integer> ORDINAIS = Map.of("primeira", 1, "segunda", 2, "terceira", 3,
			"quarta", 4);
	private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

	private final ContextoAluno contexto;
	private AulaIdentificador ultimaAula;

	public ProgressoAulaStepDefinitions(ContextoAluno contexto) {
		this.contexto = contexto;
	}

	private static int numero(String ordinal) {
		var numero = ORDINAIS.get(ordinal);
		if (numero == null) {
			throw new IllegalArgumentException("Ordinal desconhecido: " + ordinal);
		}
		return numero;
	}

	private static LocalDate data(String texto) {
		return LocalDate.parse(texto, FORMATO_DATA);
	}

	private void concluir(String ordinal, String titulo) {
		var curso = contexto.curso(titulo);
		ultimaAula = contexto.aula(curso, numero(ordinal));
		contexto.progressoServico.concluirAula(curso, ultimaAula);
	}

	// ----- Dado -----

	@Dado("que já concluí {int} aulas do curso {string}")
	public void jaConclui(int quantidade, String titulo) {
		var curso = contexto.curso(titulo);
		var matricula = contexto.matriculaDe(contexto.usuario, curso);
		for (var numero = 1; numero <= quantidade; numero++) {
			contexto.concluirDireto(matricula, contexto.aula(curso, numero));
		}
	}

	@Dado("que o aluno {string} concluiu a primeira aula do curso {string}")
	public void outroAlunoConcluiu(String login, String titulo) {
		var curso = contexto.curso(titulo);
		var matricula = contexto.matriculaDe(login, curso);
		if (matricula == null) {
			matricula = contexto.criarMatricula(login, curso, SituacaoMatricula.ATIVA, 0);
		}
		contexto.concluirDireto(matricula, contexto.aula(curso, 1));
	}

	@Dado("que concluí a {word} aula do curso {string} em {string}")
	public void concluiEm(String ordinal, String titulo, String data) {
		contexto.relogio.definir(data(data));
		concluir(ordinal, titulo);
	}

	@Dado("que não tenho log de estudo registrado")
	public void semLogDeEstudo() {
		assertTrue(contexto.logs.stream().noneMatch(l -> l.getServidor().equals(contexto.usuarioAtual())));
	}

	// ----- Quando -----

	@Quando("eu concluo a {word} aula do curso {string}")
	public void euConcluo(String ordinal, String titulo) {
		concluir(ordinal, titulo);
	}

	@Quando("eu concluo a {word} aula do curso {string} em {string}")
	public void euConcluoEm(String ordinal, String titulo, String data) {
		contexto.relogio.definir(data(data));
		concluir(ordinal, titulo);
	}

	@Quando("eu tento concluir a {word} aula do curso {string}")
	public void euTentoConcluir(String ordinal, String titulo) {
		contexto.tentar(() -> concluir(ordinal, titulo));
	}

	// ----- Então -----

	@Entao("a aula fica com a situação {string}")
	public void aulaFicaConcluida(String situacao) {
		assertEquals("concluída", situacao);
		var matricula = contexto.matriculaDe(contexto.usuario, contexto.cursoAtual);
		assertTrue(contexto.progressoRepositorio.existeConcluida(matricula.getIdentificador().orElseThrow(), ultimaAula));
	}

	@Entao("a operação é rejeitada porque a aula já foi concluída")
	public void rejeitadaAulaJaConcluida() {
		assertInstanceOf(IllegalStateException.class, contexto.excecao);
		assertEquals(String.format(ProgressoAulaServico.AULA_JA_CONCLUIDA_MODELO, ultimaAula),
				contexto.excecao.getMessage());
	}

	@Entao("nenhum progresso é registrado")
	public void nenhumProgresso() {
		assertTrue(contexto.progressos.isEmpty());
	}

	@Entao("existe um log de estudo em {string}")
	public void existeLog(String data) {
		assertTrue(contexto.logRepositorio.existePorServidorEData(contexto.usuarioAtual(), data(data)));
	}

	@Entao("existe apenas um log de estudo em {string}")
	public void existeApenasUmLog(String data) {
		var quantidade = contexto.logs.stream()
				.filter(l -> l.getServidor().equals(contexto.usuarioAtual()) && l.getData().equals(data(data))).count();
		assertEquals(1, quantidade);
	}

	@Entao("a sequência de dias consecutivos é {int}")
	public void sequenciaDeDias(int dias) {
		var datas = contexto.logRepositorio.listarDatas(contexto.usuarioAtual());
		assertEquals(dias, SequenciaDeEstudo.de(datas).getDias());
	}
}
