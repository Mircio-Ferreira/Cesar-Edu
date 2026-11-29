package cesar.edu.cesaredu.infraestrutura.cesaredu.matriculatrilha;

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

import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha.MatriculaTrilha;
import cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha.MatriculaTrilhaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagem;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.Usuario;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import cesar.edu.cesaredu.infraestrutura.cesaredu.trilha.TrilhaDeAprendizagemJpaRepositorio;
import cesar.edu.cesaredu.infraestrutura.cesaredu.trilha.TrilhaDeAprendizagemRepositorio;
import cesar.edu.cesaredu.infraestrutura.cesaredu.usuario.UsuarioJpaRepositorio;
import cesar.edu.cesaredu.infraestrutura.cesaredu.usuario.UsuarioRepositorio;
import jakarta.persistence.EntityManager;

@DataJpaTest
class MatriculaTrilhaRepositorioTest {
	@Autowired
	private MatriculaTrilhaJpaRepositorio repositorioJpa;

	@Autowired
	private UsuarioJpaRepositorio usuarioRepositorioJpa;

	@Autowired
	private TrilhaDeAprendizagemJpaRepositorio trilhaRepositorioJpa;

	@Autowired
	private EntityManager entityManager;

	private MatriculaTrilhaRepositorio repositorio;
	private UsuarioIdentificador servidor;
	private TrilhaDeAprendizagemIdentificador trilha;

	@BeforeEach
	void configurar() {
		repositorio = new MatriculaTrilhaRepositorio(repositorioJpa, usuarioRepositorioJpa, trilhaRepositorioJpa);
		var usuarios = new UsuarioRepositorio(usuarioRepositorioJpa);
		var trilhas = new TrilhaDeAprendizagemRepositorio(trilhaRepositorioJpa, usuarioRepositorioJpa);
		var gestor = usuarios.incluir(
				new Usuario(Optional.empty(), "Gestor", "11111111111", "gestor@exemplo.org", Autorizacao.GESTOR,
						true, "hash", false)).getIdentificador().orElseThrow();
		servidor = usuarios.incluir(new Usuario(Optional.empty(), "Servidor", "22222222222",
				"servidor@exemplo.org", Autorizacao.SERVIDOR, true, "hash", true)).getIdentificador()
				.orElseThrow();
		trilha = trilhas.incluir(new TrilhaDeAprendizagem(Optional.empty(), "Trilha", gestor)).getIdentificador()
				.orElseThrow();
	}

	@Test
	void incluiPesquisaAtivaEPreservaDesativacaoSemExcluirHistorico() {
		var incluida = repositorio.incluir(new MatriculaTrilha(Optional.empty(), servidor, trilha, true));
		var identificador = incluida.getIdentificador().orElseThrow();
		entityManager.flush();
		entityManager.clear();

		assertTrue(repositorio.existeAtivaPorServidorETrilha(servidor, trilha));
		repositorio.alterar(new MatriculaTrilha(Optional.of(identificador), servidor, trilha, false));
		entityManager.flush();
		entityManager.clear();

		assertFalse(repositorio.existeAtivaPorServidorETrilha(servidor, trilha));
		assertFalse(repositorio.buscarPorIdentificador(identificador).isAtiva());
		assertTrue(repositorio.existePorIdentificador(identificador));
		assertEquals(1L, entityManager.createNativeQuery("select count(*) from MTR_MATRICULA_TRILHA")
				.getSingleResult());
	}

	@Test
	void pesquisaAtivaRetornaFalsoParaIdentificadoresInvalidos() {
		assertFalse(repositorio.existeAtivaPorServidorETrilha(new UsuarioIdentificador("abc"), trilha));
		assertFalse(repositorio.existeAtivaPorServidorETrilha(servidor,
				new TrilhaDeAprendizagemIdentificador("abc")));
	}

	@Test
	void incluiComReferenciasInexistentesFalhaNoBanco() {
		var servidorInexistente = new UsuarioIdentificador("999");
		var trilhaInexistente = new TrilhaDeAprendizagemIdentificador("999");

		assertThrows(DataIntegrityViolationException.class, () -> repositorio.incluir(
				new MatriculaTrilha(Optional.empty(), servidorInexistente, trilhaInexistente, true)));
	}
}
