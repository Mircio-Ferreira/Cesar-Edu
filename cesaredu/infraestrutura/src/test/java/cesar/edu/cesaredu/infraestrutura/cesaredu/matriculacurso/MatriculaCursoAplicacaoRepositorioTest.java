package cesar.edu.cesaredu.infraestrutura.cesaredu.matriculacurso;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso.MatriculaCursoConsulta;
import cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso.MatriculaCursoOrdenacao;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCurso;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.SituacaoMatricula;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import jakarta.persistence.EntityManager;

@DataJpaTest
class MatriculaCursoAplicacaoRepositorioTest {
	private static final UsuarioIdentificador ALUNO = new UsuarioIdentificador("aluno1");
	private static final UsuarioIdentificador OUTRO_ALUNO = new UsuarioIdentificador("aluno2");

	@Autowired
	private MatriculaCursoJpaRepositorio repositorioJpa;

	@Autowired
	private EntityManager entityManager;

	private MatriculaCursoRepositorio repositorio;
	private MatriculaCursoAplicacaoRepositorio repositorioAplicacao;
	private String usuario = "aluno1";

	@BeforeEach
	void configurar() {
		repositorio = new MatriculaCursoRepositorio(repositorioJpa);
		repositorioAplicacao = new MatriculaCursoAplicacaoRepositorio(repositorioJpa, new ISegurancaServico() {
			@Override
			public String getUsuario() {
				return usuario;
			}

			@Override
			public List<String> getAutorizacoes() {
				return List.of("SERVIDOR");
			}
		});
	}

	// O construtor de CursoJpa pertence ao pacote do curso, por isso o curso é inserido por SQL.
	private CursoIdentificador inserirCurso(String titulo) {
		entityManager.createNativeQuery(
				"insert into CUR_CURSO (CUR_TITULO, CUR_DESCRICAO, CUR_SITUACAO, CUR_PROFESSOR) values (?, 'Descrição', 'PUBLICADO', 'professor1')")
				.setParameter(1, titulo).executeUpdate();
		return new CursoIdentificador(
				entityManager.createNativeQuery("select max(CUR_ID) from CUR_CURSO").getSingleResult().toString());
	}

	private void inserirAulas(CursoIdentificador curso, int ativas, int desativadas) {
		entityManager.createNativeQuery(
				"insert into MOD_MODULO (CUR_ID, MOD_TITULO, MOD_DESCRICAO, MOD_POSICAO) values (?, 'Módulo', 'Descrição', 1)")
				.setParameter(1, Long.valueOf(curso.toString())).executeUpdate();
		var modulo = Long.valueOf(entityManager.createNativeQuery("select max(MOD_ID) from MOD_MODULO").getSingleResult().toString());
		for (var posicao = 1; posicao <= ativas + desativadas; posicao++) {
			entityManager.createNativeQuery(
					"insert into AUL_AULA (MOD_ID, AUL_TITULO, AUL_DESCRICAO, AUL_DURACAO_MINUTOS, AUL_CONTEUDO, AUL_POSICAO, AUL_SITUACAO) "
							+ "values (?, 'Aula', 'Descrição', 10, 'https://exemplo.com/aula', ?, ?)")
					.setParameter(1, modulo).setParameter(2, posicao)
					.setParameter(3, posicao <= ativas ? "ATIVA" : "DESATIVADA").executeUpdate();
		}
	}

	private void matricular(UsuarioIdentificador servidor, CursoIdentificador curso, int concluidas, int total) {
		var matricula = repositorio.incluir(MatriculaCurso.nova(servidor, curso));
		if (concluidas > 0) {
			repositorio.alterar(matricula.atualizarProgresso(concluidas, total));
		}
		entityManager.flush();
		entityManager.clear();
	}

	private static MatriculaCursoConsulta consultar(MatriculaCursoOrdenacao ordenacao, boolean descendente,
			Optional<Integer> pagina, Optional<Integer> tamanho, Optional<String> cursoTitulo) {
		return new MatriculaCursoConsulta(Optional.of(ordenacao), Optional.of(descendente), pagina, tamanho,
				cursoTitulo);
	}

	private static MatriculaCursoConsulta consultar(Optional<String> cursoTitulo) {
		return consultar(MatriculaCursoOrdenacao.CURSO_TITULO, false, Optional.empty(), Optional.empty(), cursoTitulo);
	}

