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
import cesar.edu.cesaredu.dominio.cesaredu.prova.ProvaIdentificador;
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
		return new ProvaConsulta(Optional.of(ordenacao), Optional.of(descendente), pagina, tamanho, cursoTitulo,
				Optional.empty());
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

	private ProvaIdentificador incluirProvaDoCurso(CursoIdentificador curso, int notaCorte) {
		incluirProva(curso, notaCorte, 1);
		return new ProvaIdentificador(entityManager.createNativeQuery("select max(PRO_ID) from PRO_PROVA")
				.getSingleResult().toString());
	}

	private long inserirMatricula(CursoIdentificador curso, String servidor) {
		entityManager.createNativeQuery(
				"insert into MTC_MATRICULA_CURSO (CUR_ID, MTC_SERVIDOR, MTC_SITUACAO) values (?, ?, 'ATIVA')")
				.setParameter(1, Long.valueOf(curso.toString())).setParameter(2, servidor).executeUpdate();
		return Long.parseLong(entityManager.createNativeQuery("select max(MTC_ID) from MTC_MATRICULA_CURSO")
				.getSingleResult().toString());
	}

	private void inserirTentativa(ProvaIdentificador prova, long matricula, int numero, int nota, int notaCorte) {
		entityManager.createNativeQuery(
				"insert into TEN_TENTATIVA_PROVA (PRO_ID, MTC_ID, TEN_NUMERO, TEN_NOTA, TEN_NOTA_CORTE_APLICADA) values (?, ?, ?, ?, ?)")
				.setParameter(1, Long.valueOf(prova.toString())).setParameter(2, matricula).setParameter(3, numero)
				.setParameter(4, nota).setParameter(5, notaCorte).executeUpdate();
	}

	@Test
	void pesquisaPeloCursoRetornaApenasAProvaDele() {
		incluirProva(inserirCurso("Java", "professor1"), 70, 1);
		var python = inserirCurso("Python", "professor1");
		incluirProva(python, 60, 2);

		var resultado = repositorioAplicacao.pesquisar(new ProvaConsulta(Optional.of(ProvaOrdenacao.CURSO_TITULO),
				Optional.of(false), Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(python)));

		assertEquals(1, resultado.getTotal());
		assertEquals("Python", resultado.getProjecoes().get(0).getCursoTitulo());
	}

	@Test
	void desempenhoCalculaAlunosAprovacaoNaPrimeiraTentativaEMedia() {
		var curso = inserirCurso("Java", "professor1");
		var prova = incluirProvaDoCurso(curso, 70);
		var ana = inserirMatricula(curso, "ana");
		var bia = inserirMatricula(curso, "bia");
		var caio = inserirMatricula(curso, "caio");
		inserirTentativa(prova, ana, 1, 90, 70); // aprovada na 1ª
		inserirTentativa(prova, bia, 1, 60, 70); // reprovada na 1ª
		inserirTentativa(prova, bia, 2, 80, 70); // aprovada na 2ª: não conta como 1ª
		inserirTentativa(prova, caio, 1, 70, 70); // nota igual ao corte aprova
		entityManager.flush();
		entityManager.clear();

		var desempenho = repositorioAplicacao.desempenho(prova);

		assertEquals(3, desempenho.getAlunosQueFizeram());
		assertEquals(67, desempenho.getAprovacaoPrimeiraTentativa()); // 2 de 3
		assertEquals(75.0, desempenho.getMediaNotas()); // (90 + 60 + 80 + 70) / 4
	}

	@Test
	void desempenhoSemTentativasEhZerado() {
		var prova = incluirProvaDoCurso(inserirCurso("Java", "professor1"), 70);

		var desempenho = repositorioAplicacao.desempenho(prova);

		assertEquals(0, desempenho.getAlunosQueFizeram());
		assertEquals(0, desempenho.getAprovacaoPrimeiraTentativa());
		assertEquals(0.0, desempenho.getMediaNotas());
	}

	@Test
	void desempenhoUsaAsTentativasDaPropriaProva() {
		var curso = inserirCurso("Java", "professor1");
		var outroCurso = inserirCurso("Python", "professor1");
		var prova = incluirProvaDoCurso(curso, 70);
		var outraProva = incluirProvaDoCurso(outroCurso, 70);
		inserirTentativa(outraProva, inserirMatricula(outroCurso, "ana"), 1, 100, 70);
		entityManager.flush();
		entityManager.clear();

		assertEquals(0, repositorioAplicacao.desempenho(prova).getAlunosQueFizeram());
		assertEquals(1, repositorioAplicacao.desempenho(outraProva).getAlunosQueFizeram());
	}
}
