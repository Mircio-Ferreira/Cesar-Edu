package cesar.edu.cesaredu.infraestrutura.cesaredu.prova;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import cesar.edu.cesaredu.aplicacao.cesaredu.prova.ProvaConsulta;
import cesar.edu.cesaredu.aplicacao.cesaredu.prova.ProvaOrdenacao;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.prova.Alternativa;
import cesar.edu.cesaredu.dominio.cesaredu.prova.Prova;
import cesar.edu.cesaredu.dominio.cesaredu.prova.Questao;
import cesar.edu.cesaredu.infraestrutura.cesaredu.curso.CursoJpaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import jakarta.persistence.EntityManager;

@DataJpaTest
class ProvaAplicacaoRepositorioTest {
	@Autowired
	private ProvaJpaRepositorio repositorioJpa;

	@Autowired
	private CursoJpaRepositorio cursoRepositorioJpa;

	@Autowired
	private EntityManager entityManager;

	private ProvaRepositorio repositorio;
	private ProvaAplicacaoRepositorio repositorioAplicacao;
	private String usuario = "professor1";

	@BeforeEach
	void configurar() {
		repositorio = new ProvaRepositorio(repositorioJpa, cursoRepositorioJpa);
		repositorioAplicacao = new ProvaAplicacaoRepositorio(repositorioJpa, new ISegurancaServico() {
			@Override
			public String getUsuario() {
				return usuario;
			}

			@Override
			public List<String> getAutorizacoes() {
				return List.of("PROFESSOR");
			}
		});
	}

	// O construtor de CursoJpa pertence ao pacote do curso, por isso o curso é inserido por SQL.
	private CursoIdentificador inserirCurso(String titulo, String professor) {
		entityManager.createNativeQuery(
				"insert into CUR_CURSO (CUR_TITULO, CUR_DESCRICAO, CUR_SITUACAO, CUR_PROFESSOR) values (?, 'Descrição', 'PUBLICADO', ?)")
				.setParameter(1, titulo).setParameter(2, professor).executeUpdate();
		return new CursoIdentificador(
				entityManager.createNativeQuery("select max(CUR_ID) from CUR_CURSO").getSingleResult().toString());
	}

	private void incluirProva(CursoIdentificador curso, int notaCorte, int questoes) {
		var lista = new java.util.ArrayList<Questao>();
		for (var i = 0; i < questoes; i++) {
			lista.add(new Questao("Pergunta " + i, List.of(new Alternativa("Sim", true), new Alternativa("Não", false))));
		}
		repositorio.incluir(new Prova(Optional.empty(), curso, notaCorte, lista));
		entityManager.flush();
		entityManager.clear();
	}

	private static ProvaConsulta consultar(ProvaOrdenacao ordenacao, boolean descendente, Optional<Integer> pagina,
			Optional<Integer> tamanho, Optional<String> cursoTitulo) {
		return new ProvaConsulta(Optional.of(ordenacao), Optional.of(descendente), pagina, tamanho, cursoTitulo);
	}

	private static ProvaConsulta consultar(Optional<String> cursoTitulo) {
		return consultar(ProvaOrdenacao.CURSO_TITULO, false, Optional.empty(), Optional.empty(), cursoTitulo);
	}

	@Test
	void pesquisaRetornaProjecaoSomenteDasProvasDosCursosDoProfessorAutenticado() {
		incluirProva(inserirCurso("Java", "professor1"), 70, 3);
		incluirProva(inserirCurso("Python", "professor2"), 60, 1);

		var resultado = repositorioAplicacao.pesquisar(consultar(Optional.empty()));

		assertEquals(1, resultado.getTotal());
		var projecao = resultado.getProjecoes().get(0);
		assertEquals("Java", projecao.getCursoTitulo());
		assertEquals(70, projecao.getNotaCorte());
		assertEquals(3, projecao.getQuantidadeQuestoes());
		assertTrue(projecao.getCurso().toString().matches("\\d+"));
	}

	@Test
	void pesquisaDeOutroProfessorNaoVeAsProvasAlheias() {
		incluirProva(inserirCurso("Java", "professor1"), 70, 1);
		usuario = "professor3";

		assertEquals(0, repositorioAplicacao.pesquisar(consultar(Optional.empty())).getTotal());
	}

	@Test
	void pesquisaFiltraPorTrechoDoTituloDoCursoSemDiferenciarMaiusculas() {
		incluirProva(inserirCurso("Java Básico", "professor1"), 70, 1);
		incluirProva(inserirCurso("Python", "professor1"), 60, 1);

		var resultado = repositorioAplicacao.pesquisar(consultar(Optional.of("JAVA")));

		assertEquals(1, resultado.getTotal());
		assertEquals("Java Básico", resultado.getProjecoes().get(0).getCursoTitulo());
	}

	@Test
	void pesquisaTrataOsCaracteresCoringaDoLikeComoTextoComum() {
		incluirProva(inserirCurso("Java", "professor1"), 70, 1);

		assertEquals(0, repositorioAplicacao.pesquisar(consultar(Optional.of("%"))).getTotal());
		assertEquals(0, repositorioAplicacao.pesquisar(consultar(Optional.of("_"))).getTotal());
	}

	@Test
	void pesquisaOrdenadaPorTituloDoCurso() {
		incluirProva(inserirCurso("Python", "professor1"), 60, 1);
		incluirProva(inserirCurso("Java", "professor1"), 70, 1);

		var ascendente = repositorioAplicacao.pesquisar(
				consultar(ProvaOrdenacao.CURSO_TITULO, false, Optional.empty(), Optional.empty(), Optional.empty()));
		var descendente = repositorioAplicacao.pesquisar(
				consultar(ProvaOrdenacao.CURSO_TITULO, true, Optional.empty(), Optional.empty(), Optional.empty()));

		assertEquals(List.of("Java", "Python"), ascendente.getProjecoes().stream().map(p -> p.getCursoTitulo()).toList());
		assertEquals(List.of("Python", "Java"), descendente.getProjecoes().stream().map(p -> p.getCursoTitulo()).toList());
	}

	@Test
	void pesquisaOrdenadaPorNotaDeCorte() {
		incluirProva(inserirCurso("Java", "professor1"), 80, 1);
		incluirProva(inserirCurso("Python", "professor1"), 60, 1);

		var resultado = repositorioAplicacao.pesquisar(
				consultar(ProvaOrdenacao.NOTA_CORTE, false, Optional.empty(), Optional.empty(), Optional.empty()));

		assertEquals(List.of(60, 80), resultado.getProjecoes().stream().map(p -> p.getNotaCorte()).toList());
	}

	@Test
	void pesquisaPaginaOsResultadosEInformaOTotal() {
		incluirProva(inserirCurso("A", "professor1"), 60, 1);
		incluirProva(inserirCurso("B", "professor1"), 61, 1);
		incluirProva(inserirCurso("C", "professor1"), 62, 1);

		var primeira = repositorioAplicacao.pesquisar(consultar(ProvaOrdenacao.CURSO_TITULO, false, Optional.of(0),
				Optional.of(2), Optional.empty()));
		var segunda = repositorioAplicacao.pesquisar(consultar(ProvaOrdenacao.CURSO_TITULO, false, Optional.of(1),
				Optional.of(2), Optional.empty()));

		assertEquals(3, primeira.getTotal());
		assertEquals(List.of("A", "B"), primeira.getProjecoes().stream().map(p -> p.getCursoTitulo()).toList());
		assertEquals(List.of("C"), segunda.getProjecoes().stream().map(p -> p.getCursoTitulo()).toList());
	}
}
