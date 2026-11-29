package cesar.edu.cesaredu.infraestrutura.cesaredu.tentativaprova;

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
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.prova.Alternativa;
import cesar.edu.cesaredu.dominio.cesaredu.prova.Prova;
import cesar.edu.cesaredu.dominio.cesaredu.prova.Questao;
import cesar.edu.cesaredu.dominio.cesaredu.tentativaprova.TentativaProva;
import cesar.edu.cesaredu.dominio.cesaredu.tentativaprova.TentativaProvaIdentificador;
import cesar.edu.cesaredu.infraestrutura.cesaredu.curso.CursoJpaRepositorio;
import cesar.edu.cesaredu.infraestrutura.cesaredu.prova.ProvaJpaRepositorio;
import cesar.edu.cesaredu.infraestrutura.cesaredu.prova.ProvaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import jakarta.persistence.EntityManager;

@DataJpaTest
class TentativaProvaRepositorioTest {
	@Autowired
	private TentativaProvaJpaRepositorio repositorioJpa;

	@Autowired
	private MatriculaReferenciaJpaRepositorio matriculaRepositorioJpa;

	@Autowired
	private ProvaJpaRepositorio provaRepositorioJpa;

	@Autowired
	private CursoJpaRepositorio cursoRepositorioJpa;

	@Autowired
	private EntityManager entityManager;

	private TentativaProvaRepositorio repositorio;
	private ProvaRepositorio provaRepositorio;
	private Prova prova;
	private MatriculaCursoIdentificador matricula;

	@BeforeEach
	void configurar() {
		repositorio = new TentativaProvaRepositorio(repositorioJpa, provaRepositorioJpa, matriculaRepositorioJpa);
		provaRepositorio = new ProvaRepositorio(provaRepositorioJpa, cursoRepositorioJpa);

		var curso = inserirCurso();
		matricula = inserirMatricula(curso);
		prova = provaRepositorio.incluir(new Prova(Optional.empty(), curso, 60, List.of(new Questao("Pergunta?",
				List.of(new Alternativa("Sim", true), new Alternativa("Não", false))))));
		sincronizar();
	}

	// O construtor de CursoJpa pertence ao pacote do curso, por isso o curso e a matrícula são inseridos por SQL.
	private CursoIdentificador inserirCurso() {
		entityManager.createNativeQuery(
				"insert into CUR_CURSO (CUR_TITULO, CUR_DESCRICAO, CUR_SITUACAO, CUR_PROFESSOR) values ('Curso', 'Descrição', 'PUBLICADO', 'professor1')")
				.executeUpdate();
		return new CursoIdentificador(
				entityManager.createNativeQuery("select max(CUR_ID) from CUR_CURSO").getSingleResult().toString());
	}

	private MatriculaCursoIdentificador inserirMatricula(CursoIdentificador curso) {
		entityManager.createNativeQuery(
				"insert into MTC_MATRICULA_CURSO (CUR_ID, MTC_SERVIDOR, MTC_SITUACAO) values (?, 'servidor1', 'ATIVA')")
				.setParameter(1, Long.valueOf(curso.toString())).executeUpdate();
		return new MatriculaCursoIdentificador(entityManager
				.createNativeQuery("select max(MTC_ID) from MTC_MATRICULA_CURSO").getSingleResult().toString());
	}

	private void sincronizar() {
		entityManager.flush();
		entityManager.clear();
	}

	@Test
	void incluiGerandoIdentificadorEPreservandoOsDados() {
		var incluida = repositorio.incluir(TentativaProva.registrar(prova, matricula, 1, 65));
		sincronizar();

		var buscada = repositorio.buscarPorIdentificador(incluida.getIdentificador().orElseThrow());

		assertEquals(prova.getIdentificador().orElseThrow(), buscada.getProva());
		assertEquals(matricula, buscada.getMatricula());
		assertEquals(1, buscada.getNumero());
		assertEquals(65, buscada.getNota());
		assertEquals(60, buscada.getNotaCorteAplicada());
		assertTrue(buscada.isAprovada());
	}

	@Test
	void buscaPorIdentificadorInexistenteLancaExcecao() {
		assertThrows(AgregadoInexistenteExcecao.class,
				() -> repositorio.buscarPorIdentificador(new TentativaProvaIdentificador("999")));
		assertThrows(AgregadoInexistenteExcecao.class,
				() -> repositorio.buscarPorIdentificador(new TentativaProvaIdentificador("abc")));
	}

	@Test
	void existePorIdentificadorNaoLancaExcecaoParaIdentificadorQueNaoELong() {
		var incluida = repositorio.incluir(TentativaProva.registrar(prova, matricula, 1, 65));

		assertTrue(repositorio.existePorIdentificador(incluida.getIdentificador().orElseThrow()));
		assertFalse(repositorio.existePorIdentificador(new TentativaProvaIdentificador("abc")));
		assertFalse(repositorio.existePorIdentificador(new TentativaProvaIdentificador("999")));
	}

	@Test
	void excluiATentativa() {
		var identificador = repositorio.incluir(TentativaProva.registrar(prova, matricula, 1, 65)).getIdentificador()
				.orElseThrow();
		sincronizar();

		repositorio.excluir(identificador);
		sincronizar();

		assertFalse(repositorio.existePorIdentificador(identificador));
	}

	@Test
	void obancoImpedeNumeroRepetidoParaAMesmaProvaEMatricula() {
		repositorio.incluir(TentativaProva.registrar(prova, matricula, 1, 65));
		sincronizar();

		assertThrows(DataIntegrityViolationException.class,
				() -> repositorio.incluir(TentativaProva.registrar(prova, matricula, 1, 70)));
	}

	@Test
	void alterarANotaDeCorteDaProvaNaoMudaANotaDeCorteAplicadaDasTentativasAnteriores() {
		var identificador = repositorio.incluir(TentativaProva.registrar(prova, matricula, 1, 65)).getIdentificador()
				.orElseThrow();
		sincronizar();

		provaRepositorio.alterar(new Prova(prova.getIdentificador(), prova.getCurso(), 80, prova.getQuestoes()));
		sincronizar();

		var anterior = repositorio.buscarPorIdentificador(identificador);
		assertEquals(60, anterior.getNotaCorteAplicada());
		assertTrue(anterior.isAprovada());

		var nova = TentativaProva.registrar(provaRepositorio.buscarPorIdentificador(prova.getIdentificador().orElseThrow()),
				matricula, 2, 70);
		assertEquals(80, nova.getNotaCorteAplicada());
		assertFalse(nova.isAprovada());
	}
}
