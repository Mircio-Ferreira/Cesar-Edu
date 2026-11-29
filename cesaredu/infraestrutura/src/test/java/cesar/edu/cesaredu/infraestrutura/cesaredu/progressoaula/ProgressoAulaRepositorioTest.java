package cesar.edu.cesaredu.infraestrutura.cesaredu.progressoaula;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCurso;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.ProgressoAula;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.ProgressoAulaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import cesar.edu.cesaredu.infraestrutura.cesaredu.matriculacurso.MatriculaCursoJpaRepositorio;
import cesar.edu.cesaredu.infraestrutura.cesaredu.matriculacurso.MatriculaCursoRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import jakarta.persistence.EntityManager;

@DataJpaTest
class ProgressoAulaRepositorioTest {
	private static final LocalDate DATA = LocalDate.of(2026, 3, 10);

	@Autowired
	private ProgressoAulaJpaRepositorio repositorioJpa;

	@Autowired
	private MatriculaCursoJpaRepositorio matriculaRepositorioJpa;

	@Autowired
	private EntityManager entityManager;

	private ProgressoAulaRepositorio repositorio;
	private CursoIdentificador curso;
	private AulaIdentificador aula1;
	private AulaIdentificador aula2;
	private AulaIdentificador aulaDesativada;
	private MatriculaCursoIdentificador matricula;

	@BeforeEach
	void preparar() {
		repositorio = new ProgressoAulaRepositorio(repositorioJpa);
		curso = inserirCurso("Licitações");
		var modulo = inserirModulo(curso, 1);
		aula1 = inserirAula(modulo, 1, "ATIVA");
		aula2 = inserirAula(modulo, 2, "ATIVA");
		aulaDesativada = inserirAula(modulo, 3, "DESATIVADA");
		matricula = new MatriculaCursoRepositorio(matriculaRepositorioJpa)
				.incluir(MatriculaCurso.nova(new UsuarioIdentificador("aluno1"), curso)).getIdentificador().orElseThrow();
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

	private Long inserirModulo(CursoIdentificador curso, int posicao) {
		entityManager.createNativeQuery(
				"insert into MOD_MODULO (CUR_ID, MOD_TITULO, MOD_DESCRICAO, MOD_POSICAO) values (?, 'Módulo', 'Descrição', ?)")
				.setParameter(1, Long.valueOf(curso.toString())).setParameter(2, posicao).executeUpdate();
		return Long.valueOf(entityManager.createNativeQuery("select max(MOD_ID) from MOD_MODULO").getSingleResult().toString());
	}

	private AulaIdentificador inserirAula(Long modulo, int posicao, String situacao) {
		entityManager.createNativeQuery(
				"insert into AUL_AULA (MOD_ID, AUL_TITULO, AUL_DESCRICAO, AUL_DURACAO_MINUTOS, AUL_CONTEUDO, AUL_POSICAO, AUL_SITUACAO) "
						+ "values (?, 'Aula', 'Descrição', 10, 'https://exemplo.com/aula', ?, ?)")
				.setParameter(1, modulo).setParameter(2, posicao).setParameter(3, situacao).executeUpdate();
		return new AulaIdentificador(
				entityManager.createNativeQuery("select max(AUL_ID) from AUL_AULA").getSingleResult().toString());
	}

	private void sincronizar() {
		entityManager.flush();
		entityManager.clear();
	}

	@Test
	void incluiEBuscaPorIdentificador() {
		var incluido = repositorio.incluir(ProgressoAula.concluir(matricula, aula1, DATA));
		sincronizar();

		var identificador = incluido.getIdentificador().orElseThrow();
		assertTrue(repositorio.existePorIdentificador(identificador));
		var buscado = repositorio.buscarPorIdentificador(identificador);
		assertEquals(matricula, buscado.getMatricula());
		assertEquals(aula1, buscado.getAula());
		assertTrue(buscado.isConcluida());
		assertEquals(DATA, buscado.getDataConclusao().orElseThrow());
	}

	@Test
	void identificadorInexistenteOuNaoNumerico() {
		var inexistente = new ProgressoAulaIdentificador("999999");
		var naoNumerico = new ProgressoAulaIdentificador("abc");

		assertFalse(repositorio.existePorIdentificador(inexistente));
		assertFalse(repositorio.existePorIdentificador(naoNumerico));
		assertThrows(AgregadoInexistenteExcecao.class, () -> repositorio.buscarPorIdentificador(inexistente));
		assertThrows(AgregadoInexistenteExcecao.class, () -> repositorio.buscarPorIdentificador(naoNumerico));
	}

	@Test
	void existeConcluidaConsideraMatriculaEAula() {
		repositorio.incluir(ProgressoAula.concluir(matricula, aula1, DATA));
		sincronizar();

		assertTrue(repositorio.existeConcluida(matricula, aula1));
		assertFalse(repositorio.existeConcluida(matricula, aula2));
		assertFalse(repositorio.existeConcluida(new MatriculaCursoIdentificador("999999"), aula1));
		assertFalse(repositorio.existeConcluida(new MatriculaCursoIdentificador("abc"), aula1));
		assertFalse(repositorio.existeConcluida(matricula, new AulaIdentificador("abc")));
	}

	@Test
	void contaAsAulasConcluidasDaMatricula() {
		assertEquals(0, repositorio.contarConcluidas(matricula));

		repositorio.incluir(ProgressoAula.concluir(matricula, aula1, DATA));
		repositorio.incluir(ProgressoAula.concluir(matricula, aula2, DATA));
		sincronizar();

		assertEquals(2, repositorio.contarConcluidas(matricula));
		assertEquals(0, repositorio.contarConcluidas(new MatriculaCursoIdentificador("999999")));
		assertEquals(0, repositorio.contarConcluidas(new MatriculaCursoIdentificador("abc")));
	}

	@Test
	void contaSomenteAsAulasAtivasDoCurso() {
		assertEquals(2, repositorio.contarAulasDoCurso(curso));
		assertEquals(0, repositorio.contarAulasDoCurso(inserirCurso("Contratos")));
		assertEquals(0, repositorio.contarAulasDoCurso(new CursoIdentificador("abc")));
	}

	@Test
	void aulaPertenceAoCursoSomenteSeAtivaENoCurso() {
		var outroCurso = inserirCurso("Contratos");

		assertTrue(repositorio.aulaPertenceAoCurso(aula1, curso));
		assertFalse(repositorio.aulaPertenceAoCurso(aulaDesativada, curso));
		assertFalse(repositorio.aulaPertenceAoCurso(aula1, outroCurso));
		assertFalse(repositorio.aulaPertenceAoCurso(new AulaIdentificador("999999"), curso));
		assertFalse(repositorio.aulaPertenceAoCurso(new AulaIdentificador("abc"), curso));
		assertFalse(repositorio.aulaPertenceAoCurso(aula1, new CursoIdentificador("abc")));
	}

	@Test
	void umaAulaNaoTemDoisProgressosNaMesmaMatricula() {
		repositorio.incluir(ProgressoAula.concluir(matricula, aula1, DATA));
		sincronizar();

		assertThrows(DataIntegrityViolationException.class, () -> {
			repositorio.incluir(ProgressoAula.concluir(matricula, aula1, DATA));
			sincronizar();
		});
	}
}
