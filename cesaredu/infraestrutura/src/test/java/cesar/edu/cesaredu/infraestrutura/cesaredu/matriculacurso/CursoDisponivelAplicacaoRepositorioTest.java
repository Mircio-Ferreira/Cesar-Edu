package cesar.edu.cesaredu.infraestrutura.cesaredu.matriculacurso;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso.CursoDisponivelConsulta;
import cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso.CursoDisponivelOrdenacao;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCurso;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import jakarta.persistence.EntityManager;

@DataJpaTest
class CursoDisponivelAplicacaoRepositorioTest {
	@Autowired
	private MatriculaCursoJpaRepositorio repositorioJpa;

	@Autowired
	private EntityManager entityManager;

	private MatriculaCursoRepositorio repositorio;
	private CursoDisponivelAplicacaoRepositorio repositorioAplicacao;
	private String usuario = "aluno1";

	@BeforeEach
	void configurar() {
		repositorio = new MatriculaCursoRepositorio(repositorioJpa);
		repositorioAplicacao = new CursoDisponivelAplicacaoRepositorio(repositorioJpa, new ISegurancaServico() {
			@Override
			public String getUsuario() {
				return usuario;
			}

			@Override
			public List<String> getAutorizacoes() {
				return List.of("SERVIDOR");
			}
		});
	}

	// O construtor de CursoJpa pertence ao pacote do curso, por isso o curso é inserido por SQL.
	private CursoIdentificador inserirCurso(String titulo, String situacao) {
		entityManager.createNativeQuery(
				"insert into CUR_CURSO (CUR_TITULO, CUR_DESCRICAO, CUR_SITUACAO, CUR_PROFESSOR) values (?, 'Sobre o curso', ?, 'professor1')")
				.setParameter(1, titulo).setParameter(2, situacao).executeUpdate();
		return new CursoIdentificador(
				entityManager.createNativeQuery("select max(CUR_ID) from CUR_CURSO").getSingleResult().toString());
	}

	private void inserirAulas(CursoIdentificador curso, int ativas, int desativadas) {
		entityManager.createNativeQuery(
				"insert into MOD_MODULO (CUR_ID, MOD_TITULO, MOD_DESCRICAO, MOD_POSICAO) values (?, 'Módulo', 'Descrição', 1)")
				.setParameter(1, Long.valueOf(curso.toString())).executeUpdate();
		var modulo = Long.valueOf(entityManager.createNativeQuery("select max(MOD_ID) from MOD_MODULO").getSingleResult().toString());
		for (var posicao = 1; posicao <= ativas + desativadas; posicao++) {
			entityManager.createNativeQuery(
					"insert into AUL_AULA (MOD_ID, AUL_TITULO, AUL_DESCRICAO, AUL_DURACAO_MINUTOS, AUL_CONTEUDO, AUL_POSICAO, AUL_SITUACAO) "
							+ "values (?, 'Aula', 'Descrição', 10, 'https://exemplo.com/aula', ?, ?)")
					.setParameter(1, modulo).setParameter(2, posicao)
					.setParameter(3, posicao <= ativas ? "ATIVA" : "DESATIVADA").executeUpdate();
		}
	}

	private void matricular(String servidor, CursoIdentificador curso) {
		repositorio.incluir(MatriculaCurso.nova(new UsuarioIdentificador(servidor), curso));
		entityManager.flush();
		entityManager.clear();
	}

	private List<String> titulos(Optional<String> titulo) {
		var consulta = new CursoDisponivelConsulta(Optional.of(CursoDisponivelOrdenacao.TITULO), Optional.empty(),
				Optional.empty(), Optional.empty(), titulo);
		return repositorioAplicacao.pesquisar(consulta).getProjecoes().stream().map(p -> p.getTitulo()).toList();
	}

	@Test
	void listaSomenteCursosPublicados() {
		inserirCurso("Licitações", "PUBLICADO");
		inserirCurso("Rascunho", "RASCUNHO");
		inserirCurso("Arquivado", "ARQUIVADO");

		assertEquals(List.of("Licitações"), titulos(Optional.empty()));
	}

	@Test
	void naoListaCursosEmQueOAlunoJaTemMatriculaEmQualquerSituacao() {
		var licitacoes = inserirCurso("Licitações", "PUBLICADO");
		inserirCurso("Contratos", "PUBLICADO");
		matricular("aluno1", licitacoes);

		assertEquals(List.of("Contratos"), titulos(Optional.empty()));
	}

	@Test
	void matriculaDeOutroAlunoNaoEscondeOCurso() {
		var licitacoes = inserirCurso("Licitações", "PUBLICADO");
		matricular("aluno2", licitacoes);

		assertEquals(List.of("Licitações"), titulos(Optional.empty()));
		usuario = "aluno2";
		assertEquals(List.of(), titulos(Optional.empty()));
	}

	@Test
	void trazDadosDoCursoEContaSomenteAulasAtivas() {
		var curso = inserirCurso("Licitações", "PUBLICADO");
		inserirAulas(curso, 3, 2);

		var consulta = new CursoDisponivelConsulta(Optional.empty(), Optional.empty(), Optional.empty(),
				Optional.empty(), Optional.empty());
		var projecao = repositorioAplicacao.pesquisar(consulta).getProjecoes().get(0);

		assertEquals(curso, projecao.getCurso());
		assertEquals("Licitações", projecao.getTitulo());
		assertEquals("Sobre o curso", projecao.getDescricao());
		assertEquals("professor1", projecao.getProfessor());
		assertEquals(3, projecao.getTotalAulas());
	}

	@Test
	void filtraPorTrechoDoTituloEPagina() {
		inserirCurso("Licitações Públicas", "PUBLICADO");
		inserirCurso("Contratos", "PUBLICADO");
		inserirCurso("100% Prático", "PUBLICADO");

		assertEquals(List.of("Licitações Públicas"), titulos(Optional.of("PÚBLICAS")));
		assertEquals(List.of("100% Prático"), titulos(Optional.of("%")));

		var segundaPagina = new CursoDisponivelConsulta(Optional.of(CursoDisponivelOrdenacao.TITULO), Optional.empty(),
				Optional.of(1), Optional.of(2), Optional.empty());
		var resultado = repositorioAplicacao.pesquisar(segundaPagina);
		assertEquals(3, resultado.getTotal());
		assertEquals(List.of("Licitações Públicas"), resultado.getProjecoes().stream().map(p -> p.getTitulo()).toList());
	}
}
