package cesar.edu.cesaredu.infraestrutura.cesaredu.comentario;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.comentario.Comentario;
import cesar.edu.cesaredu.dominio.cesaredu.comentario.ComentarioIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import cesar.edu.cesaredu.infraestrutura.cesaredu.aula.AulaJpaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import jakarta.persistence.EntityManager;

@DataJpaTest
class ComentarioRepositorioTest {
	private static final Instant INICIO = Instant.parse("2026-01-01T10:00:00Z");

	@Autowired
	private ComentarioJpaRepositorio repositorioJpa;

	@Autowired
	private AulaJpaRepositorio aulaRepositorioJpa;

	@Autowired
	private EntityManager entityManager;

	private ComentarioRepositorio repositorio;
	private AulaIdentificador aula;

	@BeforeEach
	void configurar() {
		repositorio = new ComentarioRepositorio(repositorioJpa, aulaRepositorioJpa);
		aula = inserirAula();
	}

	// Os construtores das entidades JPA de curso, módulo e aula pertencem aos pacotes deles, por isso a aula é
	// inserida por SQL.
	private AulaIdentificador inserirAula() {
		entityManager.createNativeQuery(
				"insert into CUR_CURSO (CUR_TITULO, CUR_DESCRICAO, CUR_SITUACAO, CUR_PROFESSOR) values ('Curso', 'Descrição', 'PUBLICADO', 'professor1')")
				.executeUpdate();
		var curso = entityManager.createNativeQuery("select max(CUR_ID) from CUR_CURSO").getSingleResult();
		entityManager.createNativeQuery(
				"insert into MOD_MODULO (CUR_ID, MOD_TITULO, MOD_DESCRICAO, MOD_POSICAO) values (?, 'Módulo', 'Descrição', 1)")
				.setParameter(1, curso).executeUpdate();
		var modulo = entityManager.createNativeQuery("select max(MOD_ID) from MOD_MODULO").getSingleResult();
		entityManager.createNativeQuery(
				"insert into AUL_AULA (MOD_ID, AUL_TITULO, AUL_DESCRICAO, AUL_DURACAO_MINUTOS, AUL_CONTEUDO, AUL_POSICAO, AUL_SITUACAO) values (?, 'Aula', 'Descrição', 10, 'https://cesar.school/aula', 1, 'ATIVA')")
				.setParameter(1, modulo).executeUpdate();
		return new AulaIdentificador(
				entityManager.createNativeQuery("select max(AUL_ID) from AUL_AULA").getSingleResult().toString());
	}

	private void sincronizar() {
		entityManager.flush();
		entityManager.clear();
	}

	private Comentario novo(String autor, Optional<ComentarioIdentificador> pai, String conteudo, int minutos) {
		return new Comentario(Optional.empty(), aula, new UsuarioIdentificador(autor), pai, conteudo, false,
				Optional.of(INICIO.plusSeconds(minutos * 60L)));
	}

	private ComentarioIdentificador incluirPai(String conteudo) {
		var incluido = repositorio.incluir(novo("professor1", Optional.empty(), conteudo, 0));
		sincronizar();
		return incluido.getIdentificador().orElseThrow();
	}

	private ComentarioIdentificador incluirResposta(ComentarioIdentificador pai, String autor, String conteudo,
			int minutos) {
		var incluida = repositorio.incluir(novo(autor, Optional.of(pai), conteudo, minutos));
		sincronizar();
		return incluida.getIdentificador().orElseThrow();
	}

	@Test
	void incluiGerandoIdentificadorEPreservandoOsDados() {
		var identificador = incluirPai("Bem-vindos à aula");

		var buscado = repositorio.buscarPorIdentificador(identificador);

		assertEquals(aula, buscado.getAula());
		assertEquals(new UsuarioIdentificador("professor1"), buscado.getAutor());
		assertEquals("Bem-vindos à aula", buscado.getConteudo());
		assertFalse(buscado.isEditado());
		assertFalse(buscado.ehResposta());
		assertEquals(Optional.of(INICIO), buscado.getInstante());
	}

