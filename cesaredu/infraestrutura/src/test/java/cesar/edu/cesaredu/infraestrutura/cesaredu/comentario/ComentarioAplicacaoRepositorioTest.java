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

import cesar.edu.cesaredu.aplicacao.cesaredu.comentario.ComentarioConsulta;
import cesar.edu.cesaredu.aplicacao.cesaredu.comentario.ComentarioOrdenacao;
import cesar.edu.cesaredu.aplicacao.cesaredu.comentario.ComentarioProjecao;
import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.comentario.Comentario;
import cesar.edu.cesaredu.dominio.cesaredu.comentario.ComentarioIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import cesar.edu.cesaredu.infraestrutura.cesaredu.aula.AulaJpaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import jakarta.persistence.EntityManager;

@DataJpaTest
class ComentarioAplicacaoRepositorioTest {
	private static final Instant INICIO = Instant.parse("2026-01-01T10:00:00Z");

	@Autowired
	private ComentarioJpaRepositorio repositorioJpa;

	@Autowired
	private AulaJpaRepositorio aulaRepositorioJpa;

	@Autowired
	private EntityManager entityManager;

	private ComentarioRepositorio repositorio;
	private ComentarioAplicacaoRepositorio repositorioAplicacao;
	private String usuario = "professor1";
	private Object curso;
	private AulaIdentificador aula;

	@BeforeEach
	void configurar() {
		repositorio = new ComentarioRepositorio(repositorioJpa, aulaRepositorioJpa);
		repositorioAplicacao = new ComentarioAplicacaoRepositorio(repositorioJpa, new ISegurancaServico() {
			@Override
			public String getUsuario() {
				return usuario;
			}

			@Override
			public List<String> getAutorizacoes() {
				return List.of();
			}
		});
		aula = inserirAula();
	}

