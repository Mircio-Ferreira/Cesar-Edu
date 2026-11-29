package cesar.edu.cesaredu.infraestrutura.cesaredu.usuario;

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
import cesar.edu.cesaredu.dominio.cesaredu.usuario.Usuario;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;

@DataJpaTest
class UsuarioRepositorioTest {
	@Autowired
	private UsuarioJpaRepositorio repositorioJpa;

	private UsuarioRepositorio repositorio;

	@BeforeEach
	void configurar() {
		repositorio = new UsuarioRepositorio(repositorioJpa);
	}

	private Usuario novoUsuario(String cpf, String email) {
		return new Usuario(Optional.empty(), "Servidor de Teste", cpf, email, Autorizacao.SERVIDOR, true,
				"$2a$encoded-credential", true);
	}

	@Test
	void incluiEBuscaPreservandoPerfilCredencialEPrimeiroAcesso() {
		var incluida = repositorio.incluir(novoUsuario("123.456.789-01", " SERVIDOR@EXEMPLO.ORG "));
		var identificador = incluida.getIdentificador().orElseThrow();
		var buscada = repositorio.buscarPorIdentificador(identificador);

		assertEquals("12345678901", buscada.getCpf());
		assertEquals("servidor@exemplo.org", buscada.getEmailContato());
		assertEquals(Autorizacao.SERVIDOR, buscada.getPerfil());
		assertEquals("$2a$encoded-credential", buscada.credencialCodificada());
		assertTrue(buscada.isAtivo());
		assertTrue(buscada.isAlteracaoCredencialPendente());
		assertEquals(identificador, repositorio.buscarPorEmailContato(" SERVIDOR@EXEMPLO.ORG ").orElseThrow()
				.getIdentificador().orElseThrow());
	}

	@Test
	void pesquisaCpfEEmailIgnorandoOIdentificadorInformado() {
		var incluida = repositorio.incluir(novoUsuario("12345678901", "servidor@exemplo.org"));
		var identificador = incluida.getIdentificador().orElseThrow();

		assertTrue(repositorio.existePorCpf("12345678901", Optional.empty()));
		assertTrue(repositorio.existePorEmail("servidor@exemplo.org", Optional.empty()));
		assertFalse(repositorio.existePorCpf("12345678901", Optional.of(identificador)));
		assertFalse(repositorio.existePorEmail("servidor@exemplo.org", Optional.of(identificador)));
	}

	@Test
	void bancoImpedeCpfOuEmailDuplicadosEntrePerfis() {
		repositorio.incluir(novoUsuario("12345678901", "servidor@exemplo.org"));

		assertThrows(DataIntegrityViolationException.class,
				() -> repositorio.incluir(new Usuario(Optional.empty(), "Professor", "12345678901",
						"professor@exemplo.org", Autorizacao.PROFESSOR, true, "hash", true)));
		assertThrows(DataIntegrityViolationException.class,
				() -> repositorio.incluir(new Usuario(Optional.empty(), "Professor", "10987654321",
						"servidor@exemplo.org", Autorizacao.PROFESSOR, true, "hash", true)));
	}

	@Test
	void identificadorInvalidoETratadoComoInexistente() {
		assertFalse(repositorio.existePorIdentificador(new UsuarioIdentificador("abc")));
		assertThrows(AgregadoInexistenteExcecao.class,
				() -> repositorio.buscarPorIdentificador(new UsuarioIdentificador("abc")));
	}
}
