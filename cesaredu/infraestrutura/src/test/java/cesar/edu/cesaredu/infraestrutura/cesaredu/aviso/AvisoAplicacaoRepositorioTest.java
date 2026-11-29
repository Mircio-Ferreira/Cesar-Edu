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

import cesar.edu.cesaredu.aplicacao.cesaredu.aviso.AvisoConsulta;
import cesar.edu.cesaredu.aplicacao.cesaredu.aviso.AvisoOrdenacao;
import cesar.edu.cesaredu.aplicacao.cesaredu.aviso.AvisoProjecao;
import cesar.edu.cesaredu.dominio.cesaredu.aviso.Aviso;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import cesar.edu.cesaredu.infraestrutura.cesaredu.trilha.TrilhaDeAprendizagemJpaRepositorio;
import cesar.edu.cesaredu.infraestrutura.cesaredu.usuario.UsuarioJpaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import jakarta.persistence.EntityManager;

@DataJpaTest
class AvisoAplicacaoRepositorioTest {
	private static final AtomicInteger CPF = new AtomicInteger(30000);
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
	private AvisoAplicacaoRepositorio repositorioAplicacao;
	private String usuario = "";
	private List<String> autorizacoes = List.of();
	private UsuarioIdentificador gestor;
	private TrilhaDeAprendizagemIdentificador trilha;

	@BeforeEach
	void configurar() {
		repositorio = new AvisoRepositorio(repositorioJpa, trilhaRepositorioJpa, usuarioRepositorioJpa);
		repositorioAplicacao = new AvisoAplicacaoRepositorio(repositorioJpa, new ISegurancaServico() {
			@Override
			public String getUsuario() {
				return usuario;
			}

			@Override
			public List<String> getAutorizacoes() {
				return autorizacoes;
			}
		});
		gestor = inserirUsuario("GESTOR");
		trilha = inserirTrilha("Trilha 1", gestor);
	}

	private UsuarioIdentificador inserirUsuario(String perfil) {
		entityManager.createNativeQuery("insert into USU_USUARIO (USU_NOME, USU_CPF, USU_EMAIL_CONTATO, USU_PERFIL, "
				+ "USU_ATIVO, USU_CREDENCIAL_CODIFICADA, USU_ALTERACAO_CREDENCIAL_PENDENTE) "
				+ "values ('Usuário', ?, ?, ?, true, 'hash', false)")
				.setParameter(1, String.format("%011d", CPF.incrementAndGet()))
				.setParameter(2, "usuario" + CPF.get() + "@exemplo.org").setParameter(3, perfil).executeUpdate();
		return new UsuarioIdentificador(
				entityManager.createNativeQuery("select max(USU_ID) from USU_USUARIO").getSingleResult().toString());
	}

	private TrilhaDeAprendizagemIdentificador inserirTrilha(String nome, UsuarioIdentificador gestorDaTrilha) {
		entityManager.createNativeQuery("insert into TDA_TRILHA_APRENDIZAGEM (TDA_NOME, USU_ID) values (?, ?)")
				.setParameter(1, nome).setParameter(2, Long.valueOf(gestorDaTrilha.toString())).executeUpdate();
		return new TrilhaDeAprendizagemIdentificador(entityManager
				.createNativeQuery("select max(TDA_ID) from TDA_TRILHA_APRENDIZAGEM").getSingleResult().toString());
	}

	private void vincular(UsuarioIdentificador aluno, TrilhaDeAprendizagemIdentificador trilhaDoVinculo, boolean ativa) {
		entityManager.createNativeQuery("insert into MTR_MATRICULA_TRILHA (USU_ID, TDA_ID, MTR_ATIVA) values (?, ?, ?)")
				.setParameter(1, Long.valueOf(aluno.toString())).setParameter(2, Long.valueOf(trilhaDoVinculo.toString()))
				.setParameter(3, ativa).executeUpdate();
	}

	private void publicar(TrilhaDeAprendizagemIdentificador trilhaDoAviso, String conteudo, int minutos,
			Optional<Instant> atualizadoEm) {
		repositorio.incluir(new Aviso(Optional.empty(), trilhaDoAviso, gestor, conteudo,
				Optional.of(INICIO.plusSeconds(minutos * 60L)), atualizadoEm));
		entityManager.flush();
		entityManager.clear();
	}

	private void logarComo(UsuarioIdentificador logado, String papel) {
		usuario = logado.toString();
		autorizacoes = List.of(papel);
	}

	private AvisoConsulta consultar(String trilhaConsultada) {
		return new AvisoConsulta(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
				Optional.of(trilhaConsultada));
	}

	private List<String> conteudos(List<AvisoProjecao> projecoes) {
		return projecoes.stream().map(AvisoProjecao::getConteudo).toList();
	}

	@Test
	void gestorResponsavelVeOsAvisosDoMaisRecenteAoMaisAntigoComASinalizacaoDeEditado() {
		publicar(trilha, "Antigo", 0, Optional.empty());
		publicar(trilha, "Recente", 30, Optional.of(INICIO.plusSeconds(7200)));
		logarComo(gestor, "GESTOR");

		var resultado = repositorioAplicacao.pesquisar(consultar(trilha.toString()));

		assertEquals(2, resultado.getTotal());
		assertEquals(List.of("Recente", "Antigo"), conteudos(resultado.getProjecoes()));
		var recente = resultado.getProjecoes().get(0);
		assertTrue(recente.isEditado());
		assertEquals(Optional.of(INICIO.plusSeconds(7200)), recente.getAtualizadoEm());
		assertFalse(resultado.getProjecoes().get(1).isEditado());
		assertEquals(gestor, recente.getGestor());
		assertEquals(trilha, recente.getTrilha());
	}

