package cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha;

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

public final class MatriculaTrilhaStepDefinitions {
	private final CadastroTrilhaCenario contexto = new CadastroTrilhaCenario();

	private MatriculaTrilha matriculaIncluida;
	private RuntimeException excecaoCapturada;
	private long usuariosAntes;
	private long matriculasAntes;
	private String credencialAnterior;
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
		matriculasAntes = contexto.quantidadeMatriculas();
	}

	@Dado("que a trilha {string} é gerenciada por {string}")
	public void trilhaGerenciada(String trilha, String gestor) {
		contexto.criarTrilha(trilha, gestor);
	}

	@Dado("que o gestor ativo {string} está autenticado")
	public void gestorAtivoAutenticado(String gestor) {
		contexto.autenticarGestor(gestor, true);
	}

	@Dado("que o gestor {string} {string} está autenticado")
	public void gestorComSituacaoAutenticado(String situacao, String gestor) {
		contexto.autenticarGestor(gestor, situacao.equals("ativo"));
	}

	@Dado("que nenhum servidor está cadastrado com CPF {string} nem e-mail {string}")
	public void servidorAindaNaoCadastrado(String cpf, String email) {
		assertFalse(contexto.existePorCpf(cpf));
		assertFalse(contexto.existePorEmail(email));
	}

	@Dado("que já existe conta com perfil {string} e campo {string} {string}")
	public void existeContaComCampo(String perfil, String campo, String valor) {
		var autorizacao = Autorizacao.valueOf(perfil.toUpperCase(Locale.ROOT));
		var cpf = campo.equals("CPF") ? valor : "99999999999";
		var email = campo.equals("e-mail") ? valor : "existente@exemplo.org";
		contexto.adicionarUsuario("existente-" + contexto.quantidadeUsuarios(), "Conta existente", cpf, email,
				autorizacao, true, "hash-existente", false);
	}

	@Dado("que o servidor {string} ainda não possui matrícula na trilha {string}")
	public void servidorSemMatricula(String servidor, String trilha) {
		assertTrue(contexto.matriculaAtiva(servidor, trilha).isEmpty());
	}

	@Dado("que o servidor {string} tem conta com CPF {string} e e-mail {string} e matrícula ativa na trilha {string}")
	public void servidorComContaEMatricula(String servidor, String cpf, String email, String trilha) {
		contexto.adicionarUsuario(servidor, "Servidor cadastrado", cpf, email, Autorizacao.SERVIDOR,
				true, "hash-definitivo", false);
		contexto.adicionarMatricula("matricula1", servidor, trilha, true);
	}

	@Dado("que a conta do servidor {string} foi criada com credencial provisória")
	public void contaServidorComCredencialProvisoria(String identificador) {
		var usuario = contexto.adicionarUsuario(identificador, "Servidor", "88888888888",
				identificador + "@exemplo.org", Autorizacao.SERVIDOR, true, "hash-provisorio", true);
		credencialAnterior = usuario.credencialCodificada();
	}

	@Quando("cadastro o servidor {string} com CPF {string} e e-mail {string} na trilha {string}")
	public void cadastroServidor(String nome, String cpf, String email, String trilha) {
		registrarEstadoAnterior();
		executar(() -> matriculaIncluida = contexto.matriculaTrilhaServico.cadastrarServidor(
				contexto.novaConta(nome, cpf, email, Autorizacao.SERVIDOR),
				new TrilhaDeAprendizagemIdentificador(trilha)));
	}

	@Quando("tento cadastrar o servidor {string} com CPF {string} e e-mail {string} na trilha {string}")
	public void tentoCadastrarServidor(String nome, String cpf, String email, String trilha) {
		cadastroServidor(nome, cpf, email, trilha);
	}

	@Quando("tento cadastrar um servidor com CPF {string} e e-mail {string} na trilha {string}")
	public void tentoCadastrarServidorSemNome(String cpf, String email, String trilha) {
		cadastroServidor("Servidor", cpf, email, trilha);
	}

	@Quando("o servidor entra pela primeira vez e define uma nova credencial")
	public void servidorDefineNovaCredencial() {
		contexto.autenticar("servidor1", List.of(Autorizacao.SERVIDOR.name()));
		executar(() -> contexto.usuarioServico.trocarCredencial(new UsuarioIdentificador("servidor1"), "hash-nova"));
	}

	@Quando("o servidor tenta navegar sem definir uma nova credencial")
	public void servidorTentaNavegarSemTrocarCredencial() {
		podeNavegar = contexto.usuario("servidor1").podeNavegar();
	}

	@Quando("o gestor desativa a matrícula {string}")
	public void gestorDesativaMatricula(String identificador) {
		executar(() -> matriculaIncluida = contexto.matriculaTrilhaServico
				.desativar(new MatriculaTrilhaIdentificador(identificador)));
	}

	@Quando("o gestor tenta reativar a matrícula {string}")
	public void gestorTentaReativarMatricula(String identificador) {
		var matricula = contexto.matricula(identificador);
		executar(() -> contexto.matriculaTrilhaServico.alterar(new MatriculaTrilha(matricula.getIdentificador(),
				matricula.getServidor(), matricula.getTrilha(), true)));
	}

	@Quando("o gestor tenta transferir a matrícula {string} para a trilha {string}")
	public void gestorTentaTransferirMatricula(String identificador, String trilha) {
		var matricula = contexto.matricula(identificador);
		executar(() -> contexto.matriculaTrilhaServico.alterar(new MatriculaTrilha(matricula.getIdentificador(),
				matricula.getServidor(), new TrilhaDeAprendizagemIdentificador(trilha), false)));
	}

	@Quando("o gestor tenta excluir a matrícula {string}")
	public void gestorTentaExcluirMatricula(String identificador) {
		executar(() -> contexto.matriculaTrilhaServico.excluir(new MatriculaTrilhaIdentificador(identificador)));
	}

	@Entao("a conta do servidor é criada com credencial provisória")
	public void contaServidorCriada() {
		assertNull(excecaoCapturada);
		assertNotNull(matriculaIncluida);
		var usuario = contexto.usuario(matriculaIncluida.getServidor().toString());
		assertNotNull(usuario);
		assertEquals(Autorizacao.SERVIDOR, usuario.getPerfil());
		assertTrue(usuario.isAtivo());
		assertTrue(usuario.isAlteracaoCredencialPendente());
	}

	@Entao("uma matrícula ativa do servidor na trilha {string} é criada")
	public void matriculaAtivaCriada(String trilha) {
		assertNull(excecaoCapturada);
		assertNotNull(matriculaIncluida);
		assertTrue(matriculaIncluida.isAtiva());
		assertEquals(trilha, matriculaIncluida.getTrilha().toString());
		assertTrue(contexto.matriculaAtiva(matriculaIncluida.getServidor().toString(), trilha).isPresent());
	}

	@Entao("nenhuma conta ou matrícula de servidor é criada")
	public void nenhumaContaOuMatriculaCriada() {
		assertEquals(usuariosAntes, contexto.quantidadeUsuarios());
		assertEquals(matriculasAntes, contexto.quantidadeMatriculas());
	}

	@Entao("nenhuma matrícula de servidor é criada")
	public void nenhumaMatriculaDeServidorCriada() {
		assertEquals(matriculasAntes, contexto.quantidadeMatriculas());
	}

	@Entao("o cadastro é rejeitado por falta de autorização")
	public void cadastroRejeitadoPorFaltaDeAutorizacao() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
	}

	@Entao("o cadastro é rejeitado por duplicidade de {string}")
	public void cadastroRejeitadoPorDuplicidade(String campo) {
		assertInstanceOf(AgregadoExistenteExcecao.class, excecaoCapturada);
		var mensagem = campo.equals("CPF") ? UsuarioServico.CPF_EXISTENTE_MODELO
				: UsuarioServico.EMAIL_EXISTENTE_MODELO;
		var valor = campo.equals("CPF") ? "55555555555" : "duplicado@exemplo.org";
		assertEquals(String.format(mensagem, valor), excecaoCapturada.getMessage());
	}

	@Entao("o cadastro é rejeitado por identidade duplicada")
	public void operacaoRejeitadaPorIdentidadeDuplicada() {
		assertInstanceOf(AgregadoExistenteExcecao.class, excecaoCapturada);
	}

	@Entao("o servidor {string} continua com apenas uma matrícula ativa na trilha {string}")
	public void servidorContinuaComUmaMatricula(String servidor, String trilha) {
		assertEquals(1, contexto.quantidadeMatriculasAtivas(servidor, trilha));
	}

	@Entao("a matrícula {string} fica inativa")
	public void matriculaFicaInativa(String identificador) {
		assertNull(excecaoCapturada);
		assertFalse(contexto.matricula(identificador).isAtiva());
	}

	@Entao("a matrícula {string} continua registrada")
	public void matriculaContinuaRegistrada(String identificador) {
		assertNotNull(contexto.matricula(identificador));
	}

	@Entao("a matrícula {string} continua ativa")
	public void matriculaContinuaAtiva(String identificador) {
		assertTrue(contexto.matricula(identificador).isAtiva());
	}

	@Entao("a alteração da matrícula é rejeitada")
	public void alteracaoDaMatriculaRejeitada() {
		assertInstanceOf(IllegalArgumentException.class, excecaoCapturada);
	}

	@Entao("a exclusão da matrícula é rejeitada por falta de autorização")
	public void exclusaoDaMatriculaRejeitada() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
	}

	@Entao("a credencial provisória do servidor deixa de ser válida")
	public void credencialProvisoriaDoServidorSubstituida() {
		var usuario = contexto.usuario("servidor1");
		assertNotNull(usuario);
		assertFalse(usuario.isAlteracaoCredencialPendente());
		assertFalse(credencialAnterior.equals(usuario.credencialCodificada()));
	}

	@Entao("a navegação do servidor é liberada")
	public void navegacaoDoServidorLiberada() {
		assertTrue(contexto.usuario("servidor1").podeNavegar());
	}

	@Entao("a navegação do servidor é bloqueada")
	public void navegacaoDoServidorBloqueada() {
		assertFalse(podeNavegar);
	}

	@Entao("a conta do servidor continua marcada para troca obrigatória de credencial")
	public void contaDoServidorContinuaMarcadaParaTroca() {
		assertTrue(contexto.usuario("servidor1").isAlteracaoCredencialPendente());
	}
}
