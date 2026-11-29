package cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha.spi.IMatriculaTrilhaRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.AcessoGestorTrilha;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.Usuario;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioServico;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.spi.IUsuarioRepositorio;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

public final class MatriculaTrilhaServico extends
		AgregadoServicoAbstrato<MatriculaTrilhaIdentificador, MatriculaTrilha, AgregadoAutorizacoes<MatriculaTrilha>> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe matrícula de trilha com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe matrícula de trilha com o identificador %s";
	public static final String SERVIDOR_INVALIDO = "A matrícula deve pertencer a uma conta ativa de perfil SERVIDOR";
	public static final String TRILHA_DE_OUTRO_GESTOR = "Somente o gestor ativo da trilha pode matricular servidor";
	public static final String MATRICULA_ATIVA_EXISTENTE = "O servidor %s já possui matrícula ativa na trilha %s";
	public static final String MATRICULA_SOMENTE_DESATIVACAO = "A matrícula só pode ser desativada, sem alterar seus vínculos";

	private final IMatriculaTrilhaRepositorio repositorio;
	private final IUsuarioRepositorio usuarioRepositorio;
	private final AcessoGestorTrilha acessoGestorTrilha;
	private final UsuarioServico usuarioServico;

	public MatriculaTrilhaServico(ISegurancaServico segurancaServico, IMatriculaTrilhaRepositorio repositorio,
			IUsuarioRepositorio usuarioRepositorio, AcessoGestorTrilha acessoGestorTrilha,
			UsuarioServico usuarioServico) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.usuarioRepositorio = Objects.requireNonNull(usuarioRepositorio);
		this.acessoGestorTrilha = Objects.requireNonNull(acessoGestorTrilha);
		this.usuarioServico = Objects.requireNonNull(usuarioServico);
	}

	private boolean responsavel(MatriculaTrilhaIdentificador identificador) {
		return repositorio.existePorIdentificador(identificador)
				&& acessoGestorTrilha.responsavel(repositorio.buscarPorIdentificador(identificador).getTrilha());
	}

	@Override
	public AgregadoAutorizacoes<MatriculaTrilha> criarAutorizacoes(
			Optional<MatriculaTrilhaIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var incluir = acessoGestorTrilha.gestorAtivo();
		var gerenciar = identificador.map(this::responsavel).orElse(incluir);
		return new AgregadoAutorizacoes<>(incluir, gerenciar, gerenciar, false);
	}

	@Override
	protected void validarInclusao(MatriculaTrilha matricula) {
		Objects.requireNonNull(matricula);
		Validate.isTrue(matricula.getIdentificador().isEmpty(),
				"O identificador da matrícula da trilha é gerado na inclusão");
		Validate.isTrue(matricula.isAtiva(), "A matrícula criada deve estar ativa");
		if (!acessoGestorTrilha.responsavel(matricula.getTrilha())) {
			throw new NaoAutorizadoExcecao(TRILHA_DE_OUTRO_GESTOR);
		}
	}

	@Override
	protected void validarInclusaoAlteracao(MatriculaTrilha matricula) {
		Objects.requireNonNull(matricula);
		if (matricula.getIdentificador().isEmpty()) {
			Validate.isTrue(matricula.isAtiva(), "A matrícula criada deve estar ativa");
			validarInexistencia(servidorId -> repositorio.existeAtivaPorServidorETrilha(servidorId,
					matricula.getTrilha()), matricula.getServidor(), MATRICULA_ATIVA_EXISTENTE);
		} else {
			var atual = repositorio.buscarPorIdentificador(matricula.getIdentificador().orElseThrow());
			Validate.isTrue(atual.isAtiva() && !matricula.isAtiva()
					&& atual.getServidor().equals(matricula.getServidor())
					&& atual.getTrilha().equals(matricula.getTrilha()), MATRICULA_SOMENTE_DESATIVACAO);
		}
		var servidor = matricula.getServidor();
		validarExistencia(usuarioRepositorio::existePorIdentificador, servidor,
				UsuarioServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		var conta = usuarioRepositorio.buscarPorIdentificador(servidor);
		Validate.isTrue(conta.getPerfil() == Autorizacao.SERVIDOR && conta.isAtivo(), SERVIDOR_INVALIDO);
	}

	public MatriculaTrilha matricular(UsuarioIdentificador servidor, TrilhaDeAprendizagemIdentificador trilha) {
		Objects.requireNonNull(servidor);
		Objects.requireNonNull(trilha);
		return incluir(new MatriculaTrilha(Optional.empty(), servidor, trilha, true));
	}

	public MatriculaTrilha desativar(MatriculaTrilhaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		var atual = buscar(identificador);
		Validate.isTrue(atual.isAtiva(), "A matrícula já está inativa");
		var desativada = new MatriculaTrilha(atual.getIdentificador(), atual.getServidor(), atual.getTrilha(), false);
		alterar(desativada);
		return desativada;
	}

	public MatriculaTrilha cadastrarServidor(Usuario servidor, TrilhaDeAprendizagemIdentificador trilha) {
		Objects.requireNonNull(servidor);
		Objects.requireNonNull(trilha);
		Validate.isTrue(servidor.getPerfil() == Autorizacao.SERVIDOR && servidor.isAtivo(), SERVIDOR_INVALIDO);
		if (!acessoGestorTrilha.responsavel(trilha)) {
			throw new NaoAutorizadoExcecao(TRILHA_DE_OUTRO_GESTOR);
		}
		var conta = usuarioServico.incluir(servidor);
		return matricular(conta.getIdentificador().orElseThrow(), trilha);
	}
}