	@Test
	void alunoComVinculoAtivoVeOFeed() {
		publicar(trilha, "Inscrições abertas", 0, Optional.empty());
		var aluno = inserirUsuario("SERVIDOR");
		vincular(aluno, trilha, true);
		logarComo(aluno, "SERVIDOR");

		assertEquals(List.of("Inscrições abertas"),
				conteudos(repositorioAplicacao.pesquisar(consultar(trilha.toString())).getProjecoes()));
	}

	@Test
	void quemNaoPodeLerOFeedNaoVeNada() {
		publicar(trilha, "Inscrições abertas", 0, Optional.empty());
		var inativo = inserirUsuario("SERVIDOR");
		vincular(inativo, trilha, false);
		var semVinculo = inserirUsuario("SERVIDOR");
		var emOutraTrilha = inserirUsuario("SERVIDOR");
		var outraTrilha = inserirTrilha("Trilha 2", gestor);
		vincular(emOutraTrilha, outraTrilha, true);
		var outroGestor = inserirUsuario("GESTOR");
		inserirTrilha("Trilha 3", outroGestor);

		logarComo(inativo, "SERVIDOR");
		assertEquals(0, repositorioAplicacao.pesquisar(consultar(trilha.toString())).getTotal(), "vínculo inativo");
		logarComo(semVinculo, "SERVIDOR");
		assertEquals(0, repositorioAplicacao.pesquisar(consultar(trilha.toString())).getTotal(), "sem vínculo");
		logarComo(emOutraTrilha, "SERVIDOR");
		assertEquals(0, repositorioAplicacao.pesquisar(consultar(trilha.toString())).getTotal(), "vínculo em outra trilha");
		logarComo(outroGestor, "GESTOR");
		assertEquals(0, repositorioAplicacao.pesquisar(consultar(trilha.toString())).getTotal(), "gestor de outra trilha");
	}

	@Test
	void oPapelDoUsuarioImportaAlemDoVinculo() {
		publicar(trilha, "Inscrições abertas", 0, Optional.empty());
		var professorComVinculo = inserirUsuario("PROFESSOR");
		vincular(professorComVinculo, trilha, true);

		logarComo(professorComVinculo, "PROFESSOR");

		assertEquals(0, repositorioAplicacao.pesquisar(consultar(trilha.toString())).getTotal());
	}

	@Test
	void pesquisaOrdenadaPorDataCrescenteQuandoInformada() {
		publicar(trilha, "Antigo", 0, Optional.empty());
		publicar(trilha, "Recente", 10, Optional.empty());
		logarComo(gestor, "GESTOR");

		var consulta = new AvisoConsulta(Optional.of(AvisoOrdenacao.INSTANTE), Optional.of(false), Optional.empty(),
				Optional.empty(), Optional.of(trilha.toString()));

		assertEquals(List.of("Antigo", "Recente"), conteudos(repositorioAplicacao.pesquisar(consulta).getProjecoes()));
	}

	@Test
	void pesquisaPaginaOsResultadosEInformaOTotal() {
		publicar(trilha, "A", 0, Optional.empty());
		publicar(trilha, "B", 1, Optional.empty());
		publicar(trilha, "C", 2, Optional.empty());
		logarComo(gestor, "GESTOR");

		var primeira = repositorioAplicacao.pesquisar(new AvisoConsulta(Optional.empty(), Optional.empty(),
				Optional.of(0), Optional.of(2), Optional.of(trilha.toString())));
		var segunda = repositorioAplicacao.pesquisar(new AvisoConsulta(Optional.empty(), Optional.empty(),
				Optional.of(1), Optional.of(2), Optional.of(trilha.toString())));

		assertEquals(3, primeira.getTotal());
		assertEquals(List.of("C", "B"), conteudos(primeira.getProjecoes()));
		assertEquals(List.of("A"), conteudos(segunda.getProjecoes()));
	}

	@Test
	void aTrilhaEObrigatoria() {
		logarComo(gestor, "GESTOR");

		var excecao = assertThrows(IllegalArgumentException.class,
				() -> repositorioAplicacao.pesquisar(new AvisoConsulta(Optional.empty(), Optional.empty(),
						Optional.empty(), Optional.empty(), Optional.empty())));

		assertEquals(AvisoAplicacaoRepositorio.TRILHA_OBRIGATORIA, excecao.getMessage());
	}

	@Test
	void identificadoresQueNaoSaoNumerosDevolvemListaVazia() {
		publicar(trilha, "Aviso", 0, Optional.empty());
		logarComo(gestor, "GESTOR");

		assertEquals(0, repositorioAplicacao.pesquisar(consultar("abc")).getTotal());
		usuario = "professor";
		assertEquals(0, repositorioAplicacao.pesquisar(consultar(trilha.toString())).getTotal());
	}
}
