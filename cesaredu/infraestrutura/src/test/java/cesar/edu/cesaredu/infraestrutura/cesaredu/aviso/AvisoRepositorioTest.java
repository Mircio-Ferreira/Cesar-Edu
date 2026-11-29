package cesar.edu.cesaredu.infraestrutura.cesaredu.aviso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import cesar.edu.cesaredu.dominio.cesaredu.aviso.Aviso;
import cesar.edu.cesaredu.dominio.cesaredu.aviso.AvisoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import cesar.edu.cesaredu.infraestrutura.cesaredu.trilha.TrilhaDeAprendizagemJpaRepositorio;
import cesar.edu.cesaredu.infraestrutura.cesaredu.usuario.UsuarioJpaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import jakarta.persistence.EntityManager;

@DataJpaTest
class AvisoRepositorioTest {
	private static final AtomicInteger CPF = new AtomicInteger(20000);
	private static final Instant INICIO = Instant.parse("2026-01-01T10:00:00Z");

	@Autowired
	private AvisoJpaRepositorio repositorioJpa;

	@Autowired
	private TrilhaDeAprendizagemJpaRepositorio trilhaRepositorioJpa;

	@Autowired
	private UsuarioJpaRepositorio usuarioRepositorioJpa;

	@Autowired
	private EntityManager entityManager;

	private AvisoRepositorio repositorio;
	private UsuarioIdentificador gestor;
	private TrilhaDeAprendizagemIdentificador trilha;
	private TrilhaDeAprendizagemIdentificador outraTrilha;

	@BeforeEach
	void configurar() {
		repositorio = new AvisoRepositorio(repositorioJpa, trilhaRepositorioJpa, usuarioRepositorioJpa);
		gestor = inserirGestor();
		trilha = inserirTrilha("Trilha 1");
		outraTrilha = inserirTrilha("Trilha 2");
	}

	// Os construtores das entidades JPA de usuário e de trilha pertencem aos pacotes do Eric, por isso os dois são
	// inseridos por SQL.
	private UsuarioIdentificador inserirGestor() {
		entityManager.createNativeQuery("insert into USU_USUARIO (USU_NOME, USU_CPF, USU_EMAIL_CONTATO, USU_PERFIL, "
				+ "USU_ATIVO, USU_CREDENCIAL_CODIFICADA, USU_ALTERACAO_CREDENCIAL_PENDENTE) "
				+ "values ('Gestor', ?, ?, 'GESTOR', true, 'hash', false)")
				.setParameter(1, String.format("%011d", CPF.incrementAndGet()))
				.setParameter(2, "gestor" + CPF.get() + "@exemplo.org").executeUpdate();
		return new UsuarioIdentificador(
				entityManager.createNativeQuery("select max(USU_ID) from USU_USUARIO").getSingleResult().toString());
	}

	private TrilhaDeAprendizagemIdentificador inserirTrilha(String nome) {
		entityManager.createNativeQuery("insert into TDA_TRILHA_APRENDIZAGEM (TDA_NOME, USU_ID) values (?, ?)")
				.setParameter(1, nome).setParameter(2, Long.valueOf(gestor.toString())).executeUpdate();
		return new TrilhaDeAprendizagemIdentificador(entityManager
				.createNativeQuery("select max(TDA_ID) from TDA_TRILHA_APRENDIZAGEM").getSingleResult().toString());
	}

	private void sincronizar() {
		entityManager.flush();
		entityManager.clear();
	}

	private AvisoIdentificador publicar(TrilhaDeAprendizagemIdentificador trilhaDoAviso, String conteudo, int minutos) {
		var incluido = repositorio.incluir(new Aviso(Optional.empty(), trilhaDoAviso, gestor, conteudo,
				Optional.of(INICIO.plusSeconds(minutos * 60L)), Optional.empty()));
		sincronizar();
		return incluido.getIdentificador().orElseThrow();
	}

	@Test
	void incluiGerandoIdentificadorEPreservandoOsDados() {
		var identificador = publicar(trilha, "Inscrições abertas", 0);

		var buscado = repositorio.buscarPorIdentificador(identificador);

		assertEquals(trilha, buscado.getTrilha());
		assertEquals(gestor, buscado.getGestor());
		assertEquals("Inscrições abertas", buscado.getConteudo());
		assertEquals(Optional.of(INICIO), buscado.getInstante());
		assertTrue(buscado.getAtualizadoEm().isEmpty());
		assertFalse(buscado.isEditado());
	}

	@Test
	void alteraOConteudoEGravaADataDaAtualizacao() {
		var identificador = publicar(trilha, "Reunião na segunda", 0);
		var atual = repositorio.buscarPorIdentificador(identificador);
		var atualizacao = INICIO.plusSeconds(3600);

		repositorio.alterar(atual.editar("Reunião na terça", atualizacao));
		sincronizar();

		var alterado = repositorio.buscarPorIdentificador(identificador);
		assertEquals("Reunião na terça", alterado.getConteudo());
		assertTrue(alterado.isEditado());
		assertEquals(Optional.of(atualizacao), alterado.getAtualizadoEm());
		assertEquals(atual.getInstante(), alterado.getInstante());
		assertEquals(trilha, alterado.getTrilha());
	}

	@Test
	void buscaPorIdentificadorInexistenteLancaExcecao() {
		assertThrows(AgregadoInexistenteExcecao.class,
				() -> repositorio.buscarPorIdentificador(new AvisoIdentificador("999999")));
		assertThrows(AgregadoInexistenteExcecao.class,
				() -> repositorio.buscarPorIdentificador(new AvisoIdentificador("abc")));
	}

	@Test
	void existePorIdentificadorNaoLancaExcecaoParaIdentificadorQueNaoELong() {
		var identificador = publicar(trilha, "Aviso", 0);

		assertTrue(repositorio.existePorIdentificador(identificador));
		assertFalse(repositorio.existePorIdentificador(new AvisoIdentificador("abc")));
		assertFalse(repositorio.existePorIdentificador(new AvisoIdentificador("999999")));
	}

	@Test
	void listaOsAvisosDaTrilhaDoMaisRecenteAoMaisAntigo() {
		var antigo = publicar(trilha, "Antigo", 0);
		var recente = publicar(trilha, "Recente", 30);
		var meio = publicar(trilha, "Meio", 10);
		publicar(outraTrilha, "De outra trilha", 20);

		var avisos = repositorio.listarPorTrilha(trilha);

		assertEquals(List.of(recente, meio, antigo), avisos.stream().map(a -> a.getIdentificador().orElseThrow()).toList());
	}

	@Test
	void listarPorTrilhaSemAvisosOuComIdentificadorInvalidoDevolveListaVazia() {
		assertTrue(repositorio.listarPorTrilha(trilha).isEmpty());
		assertTrue(repositorio.listarPorTrilha(new TrilhaDeAprendizagemIdentificador("abc")).isEmpty());
	}

	@Test
	void excluiOAvisoPreservandoOsOutros() {
		var primeiro = publicar(trilha, "Primeiro", 0);
		var segundo = publicar(trilha, "Segundo", 1);

		repositorio.excluir(primeiro);
		sincronizar();

		assertFalse(repositorio.existePorIdentificador(primeiro));
		assertTrue(repositorio.existePorIdentificador(segundo));
		assertEquals(1, repositorio.listarPorTrilha(trilha).size());
	}
}
