package cesar.edu.cesaredu.infraestrutura.cesaredu.professor;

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
import cesar.edu.cesaredu.dominio.cesaredu.professor.Professor;
import cesar.edu.cesaredu.dominio.cesaredu.professor.ProfessorIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.professor.ProfessorServico;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagem;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.Usuario;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import cesar.edu.cesaredu.infraestrutura.cesaredu.trilha.TrilhaDeAprendizagemJpaRepositorio;
import cesar.edu.cesaredu.infraestrutura.cesaredu.trilha.TrilhaDeAprendizagemRepositorio;
import cesar.edu.cesaredu.infraestrutura.cesaredu.usuario.UsuarioJpaRepositorio;
import cesar.edu.cesaredu.infraestrutura.cesaredu.usuario.UsuarioRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

@DataJpaTest
class ProfessorRepositorioTest {
	@Autowired
	private ProfessorJpaRepositorio repositorioJpa;

	@Autowired
	private UsuarioJpaRepositorio usuarioRepositorioJpa;

	@Autowired
	private TrilhaDeAprendizagemJpaRepositorio trilhaRepositorioJpa;

	private ProfessorRepositorio repositorio;
	private VinculoProfessorTrilhaProtegido proxy;
	private UsuarioIdentificador usuario;
	private TrilhaDeAprendizagemIdentificador trilha;

	@BeforeEach
	void configurar() {
		repositorio = new ProfessorRepositorio(repositorioJpa, usuarioRepositorioJpa, trilhaRepositorioJpa);
		proxy = new VinculoProfessorTrilhaProtegido(repositorio);
		var usuarios = new UsuarioRepositorio(usuarioRepositorioJpa);
		var trilhas = new TrilhaDeAprendizagemRepositorio(trilhaRepositorioJpa, usuarioRepositorioJpa);
		var gestor = usuarios.incluir(
				new Usuario(Optional.empty(), "Gestor", "11111111111", "gestor@exemplo.org", Autorizacao.GESTOR,
						true, "hash", false)).getIdentificador().orElseThrow();
		usuario = usuarios.incluir(new Usuario(Optional.empty(), "Professor", "22222222222",
				"professor@exemplo.org", Autorizacao.PROFESSOR, true, "hash", true)).getIdentificador()
				.orElseThrow();
		trilha = trilhas.incluir(new TrilhaDeAprendizagem(Optional.empty(), "Trilha", gestor)).getIdentificador()
				.orElseThrow();
	}

	@Test
	void incluiEBuscaVinculoDeProfessor() {
		var incluido = proxy.incluir(new Professor(Optional.empty(), usuario, trilha));
		var buscado = proxy.buscarPorIdentificador(incluido.getIdentificador().orElseThrow());

		assertEquals(usuario, buscado.getUsuario());
		assertEquals(trilha, buscado.getTrilha());
		assertTrue(proxy.existePorUsuario(usuario, Optional.empty()));
		assertFalse(proxy.existePorUsuario(usuario, incluido.getIdentificador()));
	}

	@Test
	void buscaOVinculoPeloUsuarioParaSaberATrilha() {
		proxy.incluir(new Professor(Optional.empty(), usuario, trilha));

		assertEquals(trilha, proxy.buscarPorUsuario(usuario).getTrilha());
		assertThrows(AgregadoInexistenteExcecao.class, () -> proxy.buscarPorUsuario(new UsuarioIdentificador("999")));
		assertThrows(AgregadoInexistenteExcecao.class, () -> proxy.buscarPorUsuario(new UsuarioIdentificador("abc")));
	}

	@Test
	void bancoImpedeMaisDeUmVinculoPorUsuario() {
		repositorio.incluir(new Professor(Optional.empty(), usuario, trilha));

		assertThrows(DataIntegrityViolationException.class,
				() -> repositorio.incluir(new Professor(Optional.empty(), usuario, trilha)));
	}

	@Test
	void proxyBloqueiaAlteracaoEExclusaoDiretas() {
		var incluido = proxy.incluir(new Professor(Optional.empty(), usuario, trilha));
		var identificador = incluido.getIdentificador().orElseThrow();
		var outraTrilha = new TrilhaDeAprendizagemIdentificador("999");
		var alterado = new Professor(Optional.of(identificador), usuario, outraTrilha);

		assertThrows(NaoAutorizadoExcecao.class, () -> proxy.alterar(alterado));
		assertThrows(NaoAutorizadoExcecao.class, () -> proxy.excluir(identificador));
		assertTrue(repositorio.existePorIdentificador(identificador));
		assertEquals(trilha, proxy.buscarPorIdentificador(identificador).getTrilha());
	}

	@Test
	void identificadorInvalidoETratadoComoInexistente() {
		var invalido = new ProfessorIdentificador("abc");

		assertFalse(repositorio.existePorIdentificador(invalido));
		assertThrows(AgregadoInexistenteExcecao.class, () -> repositorio.buscarPorIdentificador(invalido));
	}
}