	private AulaIdentificador inserirAula() {
		entityManager.createNativeQuery(
				"insert into CUR_CURSO (CUR_TITULO, CUR_DESCRICAO, CUR_SITUACAO, CUR_PROFESSOR) values ('Curso', 'Descrição', 'PUBLICADO', 'professor1')")
				.executeUpdate();
		curso = entityManager.createNativeQuery("select max(CUR_ID) from CUR_CURSO").getSingleResult();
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

	private void matricular(String servidor, String situacao) {
		entityManager.createNativeQuery(
				"insert into MTC_MATRICULA_CURSO (CUR_ID, MTC_SERVIDOR, MTC_SITUACAO) values (?, ?, ?)")
				.setParameter(1, curso).setParameter(2, servidor).setParameter(3, situacao).executeUpdate();
	}

	private ComentarioIdentificador publicar(String autor, Optional<ComentarioIdentificador> pai, String conteudo,
			int minutos) {
		var incluido = repositorio.incluir(new Comentario(Optional.empty(), aula, new UsuarioIdentificador(autor), pai,
				conteudo, false, Optional.of(INICIO.plusSeconds(minutos * 60L))));
		entityManager.flush();
		entityManager.clear();
		return incluido.getIdentificador().orElseThrow();
	}

	private ComentarioConsulta consultar(Optional<String> aulaConsultada, Optional<String> pai) {
		return new ComentarioConsulta(Optional.of(ComentarioOrdenacao.INSTANTE), Optional.of(false), Optional.empty(),
				Optional.empty(), aulaConsultada, pai);
	}

	private List<String> conteudos(List<ComentarioProjecao> projecoes) {
		return projecoes.stream().map(ComentarioProjecao::getConteudo).toList();
	}

	@Test
	void professorVeOsComentariosDaAulaComAQuantidadeDeRespostasEOSeloDeProfessor() {
		var primeiro = publicar("professor1", Optional.empty(), "Bem-vindos", 0);
		publicar("aluno1", Optional.empty(), "Tenho uma dúvida", 10);
		publicar("aluno1", Optional.of(primeiro), "Obrigado", 5);
		publicar("professor1", Optional.of(primeiro), "De nada", 6);

		var resultado = repositorioAplicacao.pesquisar(consultar(Optional.of(aula.toString()), Optional.empty()));

		assertEquals(2, resultado.getTotal());
		assertEquals(List.of("Bem-vindos", "Tenho uma dúvida"), conteudos(resultado.getProjecoes()));
		var pai = resultado.getProjecoes().get(0);
		assertTrue(pai.isProfessor());
		assertEquals(2, pai.getQuantidadeRespostas());
		assertTrue(pai.getComentarioPai().isEmpty());
		var duvida = resultado.getProjecoes().get(1);
		assertFalse(duvida.isProfessor());
		assertEquals(0, duvida.getQuantidadeRespostas());
	}

	@Test
	void comentarioTrazONomeDoAutorQuandoAContaTemCadastro() {
		entityManager.createNativeQuery(
				"insert into USU_USUARIO (USU_NOME, USU_CPF, USU_EMAIL_CONTATO, USU_PERFIL, USU_ATIVO, USU_CREDENCIAL_CODIFICADA, USU_ALTERACAO_CREDENCIAL_PENDENTE) "
						+ "values ('Carlos Eduardo Menezes', '00011122233', 'carlos@recife.pe.gov.br', 'SERVIDOR', true, 'x', false)")
				.executeUpdate();
		var idCarlos = entityManager.createNativeQuery("select max(USU_ID) from USU_USUARIO").getSingleResult().toString();
		matricular(idCarlos, "ATIVA");
		publicar(idCarlos, Optional.empty(), "Com cadastro", 0);
		publicar("professor1", Optional.empty(), "Conta de demonstração", 1);

		var projecoes = repositorioAplicacao.pesquisar(consultar(Optional.of(aula.toString()), Optional.empty()))
				.getProjecoes();

		assertEquals(Optional.of("Carlos Eduardo Menezes"), projecoes.get(0).getAutorNome());
		assertTrue(projecoes.get(1).getAutorNome().isEmpty());
	}

	@Test
	void pesquisaComOPaiListaSomenteAsRespostasDeleEmOrdemDeData() {
		var pai = publicar("professor1", Optional.empty(), "Comentário", 0);
		var outroPai = publicar("professor1", Optional.empty(), "Outro comentário", 1);
		publicar("aluno1", Optional.of(pai), "Resposta tardia", 30);
		publicar("professor1", Optional.of(pai), "Resposta cedo do professor", 5);
		publicar("aluno1", Optional.of(outroPai), "Resposta do outro pai", 10);

		var resultado = repositorioAplicacao
				.pesquisar(consultar(Optional.of(aula.toString()), Optional.of(pai.toString())));

		assertEquals(List.of("Resposta cedo do professor", "Resposta tardia"), conteudos(resultado.getProjecoes()));
		assertTrue(resultado.getProjecoes().get(0).isProfessor());
		assertFalse(resultado.getProjecoes().get(1).isProfessor());
		assertEquals(Optional.of(pai), resultado.getProjecoes().get(0).getComentarioPai());
	}

	@Test
	void alunoComMatriculaAtivaOuConcluidaVeADiscussao() {
		publicar("professor1", Optional.empty(), "Bem-vindos", 0);
		matricular("aluno1", "ATIVA");
		matricular("aluno2", "CONCLUIDA");

		usuario = "aluno1";
		assertEquals(1, repositorioAplicacao.pesquisar(consultar(Optional.of(aula.toString()), Optional.empty()))
				.getTotal());
		usuario = "aluno2";
		assertEquals(1, repositorioAplicacao.pesquisar(consultar(Optional.of(aula.toString()), Optional.empty()))
				.getTotal());
	}

	@Test
	void quemNaoTemVinculoComOCursoNaoVeNada() {
		publicar("professor1", Optional.empty(), "Bem-vindos", 0);
		matricular("aluno3", "INATIVA");

		for (var semVinculo : List.of("aluno3", "aluno4", "professor2")) {
			usuario = semVinculo;
			assertEquals(0, repositorioAplicacao
					.pesquisar(consultar(Optional.of(aula.toString()), Optional.empty())).getTotal(), semVinculo);
		}
	}

	@Test
	void pesquisaOrdenadaPorDataDecrescente() {
		publicar("professor1", Optional.empty(), "Antigo", 0);
		publicar("professor1", Optional.empty(), "Recente", 10);

		var consulta = new ComentarioConsulta(Optional.of(ComentarioOrdenacao.INSTANTE), Optional.of(true),
				Optional.empty(), Optional.empty(), Optional.of(aula.toString()), Optional.empty());
		var resultado = repositorioAplicacao.pesquisar(consulta);

		assertEquals(List.of("Recente", "Antigo"), conteudos(resultado.getProjecoes()));
	}

	@Test
	void semOrdenacaoInformadaListaPorDataCrescente() {
		publicar("professor1", Optional.empty(), "Antigo", 0);
		publicar("professor1", Optional.empty(), "Recente", 10);

		var consulta = new ComentarioConsulta(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
				Optional.of(aula.toString()), Optional.empty());

		assertEquals(List.of("Antigo", "Recente"),
				conteudos(repositorioAplicacao.pesquisar(consulta).getProjecoes()));
	}

	@Test
	void pesquisaPaginaOsResultadosEInformaOTotal() {
		publicar("professor1", Optional.empty(), "A", 0);
		publicar("professor1", Optional.empty(), "B", 1);
		publicar("professor1", Optional.empty(), "C", 2);

		var primeira = repositorioAplicacao.pesquisar(new ComentarioConsulta(Optional.of(ComentarioOrdenacao.INSTANTE),
				Optional.of(false), Optional.of(0), Optional.of(2), Optional.of(aula.toString()), Optional.empty()));
		var segunda = repositorioAplicacao.pesquisar(new ComentarioConsulta(Optional.of(ComentarioOrdenacao.INSTANTE),
				Optional.of(false), Optional.of(1), Optional.of(2), Optional.of(aula.toString()), Optional.empty()));

		assertEquals(3, primeira.getTotal());
		assertEquals(List.of("A", "B"), conteudos(primeira.getProjecoes()));
		assertEquals(List.of("C"), conteudos(segunda.getProjecoes()));
	}

	@Test
	void aAulaEObrigatoria() {
		var excecao = assertThrows(IllegalArgumentException.class,
				() -> repositorioAplicacao.pesquisar(consultar(Optional.empty(), Optional.empty())));

		assertEquals(ComentarioAplicacaoRepositorio.AULA_OBRIGATORIA, excecao.getMessage());
	}

	@Test
	void identificadoresQueNaoSaoNumerosDevolvemListaVazia() {
		publicar("professor1", Optional.empty(), "Bem-vindos", 0);

		assertEquals(0, repositorioAplicacao.pesquisar(consultar(Optional.of("abc"), Optional.empty())).getTotal());
		assertEquals(0, repositorioAplicacao
				.pesquisar(consultar(Optional.of(aula.toString()), Optional.of("abc"))).getTotal());
	}
}
