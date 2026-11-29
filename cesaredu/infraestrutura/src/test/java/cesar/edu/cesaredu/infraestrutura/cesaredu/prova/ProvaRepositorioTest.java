package cesar.edu.cesaredu.infraestrutura.cesaredu.prova;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.prova.Alternativa;
import cesar.edu.cesaredu.dominio.cesaredu.prova.Prova;
import cesar.edu.cesaredu.dominio.cesaredu.prova.ProvaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.prova.Questao;
import cesar.edu.cesaredu.infraestrutura.cesaredu.curso.CursoJpaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import jakarta.persistence.EntityManager;

@DataJpaTest
class ProvaRepositorioTest {
	@Autowired
	private ProvaJpaRepositorio repositorioJpa;

	@Autowired
	private CursoJpaRepositorio cursoRepositorioJpa;

	@Autowired
	private EntityManager entityManager;

	private ProvaRepositorio repositorio;
	private CursoIdentificador curso;
	private CursoIdentificador outroCurso;

	@BeforeEach
	void configurar() {
		repositorio = new ProvaRepositorio(repositorioJpa, cursoRepositorioJpa);
		curso = inserirCurso("Curso 1");
		outroCurso = inserirCurso("Curso 2");
	}

	// O construtor de CursoJpa pertence ao pacote do curso, por isso o curso é inserido por SQL.
	private CursoIdentificador inserirCurso(String titulo) {
		entityManager.createNativeQuery(
				"insert into CUR_CURSO (CUR_TITULO, CUR_DESCRICAO, CUR_SITUACAO, CUR_PROFESSOR) values (?, 'Descrição', 'PUBLICADO', 'professor1')")
				.setParameter(1, titulo).executeUpdate();
		var identificador = entityManager.createNativeQuery("select max(CUR_ID) from CUR_CURSO").getSingleResult();
		return new CursoIdentificador(identificador.toString());
	}

	private void sincronizar() {
		entityManager.flush();
		entityManager.clear();
	}

	private static Questao questao(String enunciado, int corretas, String... textos) {
		var alternativas = new java.util.ArrayList<Alternativa>();
		for (var i = 0; i < textos.length; i++) {
			alternativas.add(new Alternativa(textos[i], i == corretas));
		}
		return new Questao(enunciado, alternativas);
	}

	private static List<Questao> duasQuestoes() {
		return List.of(questao("Qual é a capital do Brasil?", 1, "São Paulo", "Brasília", "Recife"),
				questao("Quanto é 2 + 2?", 0, "4", "5"));
	}

	private Prova novaProva(CursoIdentificador cursoDaProva, int notaCorte, List<Questao> questoes) {
		return new Prova(Optional.empty(), cursoDaProva, notaCorte, questoes);
	}

	@Test
	void incluiGerandoIdentificadorEPreservandoQuestoesEAlternativasEmOrdem() {
		var incluida = repositorio.incluir(novaProva(curso, 70, duasQuestoes()));
		sincronizar();

		var buscada = repositorio.buscarPorIdentificador(incluida.getIdentificador().orElseThrow());

		assertEquals(curso, buscada.getCurso());
		assertEquals(70, buscada.getNotaCorte());
		assertEquals(2, buscada.getQuestoes().size());
		assertEquals("Qual é a capital do Brasil?", buscada.getQuestoes().get(0).getEnunciado());
		assertEquals(List.of("São Paulo", "Brasília", "Recife"),
				buscada.getQuestoes().get(0).getAlternativas().stream().map(Alternativa::getTexto).toList());
		assertEquals("Quanto é 2 + 2?", buscada.getQuestoes().get(1).getEnunciado());
		assertEquals(List.of(1, 0), buscada.gabarito());
	}

	@Test
	void buscaPorIdentificadorInexistenteLancaExcecao() {
		assertThrows(AgregadoInexistenteExcecao.class, () -> repositorio.buscarPorIdentificador(new ProvaIdentificador("999")));
		assertThrows(AgregadoInexistenteExcecao.class, () -> repositorio.buscarPorIdentificador(new ProvaIdentificador("abc")));
	}

	@Test
	void existePorIdentificadorNaoLancaExcecaoParaIdentificadorQueNaoELong() {
		var incluida = repositorio.incluir(novaProva(curso, 70, duasQuestoes()));

		assertTrue(repositorio.existePorIdentificador(incluida.getIdentificador().orElseThrow()));
		assertFalse(repositorio.existePorIdentificador(new ProvaIdentificador("abc")));
		assertFalse(repositorio.existePorIdentificador(new ProvaIdentificador("999")));
	}

	@Test
	void existePorCursoConsideraOIdentificadorIgnorado() {
		var incluida = repositorio.incluir(novaProva(curso, 70, duasQuestoes()));
		sincronizar();
		var identificador = incluida.getIdentificador().orElseThrow();

		assertTrue(repositorio.existePorCurso(curso, Optional.empty()));
		assertFalse(repositorio.existePorCurso(curso, Optional.of(identificador)));
		assertFalse(repositorio.existePorCurso(outroCurso, Optional.empty()));
		assertFalse(repositorio.existePorCurso(new CursoIdentificador("abc"), Optional.empty()));
	}

	@Test
	void alteraSubstituindoQuestoesSemViolarRestricoes() {
		var identificador = repositorio.incluir(novaProva(curso, 70, duasQuestoes())).getIdentificador().orElseThrow();
		sincronizar();

		repositorio.alterar(new Prova(Optional.of(identificador), curso, 80, List.of(questao("Primeira", 0, "a", "b"),
				questao("Segunda", 1, "c", "d", "e"), questao("Terceira", 2, "f", "g", "h"))));
		sincronizar();

		var tres = repositorio.buscarPorIdentificador(identificador);
		assertEquals(80, tres.getNotaCorte());
		assertEquals(List.of("Primeira", "Segunda", "Terceira"),
				tres.getQuestoes().stream().map(Questao::getEnunciado).toList());
		assertEquals(List.of(0, 1, 2), tres.gabarito());

		repositorio.alterar(new Prova(Optional.of(identificador), curso, 90, List.of(questao("Única", 1, "x", "y"))));
		sincronizar();

		var uma = repositorio.buscarPorIdentificador(identificador);
		assertEquals(90, uma.getNotaCorte());
		assertEquals(1, uma.getQuestoes().size());
		assertEquals(1L, contar("QUE_QUESTAO"));
		assertEquals(2L, contar("ALT_ALTERNATIVA"));
	}

	@Test
	void excluiAProvaComSuasQuestoesEAlternativas() {
		var identificador = repositorio.incluir(novaProva(curso, 70, duasQuestoes())).getIdentificador().orElseThrow();
		sincronizar();

		repositorio.excluir(identificador);
		sincronizar();

		assertFalse(repositorio.existePorIdentificador(identificador));
		assertEquals(0L, contar("PRO_PROVA"));
		assertEquals(0L, contar("QUE_QUESTAO"));
		assertEquals(0L, contar("ALT_ALTERNATIVA"));
	}

	@Test
	void obancoImpedeSegundaProvaParaOMesmoCurso() {
		repositorio.incluir(novaProva(curso, 70, duasQuestoes()));
		sincronizar();

		assertThrows(DataIntegrityViolationException.class,
				() -> repositorio.incluir(novaProva(curso, 75, duasQuestoes())));
	}

	private long contar(String tabela) {
		return ((Number) entityManager.createNativeQuery("select count(*) from " + tabela).getSingleResult())
				.longValue();
	}
}
