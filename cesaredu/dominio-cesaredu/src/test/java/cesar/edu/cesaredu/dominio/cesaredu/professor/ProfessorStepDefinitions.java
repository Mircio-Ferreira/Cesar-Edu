package cesar.edu.cesaredu.dominio.cesaredu.professor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Locale;

import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.dominio.cesaredu.CadastroTrilhaCenario;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioServico;
import dev.sauloaraujo.d5.framework.dominio.AgregadoExistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

public final class ProfessorStepDefinitions {
	private final CadastroTrilhaCenario contexto = new CadastroTrilhaCenario();

	private Professor professorIncluido;
	private Professor professorEncontrado;
	private String credencialAnterior;
	private RuntimeException excecaoCapturada;
	private long usuariosAntes;
	private long professoresAntes;
	private boolean podeNavegar;

	private void executar(Runnable acao) {
		try {
			acao.run();
			excecaoCapturada = null;
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}

	private void registrarEstadoAnterior() {
		usuariosAntes = contexto.quantidadeUsuarios();
		professoresAntes = contexto.quantidadeProfessores();
	}

	@Dado("que existe a trilha {string} gerenciada pelo gestor ativo {string}")
	public void existeTrilhaGerenciada(String trilha, String gestor) {
		contexto.criarTrilha(trilha, gestor);
	}

	@Dado("que sou o gestor ativo {string}")
	public void souGestorAtivo(String gestor) {
		contexto.autenticarGestor(gestor, true);
	}

	@Dado("que sou o gestor {string} {string}")
	public void souGestorComSituacao(String situacao, String gestor) {
		contexto.autenticarGestor(gestor, situacao.equals("ativo"));
	}

	@Dado("que não existe conta com o CPF {string} nem o e-mail {string}")
	public void contaNaoExiste(String cpf, String email) {
		assertFalse(contexto.existePorCpf(cpf));
		assertFalse(contexto.existePorEmail(email));
	}

	@Dado("que já existe uma conta de perfil {string} com campo {string} {string}")
	public void existeContaDePerfilComCampo(String perfil, String campo, String valor) {
		var autorizacao = Autorizacao.valueOf(perfil.toUpperCase(Locale.ROOT));
		var cpf = campo.equals("CPF") ? valor : "99999999999";
		var email = campo.equals("e-mail") ? valor : "existente@exemplo.org";
		contexto.adicionarUsuario("existente-" + contexto.quantidadeUsuarios(), "Conta existente", cpf, email,
				autorizacao, true, "hash-existente", false);
	}

	@Dado("que a conta do professor {string} foi criada com credencial provisória")
	public void contaProfessorComCredencialProvisoria(String identificador) {
		var usuario = contexto.adicionarUsuario(identificador, "Professor", "88888888888",
				identificador + "@exemplo.org", Autorizacao.PROFESSOR, true, "hash-provisorio", true);
		credencialAnterior = usuario.credencialCodificada();
	}

	@Dado("que o professor {string} está vinculado à trilha {string}")
	public void professorVinculado(String usuario, String trilha) {
		contexto.autenticarGestor("gestor1", true);
		contexto.adicionarUsuario(usuario, "Professor vinculado", "77777777777", usuario + "@exemplo.org",
				Autorizacao.PROFESSOR, true, "hash-definitivo", false);
		contexto.adicionarVinculo("link1", usuario, trilha);
	}

	@Quando("cadastro o professor {string} com CPF {string} e e-mail {string} na trilha {string}")
	public void cadastroProfessor(String nome, String cpf, String email, String trilha) {
		registrarEstadoAnterior();
		executar(() -> professorIncluido = contexto.professorServico.cadastrar(
				contexto.novaConta(nome, cpf, email, Autorizacao.PROFESSOR),
				new TrilhaDeAprendizagemIdentificador(trilha)));
	}

	@Quando("tento cadastrar o professor {string} com CPF {string} e e-mail {string} na trilha {string}")
	public void tentoCadastrarProfessor(String nome, String cpf, String email, String trilha) {
		cadastroProfessor(nome, cpf, email, trilha);
	}

	@Quando("tento cadastrar um professor com CPF {string} e e-mail {string} na trilha {string}")
	public void tentoCadastrarProfessorSemNome(String cpf, String email, String trilha) {
		cadastroProfessor("Professor", cpf, email, trilha);
	}

	@Quando("o professor entra pela primeira vez e define uma nova credencial")
	public void professorDefineNovaCredencial() {
		contexto.autenticar("professor1", List.of(Autorizacao.PROFESSOR.name()));
		executar(() -> contexto.usuarioServico.trocarCredencial(new UsuarioIdentificador("professor1"), "hash-nova"));
	}

	@Quando("o professor tenta navegar sem definir uma nova credencial")
	public void professorTentaNavegarSemTrocarCredencial() {
		podeNavegar = contexto.usuario("professor1").podeNavegar();
	}

	@Quando("consulto o vínculo do professor {string}")
	public void consultoVinculo(String usuario) {
		var vinculo = contexto.vinculoDoUsuario(usuario).orElseThrow();
		executar(() -> professorEncontrado = contexto.professorServico
				.buscar(vinculo.getIdentificador().orElseThrow()));
	}

	@Quando("tento {word} o vínculo do professor {string}")
	public void tentoAlterarOuExcluirVinculo(String operacao, String usuario) {
		var vinculo = contexto.vinculoDoUsuario(usuario).orElseThrow();
		executar(() -> {
			if (operacao.equals("alterar")) {
				contexto.professorServico.alterar(new Professor(vinculo.getIdentificador(), vinculo.getUsuario(),
						new TrilhaDeAprendizagemIdentificador("20")));
			} else {
				contexto.professorServico.excluir(vinculo.getIdentificador().orElseThrow());
			}
		});
	}

	@Entao("a conta do professor é criada")
	public void contaProfessorCriada() {
		assertNull(excecaoCapturada);
		assertNotNull(professorIncluido);
		var usuario = contexto.usuario(professorIncluido.getUsuario().toString());
		assertNotNull(usuario);
		assertEquals(Autorizacao.PROFESSOR, usuario.getPerfil());
		assertTrue(usuario.isAtivo());
		assertTrue(usuario.isAlteracaoCredencialPendente());
	}

	@Entao("o vínculo permanente com a trilha {string} é criado")
	public void vinculoPermanenteCriado(String trilha) {
		assertNotNull(professorIncluido);
		assertTrue(professorIncluido.getIdentificador().isPresent());
		assertEquals(trilha, professorIncluido.getTrilha().toString());
	}

	@Entao("a inclusão é rejeitada por falta de autorização")
	public void operacaoRejeitadaPorFaltaDeAutorizacao() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
	}

