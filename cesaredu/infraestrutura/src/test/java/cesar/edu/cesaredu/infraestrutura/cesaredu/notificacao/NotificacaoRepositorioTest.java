package cesar.edu.cesaredu.infraestrutura.cesaredu.notificacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import cesar.edu.cesaredu.dominio.cesaredu.notificacao.Notificacao;
import cesar.edu.cesaredu.dominio.cesaredu.notificacao.NotificacaoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import cesar.edu.cesaredu.infraestrutura.cesaredu.usuario.UsuarioJpaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import jakarta.persistence.EntityManager;

@DataJpaTest
class NotificacaoRepositorioTest {
	private static final AtomicInteger CPF = new AtomicInteger(10000);
	private static final Instant T1 = Instant.parse("2026-03-10T10:00:00Z");
	private static final Instant T2 = Instant.parse("2026-03-10T11:00:00Z");
	private static final Instant T3 = Instant.parse("2026-03-10T12:00:00Z");

	@Autowired
	private NotificacaoJpaRepositorio repositorioJpa;

	@Autowired
	private UsuarioJpaRepositorio usuarioRepositorioJpa;

	@Autowired
	private EntityManager entityManager;

	private NotificacaoRepositorio repositorio;
	private UsuarioIdentificador gestor1;
	private UsuarioIdentificador gestor2;

	@BeforeEach
	void preparar() {
		repositorio = new NotificacaoRepositorio(repositorioJpa, usuarioRepositorioJpa);
		gestor1 = inserirUsuario("gestor1");
		gestor2 = inserirUsuario("gestor2");
	}

	// O construtor de UsuarioJpa pertence ao pacote do usuário (ERIC-F2), por isso o usuário é inserido por SQL.
	private UsuarioIdentificador inserirUsuario(String login) {
		entityManager.createNativeQuery("insert into USU_USUARIO (USU_NOME, USU_CPF, USU_EMAIL_CONTATO, USU_PERFIL, "
				+ "USU_ATIVO, USU_CREDENCIAL_CODIFICADA, USU_ALTERACAO_CREDENCIAL_PENDENTE) "
				+ "values (?, ?, ?, 'GESTOR', true, 'hash', false)").setParameter(1, "Gestor " + login)
				.setParameter(2, String.format("%011d", CPF.incrementAndGet())).setParameter(3, login + "@exemplo.org")
				.executeUpdate();
		return new UsuarioIdentificador(
				entityManager.createNativeQuery("select max(USU_ID) from USU_USUARIO").getSingleResult().toString());
	}

	private void sincronizar() {
		entityManager.flush();
		entityManager.clear();
	}

	@Test
	void incluiEBuscaPorIdentificador() {
		var incluida = repositorio.incluir(Notificacao.nova(gestor1, "O servidor 5 solicitou acesso à trilha 10.", T1));
		sincronizar();

		var identificador = incluida.getIdentificador().orElseThrow();
		assertTrue(repositorio.existePorIdentificador(identificador));
		var buscada = repositorio.buscarPorIdentificador(identificador);
		assertEquals(gestor1, buscada.getDestinatario());
		assertEquals("O servidor 5 solicitou acesso à trilha 10.", buscada.getMensagem());
		assertEquals(T1, buscada.getInstante());
		assertFalse(buscada.isLida());
	}

	@Test
	void identificadorInexistenteOuNaoNumerico() {
		var inexistente = new NotificacaoIdentificador("999999");
		var naoNumerico = new NotificacaoIdentificador("abc");

		assertFalse(repositorio.existePorIdentificador(inexistente));
		assertFalse(repositorio.existePorIdentificador(naoNumerico));
		assertThrows(AgregadoInexistenteExcecao.class, () -> repositorio.buscarPorIdentificador(inexistente));
		assertThrows(AgregadoInexistenteExcecao.class, () -> repositorio.buscarPorIdentificador(naoNumerico));
	}

	@Test
	void listaSomenteAsDoDestinatarioDaMaisRecenteParaAMaisAntiga() {
		repositorio.incluir(Notificacao.nova(gestor1, "segunda", T2));
		repositorio.incluir(Notificacao.nova(gestor1, "primeira", T1));
		repositorio.incluir(Notificacao.nova(gestor1, "terceira", T3));
		repositorio.incluir(Notificacao.nova(gestor2, "de outro gestor", T2));
		sincronizar();

		assertEquals(List.of("terceira", "segunda", "primeira"),
				repositorio.listarPorDestinatario(gestor1).stream().map(Notificacao::getMensagem).toList());
		assertEquals(List.of("de outro gestor"),
				repositorio.listarPorDestinatario(gestor2).stream().map(Notificacao::getMensagem).toList());
		assertTrue(repositorio.listarPorDestinatario(new UsuarioIdentificador("999999")).isEmpty());
		assertTrue(repositorio.listarPorDestinatario(new UsuarioIdentificador("abc")).isEmpty());
	}

	@Test
	void marcaComoLidaEMantemOResto() {
		var incluida = repositorio.incluir(Notificacao.nova(gestor1, "aviso", T1));
		sincronizar();

		repositorio.alterar(incluida.marcarComoLida());
		sincronizar();

		var buscada = repositorio.buscarPorIdentificador(incluida.getIdentificador().orElseThrow());
		assertTrue(buscada.isLida());
		assertEquals("aviso", buscada.getMensagem());
		assertEquals(gestor1, buscada.getDestinatario());
	}

	@Test
	void guardaMensagemNoTamanhoMaximo() {
		var mensagem = "m".repeat(Notificacao.TAMANHO_MENSAGEM);

		var incluida = repositorio.incluir(Notificacao.nova(gestor1, mensagem, T1));
		sincronizar();

		assertEquals(mensagem, repositorio.buscarPorIdentificador(incluida.getIdentificador().orElseThrow()).getMensagem());
	}
}
