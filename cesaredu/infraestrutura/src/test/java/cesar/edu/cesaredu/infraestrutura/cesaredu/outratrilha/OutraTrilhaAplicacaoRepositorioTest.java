package cesar.edu.cesaredu.infraestrutura.cesaredu.outratrilha;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import cesar.edu.cesaredu.aplicacao.cesaredu.outratrilha.OutraTrilhaProjecao;
import cesar.edu.cesaredu.aplicacao.cesaredu.outratrilha.SituacaoDoPedido;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import jakarta.persistence.EntityManager;

@DataJpaTest
class OutraTrilhaAplicacaoRepositorioTest {
	private static final AtomicInteger CPF = new AtomicInteger(20000);

	@Autowired
	private OutraTrilhaJpaRepositorio repositorioJpa;

	@Autowired
	private EntityManager entityManager;

	private OutraTrilhaAplicacaoRepositorio repositorio;
	private Long gestor;
	private Long servidor;
	private Long outroServidor;

	@BeforeEach
	void preparar() {
		repositorio = new OutraTrilhaAplicacaoRepositorio(repositorioJpa);
		gestor = inserirUsuario("gestor1", "GESTOR");
		servidor = inserirUsuario("servidor1", "SERVIDOR");
		outroServidor = inserirUsuario("servidor2", "SERVIDOR");
	}

	// Os construtores das entidades da ERIC-F2 e da ERIC-F3 não são públicos, por isso os dados entram por SQL.
	private Long inserirUsuario(String login, String perfil) {
		entityManager.createNativeQuery("insert into USU_USUARIO (USU_NOME, USU_CPF, USU_EMAIL_CONTATO, USU_PERFIL, "
				+ "USU_ATIVO, USU_CREDENCIAL_CODIFICADA, USU_ALTERACAO_CREDENCIAL_PENDENTE) "
				+ "values (?, ?, ?, ?, true, 'hash', false)").setParameter(1, "Usuário " + login)
				.setParameter(2, String.format("%011d", CPF.incrementAndGet())).setParameter(3, login + "@exemplo.org")
				.setParameter(4, perfil).executeUpdate();
		return ultimo("USU_ID", "USU_USUARIO");
	}

	private Long inserirTrilha(String nome) {
		entityManager.createNativeQuery("insert into TDA_TRILHA_APRENDIZAGEM (TDA_NOME, USU_ID) values (?, ?)")
				.setParameter(1, nome).setParameter(2, gestor).executeUpdate();
		return ultimo("TDA_ID", "TDA_TRILHA_APRENDIZAGEM");
	}

	private void inserirMatricula(Long usuario, Long trilha, boolean ativa) {
		entityManager.createNativeQuery("insert into MTR_MATRICULA_TRILHA (USU_ID, TDA_ID, MTR_ATIVA) values (?, ?, ?)")
				.setParameter(1, usuario).setParameter(2, trilha).setParameter(3, ativa).executeUpdate();
	}

	private void inserirPedido(Long usuario, Long trilha, String situacao) {
		entityManager.createNativeQuery("insert into SAT_SOLICITACAO_ACESSO_TRILHA (USU_ID, TDA_ID, SAT_JUSTIFICATIVA, "
				+ "SAT_SITUACAO, SAT_PARECER) values (?, ?, 'Solicito acesso à trilha', ?, ?)")
				.setParameter(1, usuario).setParameter(2, trilha).setParameter(3, situacao)
				.setParameter(4, "REJEITADA".equals(situacao) ? "Parecer com mais de dez caracteres" : null)
				.executeUpdate();
	}

	private Long ultimo(String coluna, String tabela) {
		return Long.valueOf(entityManager.createNativeQuery("select max(" + coluna + ") from " + tabela)
				.getSingleResult().toString());
	}

	private List<OutraTrilhaProjecao> listar(Long usuario) {
		return repositorio.listarParaServidor(new UsuarioIdentificador(usuario.toString()));
	}

	private static List<String> nomes(List<OutraTrilhaProjecao> trilhas) {
		return trilhas.stream().map(OutraTrilhaProjecao::getNome).toList();
	}

	private static SituacaoDoPedido situacaoDe(List<OutraTrilhaProjecao> trilhas, String nome) {
		return trilhas.stream().filter(t -> t.getNome().equals(nome)).findFirst().orElseThrow().getSituacaoDoPedido();
	}

	@Test
	void listaAsTrilhasPorNomeComoDisponiveis() {
		inserirTrilha("Saúde");
		inserirTrilha("Educação");

		var trilhas = listar(servidor);

		assertEquals(List.of("Educação", "Saúde"), nomes(trilhas));
		assertTrue(trilhas.stream().allMatch(t -> t.getSituacaoDoPedido() == SituacaoDoPedido.DISPONIVEL));
	}

	@Test
	void trilhaComMatriculaAtivaNaoApareceMasComMatriculaInativaSim() {
		var gestaoPublica = inserirTrilha("Gestão Pública");
		var saude = inserirTrilha("Saúde");
		inserirMatricula(servidor, gestaoPublica, true);
		inserirMatricula(servidor, saude, false);

		assertEquals(List.of("Saúde"), nomes(listar(servidor)));
	}

	@Test
	void marcaOPedidoPendenteEORejeitado() {
		var saude = inserirTrilha("Saúde");
		var educacao = inserirTrilha("Educação");
		inserirTrilha("Mobilidade");
		inserirPedido(servidor, saude, "PENDENTE");
		inserirPedido(servidor, educacao, "REJEITADA");

		var trilhas = listar(servidor);

		assertEquals(SituacaoDoPedido.PENDENTE, situacaoDe(trilhas, "Saúde"));
		assertEquals(SituacaoDoPedido.REJEITADA, situacaoDe(trilhas, "Educação"));
		assertEquals(SituacaoDoPedido.DISPONIVEL, situacaoDe(trilhas, "Mobilidade"));
	}

	@Test
	void pedidoPendenteVenceUmRejeitadoAntigoEPedidoAprovadoSemMatriculaLiberaATrilha() {
		var saude = inserirTrilha("Saúde");
		var educacao = inserirTrilha("Educação");
		inserirPedido(servidor, saude, "REJEITADA");
		inserirPedido(servidor, saude, "PENDENTE");
		inserirPedido(servidor, educacao, "APROVADA");

		var trilhas = listar(servidor);

		assertEquals(SituacaoDoPedido.PENDENTE, situacaoDe(trilhas, "Saúde"));
		assertEquals(SituacaoDoPedido.DISPONIVEL, situacaoDe(trilhas, "Educação"));
	}

	@Test
	void pedidosEMatriculasDeOutroServidorNaoInterferem() {
		var saude = inserirTrilha("Saúde");
		var educacao = inserirTrilha("Educação");
		inserirPedido(outroServidor, saude, "PENDENTE");
		inserirMatricula(outroServidor, educacao, true);

		var trilhas = listar(servidor);

		assertEquals(List.of("Educação", "Saúde"), nomes(trilhas));
		assertTrue(trilhas.stream().allMatch(t -> t.getSituacaoDoPedido() == SituacaoDoPedido.DISPONIVEL));
	}

	@Test
	void semTrilhasOuComIdentificadorNaoNumericoDevolveListaVazia() {
		assertTrue(listar(servidor).isEmpty());
		assertTrue(repositorio.listarParaServidor(new UsuarioIdentificador("abc")).isEmpty());
	}
}
