package cesar.edu.cesaredu.infraestrutura.cesaredu.progressoaula;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import cesar.edu.cesaredu.aplicacao.cesaredu.progressoaula.ProgressoAulaConsulta;
import cesar.edu.cesaredu.aplicacao.cesaredu.progressoaula.ProgressoAulaOrdenacao;
import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCurso;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.SituacaoMatricula;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.ProgressoAula;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import cesar.edu.cesaredu.infraestrutura.cesaredu.integracao.MatriculaCursoJpa;
import cesar.edu.cesaredu.infraestrutura.cesaredu.matriculacurso.MatriculaCursoJpaRepositorio;
import cesar.edu.cesaredu.infraestrutura.cesaredu.matriculacurso.MatriculaCursoRepositorio;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import jakarta.persistence.EntityManager;

@DataJpaTest
class ProgressoAulaAplicacaoRepositorioTest {
	private static final LocalDate DATA = LocalDate.of(2026, 3, 10);

	@Autowired
	private ProgressoAulaJpaRepositorio repositorioJpa;

	@Autowired
	private MatriculaCursoJpaRepositorio matriculaRepositorioJpa;

	@Autowired
	private EntityManager entityManager;

	private ProgressoAulaRepositorio repositorio;
	private MatriculaCursoRepositorio matriculaRepositorio;
	private ProgressoAulaAplicacaoRepositorio repositorioAplicacao;
	private String usuario = "aluno1";
	private CursoIdentificador curso;
	private AulaIdentificador aula1;
	private AulaIdentificador aula2;
	private MatriculaCursoIdentificador matricula;

	@BeforeEach
	void configurar() {
		repositorio = new ProgressoAulaRepositorio(repositorioJpa);
		matriculaRepositorio = new MatriculaCursoRepositorio(matriculaRepositorioJpa);
		repositorioAplicacao = new ProgressoAulaAplicacaoRepositorio(repositorioJpa, matriculaRepositorioJpa,
				new ISegurancaServico() {
					@Override
					public String getUsuario() {
						return usuario;
					}

					@Override
					public List<String> getAutorizacoes() {
						return List.of("SERVIDOR");
					}
				});
		curso = inserirCurso("Licitações");
		var modulo1 = inserirModulo(curso, "Módulo B", 2);
		var modulo2 = inserirModulo(curso, "Módulo A", 1);
		aula1 = inserirAula(modulo1, "Aula do módulo B", 1, "ATIVA");
		aula2 = inserirAula(modulo2, "Aula do módulo A", 1, "ATIVA");
		inserirAula(modulo2, "Aula desativada", 2, "DESATIVADA");
		matricula = matriculaRepositorio.incluir(MatriculaCurso.nova(new UsuarioIdentificador("aluno1"), curso))
				.getIdentificador().orElseThrow();
		sincronizar();
	}

	// Os construtores de CursoJpa, ModuloJpa e AulaJpa pertencem a outros pacotes, por isso são inseridos por SQL.
	private CursoIdentificador inserirCurso(String titulo) {
		entityManager.createNativeQuery(
				"insert into CUR_CURSO (CUR_TITULO, CUR_DESCRICAO, CUR_SITUACAO, CUR_PROFESSOR) values (?, 'Descrição', 'PUBLICADO', 'professor1')")
				.setParameter(1, titulo).executeUpdate();
		return new CursoIdentificador(
				entityManager.createNativeQuery("select max(CUR_ID) from CUR_CURSO").getSingleResult().toString());
	}

	private Long inserirModulo(CursoIdentificador curso, String titulo, int posicao) {
		entityManager.createNativeQuery(
				"insert into MOD_MODULO (CUR_ID, MOD_TITULO, MOD_DESCRICAO, MOD_POSICAO) values (?, ?, 'Descrição', ?)")
				.setParameter(1, Long.valueOf(curso.toString())).setParameter(2, titulo).setParameter(3, posicao)
				.executeUpdate();
		return Long.valueOf(entityManager.createNativeQuery("select max(MOD_ID) from MOD_MODULO").getSingleResult().toString());
	}

	private AulaIdentificador inserirAula(Long modulo, String titulo, int posicao, String situacao) {
		entityManager.createNativeQuery(
				"insert into AUL_AULA (MOD_ID, AUL_TITULO, AUL_DESCRICAO, AUL_DURACAO_MINUTOS, AUL_CONTEUDO, AUL_POSICAO, AUL_SITUACAO) "
						+ "values (?, ?, 'Descrição', 10, 'https://exemplo.com/aula', ?, ?)")
				.setParameter(1, modulo).setParameter(2, titulo).setParameter(3, posicao).setParameter(4, situacao)
				.executeUpdate();
		return new AulaIdentificador(
				entityManager.createNativeQuery("select max(AUL_ID) from AUL_AULA").getSingleResult().toString());
	}

