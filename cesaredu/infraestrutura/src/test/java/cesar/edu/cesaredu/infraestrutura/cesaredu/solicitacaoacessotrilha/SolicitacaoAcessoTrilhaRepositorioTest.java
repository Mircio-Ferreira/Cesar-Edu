package cesar.edu.cesaredu.infraestrutura.cesaredu.solicitacaoacessotrilha;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.SolicitacaoAcessoTrilha;
import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.SolicitacaoAcessoTrilhaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.SituacaoSolicitacaoAcessoTrilha;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.AcessoGestorTrilha;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagem;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.Usuario;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.spi.ITrilhaDeAprendizagemRepositorio;
import cesar.edu.cesaredu.infraestrutura.cesaredu.trilha.TrilhaDeAprendizagemJpaRepositorio;
import cesar.edu.cesaredu.infraestrutura.cesaredu.trilha.TrilhaDeAprendizagemRepositorio;
import cesar.edu.cesaredu.infraestrutura.cesaredu.usuario.UsuarioJpaRepositorio;
import cesar.edu.cesaredu.infraestrutura.cesaredu.usuario.UsuarioRepositorio;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import jakarta.persistence.EntityManager;

@DataJpaTest
class SolicitacaoAcessoTrilhaRepositorioTest {
	@Autowired
	private SolicitacaoAcessoTrilhaJpaRepositorio repositorioJpa;

	@Autowired
	private UsuarioJpaRepositorio usuarioRepositorioJpa;

	@Autowired
	private TrilhaDeAprendizagemJpaRepositorio trilhaRepositorioJpa;

	@Autowired
	private EntityManager entityManager;

	private SolicitacaoAcessoTrilhaRepositorio repositorio;
	private SolicitacaoAcessoProtegida proxy;
	private ISegurancaServico segurancaServico;
	private UsuarioIdentificador gestor;
	private UsuarioIdentificador outroGestor;
	private UsuarioIdentificador servidor;
	private TrilhaDeAprendizagemIdentificador trilha;
	private TrilhaDeAprendizagemIdentificador trilhaDeOutroGestor;

	@BeforeEach
	void configurar() {
		repositorio = new SolicitacaoAcessoTrilhaRepositorio(repositorioJpa, usuarioRepositorioJpa,
				trilhaRepositorioJpa);
		var usuarios = new UsuarioRepositorio(usuarioRepositorioJpa);
		ITrilhaDeAprendizagemRepositorio trilhas = new TrilhaDeAprendizagemRepositorio(trilhaRepositorioJpa,
				usuarioRepositorioJpa);
		gestor = usuarios.incluir(new Usuario(Optional.empty(), "Gestor", "11111111111", "gestor@exemplo.org",
				Autorizacao.GESTOR, true, "hash", false)).getIdentificador().orElseThrow();
		outroGestor = usuarios.incluir(new Usuario(Optional.empty(), "Outro gestor", "33333333333",
				"outro@exemplo.org", Autorizacao.GESTOR, true, "hash", false)).getIdentificador().orElseThrow();
		servidor = usuarios.incluir(new Usuario(Optional.empty(), "Servidor", "22222222222",
				"servidor@exemplo.org", Autorizacao.SERVIDOR, true, "hash", true)).getIdentificador()
				.orElseThrow();
		trilha = trilhas.incluir(new TrilhaDeAprendizagem(Optional.empty(), "Trilha", gestor)).getIdentificador()
				.orElseThrow();
		trilhaDeOutroGestor = trilhas
				.incluir(new TrilhaDeAprendizagem(Optional.empty(), "Outra trilha", outroGestor))
				.getIdentificador().orElseThrow();

		segurancaServico = mock(ISegurancaServico.class);
		when(segurancaServico.getUsuario()).thenReturn(gestor.toString());
		when(segurancaServico.possuiAutorizacao(Autorizacao.GESTOR.name())).thenReturn(true);
		var acessoGestor = new AcessoGestorTrilha(segurancaServico, trilhas);
		proxy = new SolicitacaoAcessoProtegida(repositorio, acessoGestor);
	}

	@Test
	void persisteConsultaPendentesEVerificaDuplicidade() {
		var incluida = proxy.incluir(novaSolicitacao(trilha));
		var identificador = incluida.getIdentificador().orElseThrow();
		entityManager.flush();
		entityManager.clear();

		var pendentes = proxy.pesquisarPendentesPorGestor(gestor);

		assertEquals(1, pendentes.size());
		assertEquals("Justificativa para acessar a trilha", pendentes.getFirst().getJustificativa());
		assertEquals(SituacaoSolicitacaoAcessoTrilha.PENDENTE, pendentes.getFirst().getSituacao());
		assertTrue(proxy.existePendentePorServidorETrilha(servidor, trilha));
		assertTrue(repositorio.existePorIdentificador(identificador));
		assertFalse(proxy.existePendentePorServidorETrilha(servidor, trilhaDeOutroGestor));
		assertTrue(repositorio.pesquisarPendentesPorGestor(new UsuarioIdentificador("abc")).isEmpty());
	}

	@Test
	void proxyImpedeAcessoDeGestorSemResponsabilidade() {
		var solicitacao = repositorio.incluir(novaSolicitacao(trilhaDeOutroGestor));
		var identificador = solicitacao.getIdentificador().orElseThrow();

		assertThrows(NaoAutorizadoExcecao.class, () -> proxy.buscarPorIdentificador(identificador));
		assertThrows(NaoAutorizadoExcecao.class, () -> proxy.pesquisarPendentesPorGestor(outroGestor));
	}

	@Test
	void proxyPermiteUmaDecisaoEImpedeReabertura() {
		var solicitacao = proxy.incluir(novaSolicitacao(trilha));
		var aprovada = new SolicitacaoAcessoTrilha(solicitacao.getIdentificador(), servidor, trilha,
				solicitacao.getJustificativa(), SituacaoSolicitacaoAcessoTrilha.APROVADA, Optional.empty());

		proxy.alterar(aprovada);
		entityManager.flush();
		entityManager.clear();

		assertEquals(SituacaoSolicitacaoAcessoTrilha.APROVADA,
				repositorio.buscarPorIdentificador(solicitacao.getIdentificador().orElseThrow()).getSituacao());
		assertThrows(IllegalArgumentException.class, () -> proxy.alterar(aprovada));
	}

	@Test
	void incluirComReferenciasInexistentesFalhaNoBanco() {
		var trilhaInexistente = new TrilhaDeAprendizagemIdentificador("999");
		var servidorInexistente = new UsuarioIdentificador("999");
		var solicitacao = new SolicitacaoAcessoTrilha(Optional.empty(), servidorInexistente, trilhaInexistente,
				"Justificativa válida para solicitar acesso", SituacaoSolicitacaoAcessoTrilha.PENDENTE,
				Optional.empty());

		assertThrows(DataIntegrityViolationException.class, () -> repositorio.incluir(solicitacao));
	}

	private SolicitacaoAcessoTrilha novaSolicitacao(TrilhaDeAprendizagemIdentificador trilhaSolicitada) {
		return new SolicitacaoAcessoTrilha(Optional.empty(), servidor, trilhaSolicitada,
				"Justificativa para acessar a trilha", SituacaoSolicitacaoAcessoTrilha.PENDENTE,
				Optional.empty());
	}
}
