package cesar.edu.cesaredu.infraestrutura.cesaredu.logestudo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import cesar.edu.cesaredu.dominio.cesaredu.logestudo.LogEstudo;
import cesar.edu.cesaredu.dominio.cesaredu.logestudo.LogEstudoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import jakarta.persistence.EntityManager;

@DataJpaTest
class LogEstudoRepositorioTest {
	private static final UsuarioIdentificador ALUNO = new UsuarioIdentificador("aluno1");
	private static final UsuarioIdentificador OUTRO_ALUNO = new UsuarioIdentificador("aluno2");
	private static final LocalDate DIA_10 = LocalDate.of(2026, 3, 10);
	private static final LocalDate DIA_11 = LocalDate.of(2026, 3, 11);

	@Autowired
	private LogEstudoJpaRepositorio repositorioJpa;

	@Autowired
	private EntityManager entityManager;

	private LogEstudoRepositorio repositorio;

	@BeforeEach
	void preparar() {
		repositorio = new LogEstudoRepositorio(repositorioJpa);
	}

	private void sincronizar() {
		entityManager.flush();
		entityManager.clear();
	}

	@Test
	void incluiEBuscaPorIdentificador() {
		var incluido = repositorio.incluir(LogEstudo.registrar(ALUNO, DIA_10));
		sincronizar();

		var identificador = incluido.getIdentificador().orElseThrow();
		assertTrue(repositorio.existePorIdentificador(identificador));
		var buscado = repositorio.buscarPorIdentificador(identificador);
		assertEquals(ALUNO, buscado.getServidor());
		assertEquals(DIA_10, buscado.getData());
	}

	@Test
	void identificadorInexistenteOuNaoNumerico() {
		var inexistente = new LogEstudoIdentificador("999999");
		var naoNumerico = new LogEstudoIdentificador("abc");

		assertFalse(repositorio.existePorIdentificador(inexistente));
		assertFalse(repositorio.existePorIdentificador(naoNumerico));
		assertThrows(AgregadoInexistenteExcecao.class, () -> repositorio.buscarPorIdentificador(inexistente));
		assertThrows(AgregadoInexistenteExcecao.class, () -> repositorio.buscarPorIdentificador(naoNumerico));
	}

	@Test
	void existePorServidorEData() {
		repositorio.incluir(LogEstudo.registrar(ALUNO, DIA_10));
		sincronizar();

		assertTrue(repositorio.existePorServidorEData(ALUNO, DIA_10));
		assertFalse(repositorio.existePorServidorEData(ALUNO, DIA_11));
		assertFalse(repositorio.existePorServidorEData(OUTRO_ALUNO, DIA_10));
	}

	@Test
	void listaAsDatasDoServidorEmOrdemCrescente() {
		repositorio.incluir(LogEstudo.registrar(ALUNO, DIA_11));
		repositorio.incluir(LogEstudo.registrar(ALUNO, DIA_10));
		repositorio.incluir(LogEstudo.registrar(OUTRO_ALUNO, DIA_10));
		sincronizar();

		assertEquals(List.of(DIA_10, DIA_11), repositorio.listarDatas(ALUNO));
		assertEquals(List.of(DIA_10), repositorio.listarDatas(OUTRO_ALUNO));
		assertEquals(List.of(), repositorio.listarDatas(new UsuarioIdentificador("aluno3")));
	}

	@Test
	void umServidorNaoTemDoisLogsNoMesmoDia() {
		repositorio.incluir(LogEstudo.registrar(ALUNO, DIA_10));
		sincronizar();

		assertThrows(DataIntegrityViolationException.class, () -> {
			repositorio.incluir(LogEstudo.registrar(ALUNO, DIA_10));
			sincronizar();
		});
	}

	@Test
	void servidoresDiferentesPodemTerLogNoMesmoDia() {
		repositorio.incluir(LogEstudo.registrar(ALUNO, DIA_10));
		repositorio.incluir(LogEstudo.registrar(OUTRO_ALUNO, DIA_10));
		sincronizar();

		assertTrue(repositorio.existePorServidorEData(ALUNO, DIA_10));
		assertTrue(repositorio.existePorServidorEData(OUTRO_ALUNO, DIA_10));
	}
}