	@Test
	void incluiARespostaApontandoParaOComentarioPai() {
		var pai = incluirPai("Bem-vindos à aula");
		var resposta = incluirResposta(pai, "aluno1", "Obrigado!", 1);

		var buscada = repositorio.buscarPorIdentificador(resposta);

		assertTrue(buscada.ehResposta());
		assertEquals(Optional.of(pai), buscada.getComentarioPai());
		assertEquals(new UsuarioIdentificador("aluno1"), buscada.getAutor());
	}

	@Test
	void buscaPorIdentificadorInexistenteLancaExcecao() {
		assertThrows(AgregadoInexistenteExcecao.class,
				() -> repositorio.buscarPorIdentificador(new ComentarioIdentificador("999999")));
		assertThrows(AgregadoInexistenteExcecao.class,
				() -> repositorio.buscarPorIdentificador(new ComentarioIdentificador("abc")));
	}

	@Test
	void existePorIdentificadorNaoLancaExcecaoParaIdentificadorQueNaoELong() {
		var identificador = incluirPai("Bem-vindos à aula");

		assertTrue(repositorio.existePorIdentificador(identificador));
		assertFalse(repositorio.existePorIdentificador(new ComentarioIdentificador("abc")));
		assertFalse(repositorio.existePorIdentificador(new ComentarioIdentificador("999999")));
	}

	@Test
	void listaAsRespostasPorDataSomenteDoComentarioPai() {
		var pai = incluirPai("Primeiro comentário");
		var outroPai = incluirPai("Segundo comentário");
		var tardia = incluirResposta(pai, "aluno1", "Resposta tardia", 30);
		var cedo = incluirResposta(pai, "aluno2", "Resposta cedo", 5);
		incluirResposta(outroPai, "aluno1", "Resposta do outro pai", 10);

		var respostas = repositorio.listarRespostas(pai);

		assertEquals(List.of(cedo, tardia), respostas.stream().map(r -> r.getIdentificador().orElseThrow()).toList());
		assertEquals(List.of("Resposta cedo", "Resposta tardia"),
				respostas.stream().map(Comentario::getConteudo).toList());
	}

	@Test
	void listarRespostasSemRespostasOuComIdentificadorInvalidoDevolveListaVazia() {
		var pai = incluirPai("Comentário sem respostas");

		assertTrue(repositorio.listarRespostas(pai).isEmpty());
		assertTrue(repositorio.listarRespostas(new ComentarioIdentificador("abc")).isEmpty());
	}

	@Test
	void alteraOConteudoEMarcaComoEditado() {
		var identificador = incluirPai("Texto original");
		var atual = repositorio.buscarPorIdentificador(identificador);

		repositorio.alterar(atual.editar("Texto corrigido"));
		sincronizar();

		var alterado = repositorio.buscarPorIdentificador(identificador);
		assertEquals("Texto corrigido", alterado.getConteudo());
		assertTrue(alterado.isEditado());
		assertEquals(atual.getInstante(), alterado.getInstante());
	}

	@Test
	void excluiUmaRespostaPreservandoOPaiEAsOutrasRespostas() {
		var pai = incluirPai("Comentário");
		var primeira = incluirResposta(pai, "aluno1", "Primeira", 1);
		var segunda = incluirResposta(pai, "aluno2", "Segunda", 2);

		repositorio.excluir(primeira);
		sincronizar();

		assertFalse(repositorio.existePorIdentificador(primeira));
		assertTrue(repositorio.existePorIdentificador(pai));
		assertEquals(List.of(segunda),
				repositorio.listarRespostas(pai).stream().map(r -> r.getIdentificador().orElseThrow()).toList());
	}

	@Test
	void umPaiComRespostasNaoPodeSerExcluidoDiretamente() {
		var pai = incluirPai("Comentário");
		incluirResposta(pai, "aluno1", "Resposta", 1);

		repositorio.excluir(pai);

		// Por isso o serviço apaga as respostas antes do comentário pai (RN5).
		assertThrows(DataIntegrityViolationException.class, () -> repositorioJpa.flush());
	}

	@Test
	void excluiOPaiDepoisDeApagarAsRespostas() {
		var pai = incluirPai("Comentário");
		var resposta = incluirResposta(pai, "aluno1", "Resposta", 1);

		repositorio.excluir(resposta);
		repositorio.excluir(pai);
		sincronizar();

		assertFalse(repositorio.existePorIdentificador(pai));
		assertFalse(repositorio.existePorIdentificador(resposta));
	}
}
