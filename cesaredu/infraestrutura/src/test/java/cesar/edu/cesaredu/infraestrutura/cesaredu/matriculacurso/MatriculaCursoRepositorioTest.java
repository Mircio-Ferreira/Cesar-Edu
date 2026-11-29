package cesar.edu.cesaredu.infraestrutura.cesaredu.matriculacurso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCurso;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.SituacaoMatricula;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import jakarta.persistence.EntityManager;

@DataJpaTest
class MatriculaCursoRepositorioTest {
	private static final UsuarioIdentificador ALUNO = new UsuarioIdentificador("aluno1");
	private static final UsuarioIdentificador OUTRO_ALUNO = new UsuarioIdentificador("aluno2");

	@Autowired
	private MatriculaCursoJpaRepositorio repositorioJpa;

	@Autowired
	private EntityManager entityManager;

	private MatriculaCursoRepositorio repositorio;
	private CursoIdentificador curso;

	@BeforeEach
	void preparar() {
		repositorio = new MatriculaCursoRepositorio(repositorioJpa);
		curso = inserirCurso("Licitações");
	}

	// O construtor de CursoJpa pertence ao pacote do curso, por isso o curso é inserido por SQL.
	private CursoIdentificador inserirCurso(String titulo) {
		entityManager.createNativeQuery(
				"insert into CUR_CURSO (CUR_TITULO, CUR_DESCRICAO, CUR_SITUACAO, CUR_PROFESSOR) values (?, 'Descrição', 'PUBLICADO', 'professor1')")
				.setParameter(1, titulo).executeUpdate();
		return new CursoIdentificador(
				entityManager.createNativeQuery("select max(CUR_ID) from CUR_CURSO").getSingleResult().toString());
	}

	private void sincronizar() {
		entityManager.flush();
		entityManager.clear();
	}

	@Test
	void incluiEBuscaPorIdentificador() {
		var incluida = repositorio.incluir(MatriculaCurso.nova(ALUNO, curso));
		sincronizar();

		var identificador = incluida.getIdentificador().orElseThrow();
		assertTrue(repositorio.existePorIdentificador(identificador));
		var buscada = repositorio.buscarPorIdentificador(identificador);
		assertEquals(ALUNO, buscada.getServidor());
		assertEquals(curso, buscada.getCurso());
		assertEquals(SituacaoMatricula.ATIVA, buscada.getSituacao());
		assertEquals(0, buscada.getPercentualConclusao());
	}

	@Test
	void alteraSituacaoEPercentual() {
		var incluida = repositorio.incluir(MatriculaCurso.nova(ALUNO, curso));
		sincronizar();

		repositorio.alterar(incluida.atualizarProgresso(4, 4));
		sincronizar();

		var buscada = repositorio.buscarPorIdentificador(incluida.getIdentificador().orElseThrow());
		assertEquals(100, buscada.getPercentualConclusao());
		assertEquals(SituacaoMatricula.CONCLUIDA, buscada.getSituacao());
	}

	@Test
	void identificadorInexistenteOuNaoNumerico() {
		var inexistente = new MatriculaCursoIdentificador("999999");
		var naoNumerico = new MatriculaCursoIdentificador("abc");

		assertFalse(repositorio.existePorIdentificador(inexistente));
		assertFalse(repositorio.existePorIdentificador(naoNumerico));
		assertThrows(AgregadoInexistenteExcecao.class, () -> repositorio.buscarPorIdentificador(inexistente));
		assertThrows(AgregadoInexistenteExcecao.class, () -> repositorio.buscarPorIdentificador(naoNumerico));
	}

	@Test
	void consultaPorServidorECurso() {
		var incluida = repositorio.incluir(MatriculaCurso.nova(ALUNO, curso));
		sincronizar();

		assertTrue(repositorio.existePorServidorECurso(ALUNO, curso));
		assertEquals(incluida.getIdentificador(), repositorio.buscarPorServidorECurso(ALUNO, curso).getIdentificador());
		assertFalse(repositorio.existePorServidorECurso(OUTRO_ALUNO, curso));
		assertFalse(repositorio.existePorServidorECurso(ALUNO, inserirCurso("Contratos")));
		assertFalse(repositorio.existePorServidorECurso(ALUNO, new CursoIdentificador("abc")));
	}

	@Test
	void buscaPorServidorECursoSemMatriculaLancaExcecao() {
		assertThrows(AgregadoInexistenteExcecao.class, () -> repositorio.buscarPorServidorECurso(ALUNO, curso));
		assertThrows(AgregadoInexistenteExcecao.class,
				() -> repositorio.buscarPorServidorECurso(ALUNO, new CursoIdentificador("abc")));
	}

	@Test
	void umServidorNaoTemDuasMatriculasNoMesmoCurso() {
		repositorio.incluir(MatriculaCurso.nova(ALUNO, curso));
		sincronizar();

		assertThrows(DataIntegrityViolationException.class, () -> {
			repositorio.incluir(MatriculaCurso.nova(ALUNO, curso));
			sincronizar();
		});
	}

	@Test
	void servidoresDiferentesEMesmoServidorEmCursosDiferentesPodemSeMatricular() {
		repositorio.incluir(MatriculaCurso.nova(ALUNO, curso));
		repositorio.incluir(MatriculaCurso.nova(OUTRO_ALUNO, curso));
		repositorio.incluir(MatriculaCurso.nova(ALUNO, inserirCurso("Contratos")));
		sincronizar();

		assertTrue(repositorio.existePorServidorECurso(ALUNO, curso));
		assertTrue(repositorio.existePorServidorECurso(OUTRO_ALUNO, curso));
	}

	/** Os testes de outras funcionalidades inserem matrículas por SQL, sem conhecer o percentual. */
	@Test
	void matriculaInseridaSemPercentualComecaEmZero() {
		entityManager.createNativeQuery(
				"insert into MTC_MATRICULA_CURSO (CUR_ID, MTC_SERVIDOR, MTC_SITUACAO) values (?, 'servidor1', 'ATIVA')")
				.setParameter(1, Long.valueOf(curso.toString())).executeUpdate();
		var identificador = new MatriculaCursoIdentificador(entityManager
				.createNativeQuery("select max(MTC_ID) from MTC_MATRICULA_CURSO").getSingleResult().toString());
		sincronizar();

		assertEquals(0, repositorio.buscarPorIdentificador(identificador).getPercentualConclusao());
	}

	@Test
	void excluiMatricula() {
		var identificador = repositorio.incluir(MatriculaCurso.nova(ALUNO, curso)).getIdentificador().orElseThrow();
		sincronizar();

		repositorio.excluir(identificador);
		sincronizar();

		assertFalse(repositorio.existePorIdentificador(identificador));
		assertEquals(Optional.empty(), repositorioJpa.findByCursoAndServidor(Long.valueOf(curso.toString()), "aluno1"));
	}
}
