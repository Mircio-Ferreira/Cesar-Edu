package cesar.edu.cesaredu.infraestrutura.cesaredu.avaliacaocurso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import cesar.edu.cesaredu.dominio.cesaredu.avaliacaocurso.AvaliacaoCurso;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCurso;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.resumoavaliacaocurso.ResumoAvaliacaoCurso;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import cesar.edu.cesaredu.infraestrutura.cesaredu.matriculacurso.MatriculaCursoJpaRepositorio;
import cesar.edu.cesaredu.infraestrutura.cesaredu.matriculacurso.MatriculaCursoRepositorio;
import cesar.edu.cesaredu.infraestrutura.cesaredu.resumoavaliacaocurso.ResumoAvaliacaoCursoJpaRepositorio;
import cesar.edu.cesaredu.infraestrutura.cesaredu.resumoavaliacaocurso.ResumoAvaliacaoCursoRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import jakarta.persistence.EntityManager;

@DataJpaTest
class AvaliacaoCursoRepositorioTest {
	@Autowired
	private AvaliacaoCursoJpaRepositorio avaliacaoJpa;
	@Autowired
	private ResumoAvaliacaoCursoJpaRepositorio resumoJpa;
	@Autowired
	private MatriculaCursoJpaRepositorio matriculaJpa;
	@Autowired
	private EntityManager entityManager;

	private AvaliacaoCursoRepositorio repositorio;
	private ResumoAvaliacaoCursoRepositorio resumoRepositorio;
	private MatriculaCursoRepositorio matriculaRepositorio;
	private CursoIdentificador curso;
	private MatriculaCursoIdentificador matricula1;
	private MatriculaCursoIdentificador matricula2;

	@BeforeEach
	void configurar() {
		repositorio = new AvaliacaoCursoRepositorio(avaliacaoJpa);
		resumoRepositorio = new ResumoAvaliacaoCursoRepositorio(resumoJpa);
		matriculaRepositorio = new MatriculaCursoRepositorio(matriculaJpa);
		curso = inserirCurso("Licitações");
		matricula1 = matricular("aluno1", curso);
		matricula2 = matricular("aluno2", curso);
		sincronizar();
	}

	// O construtor de CursoJpa pertence a outro pacote, por isso o curso é inserido por SQL.
	private CursoIdentificador inserirCurso(String titulo) {
		entityManager.createNativeQuery(
				"insert into CUR_CURSO (CUR_TITULO, CUR_DESCRICAO, CUR_SITUACAO, CUR_PROFESSOR) values (?, 'Descrição', 'PUBLICADO', 'professor1')")
				.setParameter(1, titulo).executeUpdate();
		return new CursoIdentificador(
				entityManager.createNativeQuery("select max(CUR_ID) from CUR_CURSO").getSingleResult().toString());
	}

	private MatriculaCursoIdentificador matricular(String servidor, CursoIdentificador curso) {
		return matriculaRepositorio.incluir(MatriculaCurso.nova(new UsuarioIdentificador(servidor), curso))
				.getIdentificador().orElseThrow();
	}

	private void sincronizar() {
		entityManager.flush();
		entityManager.clear();
	}

	@Test
	void guardaEBuscaAAvaliacaoPorMatricula() {
		assertFalse(repositorio.existePorMatricula(matricula1));

		repositorio.incluir(AvaliacaoCurso.nova(matricula1, 4, "Conteúdo claro"));
		sincronizar();

		assertTrue(repositorio.existePorMatricula(matricula1));
		assertFalse(repositorio.existePorMatricula(matricula2));
		var avaliacao = repositorio.buscarPorMatricula(matricula1);
		assertEquals(4, avaliacao.getNota());
		assertEquals(Optional.of("Conteúdo claro"), avaliacao.getComentario());
	}

	@Test
	void comentarioEmBrancoNaoEGuardado() {
		repositorio.incluir(AvaliacaoCurso.nova(matricula1, 3, "   "));
		sincronizar();

		assertTrue(repositorio.buscarPorMatricula(matricula1).getComentario().isEmpty());
	}

	@Test
	void alterarMantemUmaUnicaAvaliacaoDaMatricula() {
		var incluida = repositorio.incluir(AvaliacaoCurso.nova(matricula1, 3, "Regular"));
		sincronizar();

		repositorio.alterar(incluida.reavaliar(5, "Melhorou muito"));
		sincronizar();

		assertEquals(1, avaliacaoJpa.count());
		var avaliacao = repositorio.buscarPorMatricula(matricula1);
		assertEquals(5, avaliacao.getNota());
		assertEquals(Optional.of("Melhorou muito"), avaliacao.getComentario());
	}

	@Test
	void somaEContaAsAvaliacoesApenasDoCurso() {
		var outroCurso = inserirCurso("Contratos");
		var matriculaOutroCurso = matricular("aluno1", outroCurso);
		repositorio.incluir(AvaliacaoCurso.nova(matricula1, 5, "Ótimo"));
		repositorio.incluir(AvaliacaoCurso.nova(matricula2, 2, "Fraco"));
		repositorio.incluir(AvaliacaoCurso.nova(matriculaOutroCurso, 1, "Ruim"));
		sincronizar();

		assertEquals(7, repositorio.somarNotasDoCurso(curso));
		assertEquals(2, repositorio.contarDoCurso(curso));
		assertEquals(1, repositorio.somarNotasDoCurso(outroCurso));
		assertEquals(1, repositorio.contarDoCurso(outroCurso));
	}

	@Test
	void cursoSemAvaliacoesTemSomaEContagemZero() {
		assertEquals(0, repositorio.somarNotasDoCurso(curso));
		assertEquals(0, repositorio.contarDoCurso(curso));
		assertEquals(0, repositorio.contarDoCurso(new CursoIdentificador("abc")));
	}

	@Test
	void buscarMatriculaSemAvaliacaoFalha() {
		assertThrows(AgregadoInexistenteExcecao.class, () -> repositorio.buscarPorMatricula(matricula1));
		assertThrows(AgregadoInexistenteExcecao.class,
				() -> repositorio.buscarPorMatricula(new MatriculaCursoIdentificador("abc")));
	}

	@Test
	void guardaEAlteraOResumoDoCurso() {
		assertFalse(resumoRepositorio.existePorCurso(curso));

		var incluido = resumoRepositorio.incluir(ResumoAvaliacaoCurso.calcular(Optional.empty(), curso, 7, 2));
		sincronizar();

		assertTrue(resumoRepositorio.existePorCurso(curso));
		var resumo = resumoRepositorio.buscarPorCurso(curso);
		assertEquals(3.5, resumo.getMedia());
		assertEquals(2, resumo.getTotal());

		resumoRepositorio.alterar(ResumoAvaliacaoCurso.calcular(incluido.getIdentificador(), curso, 12, 3));
		sincronizar();

		assertEquals(1, resumoJpa.count());
		assertEquals(4.0, resumoRepositorio.buscarPorCurso(curso).getMedia());
		assertEquals(3, resumoRepositorio.buscarPorCurso(curso).getTotal());
	}

	@Test
	void cursoSemResumoNaoTemResumo() {
		assertThrows(AgregadoInexistenteExcecao.class, () -> resumoRepositorio.buscarPorCurso(curso));
		assertFalse(resumoRepositorio.existePorCurso(new CursoIdentificador("abc")));
	}
}
