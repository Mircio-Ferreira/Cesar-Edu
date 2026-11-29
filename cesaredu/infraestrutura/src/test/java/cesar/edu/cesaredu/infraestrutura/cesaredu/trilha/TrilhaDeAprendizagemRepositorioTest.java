package cesar.edu.cesaredu.infraestrutura.cesaredu.trilha;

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
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagem;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemServico;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.Usuario;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import cesar.edu.cesaredu.infraestrutura.cesaredu.usuario.UsuarioJpaRepositorio;
import cesar.edu.cesaredu.infraestrutura.cesaredu.usuario.UsuarioRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;

@DataJpaTest
class TrilhaDeAprendizagemRepositorioTest {
	@Autowired
	private TrilhaDeAprendizagemJpaRepositorio repositorioJpa;

	@Autowired
	private UsuarioJpaRepositorio usuarioRepositorioJpa;

	private TrilhaDeAprendizagemRepositorio repositorio;
	private UsuarioRepositorio usuarioRepositorio;
	private UsuarioIdentificador gestor;
	private UsuarioIdentificador outroGestor;

	@BeforeEach
	void configurar() {
		repositorio = new TrilhaDeAprendizagemRepositorio(repositorioJpa, usuarioRepositorioJpa);
		usuarioRepositorio = new UsuarioRepositorio(usuarioRepositorioJpa);
		gestor = incluirGestor("gestor1", "gestor1@exemplo.org");
		outroGestor = incluirGestor("gestor2", "gestor2@exemplo.org");
	}

	private UsuarioIdentificador incluirGestor(String cpf, String email) {
		return usuarioRepositorio
				.incluir(new Usuario(Optional.empty(), "Gestor", cpf, email, Autorizacao.GESTOR, true, "hash", false))
				.getIdentificador().orElseThrow();
	}

	@Test
	void incluiTrilhaEVerificaGestorResponsavel() {
		var incluida = repositorio.incluir(new TrilhaDeAprendizagem(Optional.empty(), "Trilha", gestor));
		var identificador = incluida.getIdentificador().orElseThrow();
		var buscada = repositorio.buscarPorIdentificador(identificador);

		assertEquals("Trilha", buscada.getNome());
		assertEquals(gestor, buscada.getGestor());
		assertTrue(repositorio.pertenceAoGestor(identificador, gestor));
		assertFalse(repositorio.pertenceAoGestor(identificador, outroGestor));
		assertFalse(repositorio.pertenceAoGestor(identificador, new UsuarioIdentificador("abc")));
	}

	@Test
	void identificadorInvalidoETratadoComoInexistente() {
		var invalido = new TrilhaDeAprendizagemIdentificador("abc");

		assertFalse(repositorio.existePorIdentificador(invalido));
		assertThrows(AgregadoInexistenteExcecao.class, () -> repositorio.buscarPorIdentificador(invalido));
		assertThrows(AgregadoInexistenteExcecao.class,
				() -> repositorio.buscarPorIdentificador(new TrilhaDeAprendizagemIdentificador("999")));
	}

	@Test
	void trilhaNaoPodeReferenciarGestorInexistente() {
		var trilha = new TrilhaDeAprendizagem(Optional.empty(), "Trilha",
				new UsuarioIdentificador("999"));

		assertThrows(DataIntegrityViolationException.class, () -> repositorio.incluir(trilha));
	}
}