	@Entao("nenhuma conta ou vínculo de professor é criado")
	public void nenhumaContaOuVinculoCriado() {
		assertEquals(usuariosAntes, contexto.quantidadeUsuarios());
		assertEquals(professoresAntes, contexto.quantidadeProfessores());
	}

	@Entao("a operação é rejeitada por duplicidade de {string}")
	public void operacaoRejeitadaPorDuplicidade(String campo) {
		assertInstanceOf(AgregadoExistenteExcecao.class, excecaoCapturada);
		var mensagem = campo.equals("CPF") ? UsuarioServico.CPF_EXISTENTE_MODELO
				: UsuarioServico.EMAIL_EXISTENTE_MODELO;
		var valor = campo.equals("CPF") ? "33333333333" : "duplicado@exemplo.org";
		assertEquals(String.format(mensagem, valor), excecaoCapturada.getMessage());
	}

	@Entao("a credencial provisória deixa de ser válida")
	public void credencialProvisoriaSubstituida() {
		var usuario = contexto.usuario("professor1");
		assertNotNull(usuario);
		assertFalse(usuario.isAlteracaoCredencialPendente());
		assertFalse(credencialAnterior.equals(usuario.credencialCodificada()));
	}

	@Entao("a navegação é liberada")
	public void navegacaoLiberada() {
		assertTrue(contexto.usuario("professor1").podeNavegar());
	}

	@Entao("a navegação é bloqueada")
	public void navegacaoBloqueada() {
		assertFalse(podeNavegar);
	}

	@Entao("a conta continua marcada para troca obrigatória de credencial")
	public void contaContinuaMarcadaParaTroca() {
		assertTrue(contexto.usuario("professor1").isAlteracaoCredencialPendente());
	}

	@Entao("a trilha associada é {string}")
	public void trilhaAssociada(String trilha) {
		assertNull(excecaoCapturada);
		assertNotNull(professorEncontrado);
		assertEquals(trilha, professorEncontrado.getTrilha().toString());
	}

	@Entao("a operação é rejeitada porque o vínculo é permanente")
	public void operacaoRejeitadaPorqueVinculoPermanente() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
	}

	@Entao("o professor {string} continua vinculado à trilha {string}")
	public void professorContinuaVinculado(String usuario, String trilha) {
		var vinculo = contexto.vinculoDoUsuario(usuario).orElseThrow();
		assertEquals(trilha, vinculo.getTrilha().toString());
	}
}
