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
	private String usuario = "";
	private String aluno1 = "";
	private String aluno2 = "";
	private String professor = "";
	private String trilha = "";
	private int sequencia;

	@BeforeEach
	void configurar() {
		trilha = inserirTrilha();
		professor = inserirUsuario("PROFESSOR");
		entityManager.createNativeQuery("insert into VPT_VINCULO_PROFESSOR_TRILHA (USU_ID, TDA_ID) values (?, ?)")
				.setParameter(1, Long.valueOf(professor)).setParameter(2, Long.valueOf(trilha)).executeUpdate();
		aluno1 = inserirAlunoDaTrilha(trilha);
		aluno2 = inserirAlunoDaTrilha(trilha);
		usuario = aluno1;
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

	// Os construtores das entidades pertencem a outros pacotes, por isso usuários, trilhas e cursos entram por SQL.
	private String inserirUsuario(String perfil) {
		var numero = ++sequencia;
		entityManager.createNativeQuery("insert into USU_USUARIO (USU_NOME, USU_CPF, USU_EMAIL_CONTATO, USU_PERFIL, USU_ATIVO, "
				+ "USU_CREDENCIAL_CODIFICADA, USU_ALTERACAO_CREDENCIAL_PENDENTE) values (?, ?, ?, ?, true, 'x', false)")
				.setParameter(1, "Usuário " + numero).setParameter(2, String.format("7%010d", numero))
				.setParameter(3, "u" + numero + "@teste.org").setParameter(4, perfil).executeUpdate();
		return entityManager.createNativeQuery("select max(USU_ID) from USU_USUARIO").getSingleResult().toString();
	}

	private String inserirTrilha() {
		var gestor = inserirUsuario("GESTOR");
		entityManager.createNativeQuery("insert into TDA_TRILHA_APRENDIZAGEM (TDA_NOME, USU_ID) values ('Trilha', ?)")
				.setParameter(1, Long.valueOf(gestor)).executeUpdate();
		return entityManager.createNativeQuery("select max(TDA_ID) from TDA_TRILHA_APRENDIZAGEM").getSingleResult()
				.toString();
	}

	private String inserirAlunoDaTrilha(String trilhaDoAluno) {
		var aluno = inserirUsuario("SERVIDOR");
		entityManager.createNativeQuery("insert into MTR_MATRICULA_TRILHA (USU_ID, TDA_ID, MTR_ATIVA) values (?, ?, true)")
				.setParameter(1, Long.valueOf(aluno)).setParameter(2, Long.valueOf(trilhaDoAluno)).executeUpdate();
		return aluno;
	}

	// O construtor de CursoJpa pertence ao pacote do curso, por isso o curso é inserido por SQL.
	private CursoIdentificador inserirCurso(String titulo, String situacao) {
		entityManager.createNativeQuery(
				"insert into CUR_CURSO (CUR_TITULO, CUR_DESCRICAO, CUR_SITUACAO, CUR_PROFESSOR) values (?, 'Sobre o curso', ?, ?)")
				.setParameter(1, titulo).setParameter(2, situacao).setParameter(3, professor).executeUpdate();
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
		matricular(aluno1, licitacoes);

		assertEquals(List.of("Contratos"), titulos(Optional.empty()));
	}

	@Test
	void matriculaDeOutroAlunoNaoEscondeOCurso() {
		var licitacoes = inserirCurso("Licitações", "PUBLICADO");
		matricular(aluno2, licitacoes);

		assertEquals(List.of("Licitações"), titulos(Optional.empty()));
		usuario = aluno2;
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
		assertEquals(professor, projecao.getProfessor());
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

	@Test
	void soListaCursosDeProfessoresDeUmaTrilhaComMatriculaAtivaDoAluno() {
		inserirCurso("Licitações", "PUBLICADO");
		var outraTrilha = inserirTrilha();
		var outroProfessor = inserirUsuario("PROFESSOR");
		entityManager.createNativeQuery("insert into VPT_VINCULO_PROFESSOR_TRILHA (USU_ID, TDA_ID) values (?, ?)")
				.setParameter(1, Long.valueOf(outroProfessor)).setParameter(2, Long.valueOf(outraTrilha)).executeUpdate();
		entityManager.createNativeQuery(
				"insert into CUR_CURSO (CUR_TITULO, CUR_DESCRICAO, CUR_SITUACAO, CUR_PROFESSOR) values ('Saúde', 'Sobre o curso', 'PUBLICADO', ?)")
				.setParameter(1, outroProfessor).executeUpdate();
		entityManager.createNativeQuery(
				"insert into CUR_CURSO (CUR_TITULO, CUR_DESCRICAO, CUR_SITUACAO, CUR_PROFESSOR) values ('Sem trilha', 'Sobre o curso', 'PUBLICADO', 'professor-sem-trilha')")
				.executeUpdate();

		assertEquals(List.of("Licitações"), titulos(Optional.empty()));

		// Com a matrícula aprovada na segunda trilha, o aluno passa a ver os cursos dela também.
		entityManager.createNativeQuery("insert into MTR_MATRICULA_TRILHA (USU_ID, TDA_ID, MTR_ATIVA) values (?, ?, true)")
				.setParameter(1, Long.valueOf(aluno1)).setParameter(2, Long.valueOf(outraTrilha)).executeUpdate();
		assertEquals(List.of("Licitações", "Saúde"), titulos(Optional.empty()));
	}

	@Test
	void matriculaDesativadaNaTrilhaEscondeOsCursosDela() {
		inserirCurso("Licitações", "PUBLICADO");
		entityManager.createNativeQuery("update MTR_MATRICULA_TRILHA set MTR_ATIVA = false where USU_ID = ?")
				.setParameter(1, Long.valueOf(aluno1)).executeUpdate();

		assertEquals(List.of(), titulos(Optional.empty()));
	}
}