	@Test
	void listaApenasAsMatriculasDoAlunoAutenticado() {
		var licitacoes = inserirCurso("Licitações");
		matricular(ALUNO, licitacoes, 1, 4);
		matricular(OUTRO_ALUNO, licitacoes, 0, 4);
		matricular(OUTRO_ALUNO, inserirCurso("Contratos"), 0, 4);

		var resultado = repositorioAplicacao.pesquisar(consultar(Optional.empty()));

		assertEquals(1, resultado.getTotal());
		var projecao = resultado.getProjecoes().get(0);
		assertEquals(licitacoes, projecao.getCurso());
		assertEquals("Licitações", projecao.getCursoTitulo());
		assertEquals(SituacaoMatricula.ATIVA, projecao.getSituacao());
		assertEquals(25, projecao.getPercentualConclusao());
		assertEquals("professor1", projecao.getProfessor());
		assertEquals(0, projecao.getTotalAulas());

		usuario = "aluno2";
		assertEquals(2, repositorioAplicacao.pesquisar(consultar(Optional.empty())).getTotal());
		usuario = "aluno3";
		assertEquals(0, repositorioAplicacao.pesquisar(consultar(Optional.empty())).getTotal());
	}

	@Test
	void totalDeAulasContaSomenteAsAulasAtivasDoCurso() {
		var curso = inserirCurso("Licitações");
		inserirAulas(curso, 3, 2);
		matricular(ALUNO, curso, 0, 4);

		var projecao = repositorioAplicacao.pesquisar(consultar(Optional.empty())).getProjecoes().get(0);

		assertEquals(3, projecao.getTotalAulas());
	}

	@Test
	void filtraPorTrechoDoTituloIgnorandoMaiusculasECaracteresCoringa() {
		matricular(ALUNO, inserirCurso("Licitações Públicas"), 0, 4);
		matricular(ALUNO, inserirCurso("Contratos"), 0, 4);
		matricular(ALUNO, inserirCurso("100% Prático"), 0, 4);

		assertEquals(List.of("Licitações Públicas"), repositorioAplicacao.pesquisar(consultar(Optional.of("PÚBLICAS")))
				.getProjecoes().stream().map(p -> p.getCursoTitulo()).toList());
		assertEquals(List.of("100% Prático"), repositorioAplicacao.pesquisar(consultar(Optional.of("%")))
				.getProjecoes().stream().map(p -> p.getCursoTitulo()).toList());
	}

	@Test
	void ordenaPorTituloEPorPercentual() {
		matricular(ALUNO, inserirCurso("B Curso"), 1, 4);
		matricular(ALUNO, inserirCurso("A Curso"), 3, 4);

		var porTitulo = repositorioAplicacao.pesquisar(
				consultar(MatriculaCursoOrdenacao.CURSO_TITULO, false, Optional.empty(), Optional.empty(), Optional.empty()));
		var porPercentualDecrescente = repositorioAplicacao.pesquisar(consultar(
				MatriculaCursoOrdenacao.PERCENTUAL_CONCLUSAO, true, Optional.empty(), Optional.empty(), Optional.empty()));

		assertEquals(List.of("A Curso", "B Curso"), porTitulo.getProjecoes().stream().map(p -> p.getCursoTitulo()).toList());
		assertEquals(List.of(75, 25),
				porPercentualDecrescente.getProjecoes().stream().map(p -> p.getPercentualConclusao()).toList());
	}

	@Test
	void paginaOsResultados() {
		matricular(ALUNO, inserirCurso("Curso 1"), 0, 4);
		matricular(ALUNO, inserirCurso("Curso 2"), 0, 4);
		matricular(ALUNO, inserirCurso("Curso 3"), 0, 4);

		var segundaPagina = repositorioAplicacao.pesquisar(consultar(MatriculaCursoOrdenacao.CURSO_TITULO, false,
				Optional.of(1), Optional.of(2), Optional.empty()));

		assertEquals(3, segundaPagina.getTotal());
		assertEquals(List.of("Curso 3"), segundaPagina.getProjecoes().stream().map(p -> p.getCursoTitulo()).toList());
	}
}