	private void sincronizar() {
		entityManager.flush();
		entityManager.clear();
	}

	private ProgressoAulaConsulta consultar(CursoIdentificador curso, ProgressoAulaOrdenacao ordenacao) {
		return new ProgressoAulaConsulta(Optional.of(ordenacao), Optional.empty(), Optional.empty(), Optional.empty(),
				Optional.ofNullable(curso));
	}

	@Test
	void listaAsAulasAtivasDoCursoMarcandoAsConcluidas() {
		repositorio.incluir(ProgressoAula.concluir(matricula, aula2, DATA));
		sincronizar();

		var resultado = repositorioAplicacao.pesquisar(consultar(curso, ProgressoAulaOrdenacao.POSICAO_MODULO));

		assertEquals(2, resultado.getTotal());
		var aulas = resultado.getProjecoes();
		assertEquals(List.of("Aula do módulo A", "Aula do módulo B"), aulas.stream().map(a -> a.getAulaTitulo()).toList());
		assertEquals(List.of("Módulo A", "Módulo B"), aulas.stream().map(a -> a.getModuloTitulo()).toList());
		assertEquals("Descrição", aulas.get(0).getAulaDescricao());
		assertEquals(10, aulas.get(0).getDuracaoMinutos());
		assertEquals("https://exemplo.com/aula", aulas.get(0).getConteudo());
		assertTrue(aulas.get(0).isConcluida());
		assertEquals(DATA, aulas.get(0).getDataConclusao().orElseThrow());
		assertFalse(aulas.get(1).isConcluida());
		assertTrue(aulas.get(1).getDataConclusao().isEmpty());
	}

	@Test
	void naoMostraOProgressoDeOutroAluno() {
		repositorio.incluir(ProgressoAula.concluir(matricula, aula1, DATA));
		var outraMatricula = matriculaRepositorio
				.incluir(MatriculaCurso.nova(new UsuarioIdentificador("aluno2"), curso)).getIdentificador().orElseThrow();
		sincronizar();

		usuario = "aluno2";
		var resultado = repositorioAplicacao.pesquisar(consultar(curso, ProgressoAulaOrdenacao.TITULO));

		assertEquals(2, resultado.getTotal());
		assertTrue(resultado.getProjecoes().stream().noneMatch(a -> a.isConcluida()));
		assertEquals(0, repositorio.contarConcluidas(outraMatricula));
	}

	@Test
	void ordenaPorTitulo() {
		var resultado = repositorioAplicacao.pesquisar(consultar(curso, ProgressoAulaOrdenacao.TITULO));

		assertEquals(List.of("Aula do módulo A", "Aula do módulo B"),
				resultado.getProjecoes().stream().map(a -> a.getAulaTitulo()).toList());
	}

	@Test
	void alunoSemMatriculaOuComMatriculaInativaNaoVeAsAulas() {
		usuario = "aluno3";
		assertThrows(IllegalStateException.class,
				() -> repositorioAplicacao.pesquisar(consultar(curso, ProgressoAulaOrdenacao.TITULO)));

		var inativa = matriculaRepositorioJpa.save(new MatriculaCursoJpa(null, Long.valueOf(curso.toString()), "aluno4",
				SituacaoMatricula.INATIVA.name(), 0));
		sincronizar();
		assertEquals("aluno4", inativa.getServidor());
		usuario = "aluno4";
		assertThrows(IllegalStateException.class,
				() -> repositorioAplicacao.pesquisar(consultar(curso, ProgressoAulaOrdenacao.TITULO)));
	}

	@Test
	void matriculaConcluidaMantemOAcessoAsAulas() {
		matriculaRepositorioJpa.save(new MatriculaCursoJpa(null, Long.valueOf(curso.toString()), "aluno5",
				SituacaoMatricula.CONCLUIDA.name(), 100));
		sincronizar();

		usuario = "aluno5";
		assertEquals(2, repositorioAplicacao.pesquisar(consultar(curso, ProgressoAulaOrdenacao.TITULO)).getTotal());
	}

	@Test
	void cursoEObrigatorioEPrecisaSerNumerico() {
		assertThrows(IllegalArgumentException.class,
				() -> repositorioAplicacao.pesquisar(consultar(null, ProgressoAulaOrdenacao.TITULO)));
		assertThrows(IllegalStateException.class,
				() -> repositorioAplicacao.pesquisar(consultar(new CursoIdentificador("abc"), ProgressoAulaOrdenacao.TITULO)));
	}
}
