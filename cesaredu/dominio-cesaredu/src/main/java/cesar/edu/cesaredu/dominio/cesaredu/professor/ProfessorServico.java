package cesar.edu.cesaredu.dominio.cesaredu.professor;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.dominio.cesaredu.professor.spi.IProfessorRepositorio;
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

public final class ProfessorServico
		extends AgregadoServicoAbstrato<ProfessorIdentificador, Professor, AgregadoAutorizacoes<Professor>> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe vínculo de professor com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe vínculo de professor com o identificador %s";
	public static final String USUARIO_SEM_PERFIL_PROFESSOR = "A conta vinculada deve ter perfil PROFESSOR e estar ativa";
	public static final String VINCULO_DE_OUTRO_GESTOR = "Somente o gestor ativo da trilha pode cadastrar professor";

	private final IProfessorRepositorio repositorio;
	private final IUsuarioRepositorio usuarioRepositorio;
	private final AcessoGestorTrilha acessoGestorTrilha;
	private final UsuarioServico usuarioServico;

	public ProfessorServico(ISegurancaServico segurancaServico, IProfessorRepositorio repositorio,
			IUsuarioRepositorio usuarioRepositorio, AcessoGestorTrilha acessoGestorTrilha,
			UsuarioServico usuarioServico) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.usuarioRepositorio = Objects.requireNonNull(usuarioRepositorio);
		this.acessoGestorTrilha = Objects.requireNonNull(acessoGestorTrilha);
		this.usuarioServico = Objects.requireNonNull(usuarioServico);
	}

	private boolean responsavel(ProfessorIdentificador identificador) {
		return repositorio.existePorIdentificador(identificador)
				&& acessoGestorTrilha.responsavel(repositorio.buscarPorIdentificador(identificador).getTrilha());
	}

	@Override
	public AgregadoAutorizacoes<Professor> criarAutorizacoes(Optional<ProfessorIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var incluir = acessoGestorTrilha.gestorAtivo();
		var gerenciar = identificador.map(this::responsavel).orElse(incluir);
		return new AgregadoAutorizacoes<>(incluir, gerenciar, false, false);
	}

	@Override
	protected void validarInclusao(Professor professor) {
		Objects.requireNonNull(professor);
		Validate.isTrue(professor.getIdentificador().isEmpty(),
				"O identificador do vínculo de professor é gerado na inclusão");
		if (!acessoGestorTrilha.responsavel(professor.getTrilha())) {
			throw new NaoAutorizadoExcecao(VINCULO_DE_OUTRO_GESTOR);
		}
	}

	@Override
	protected void validarInclusaoAlteracao(Professor professor) {
		Objects.requireNonNull(professor);
		var usuario = professor.getUsuario();
		validarExistencia(usuarioRepositorio::existePorIdentificador, usuario,
				UsuarioServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		var conta = usuarioRepositorio.buscarPorIdentificador(usuario);
		Validate.isTrue(conta.getPerfil() == Autorizacao.PROFESSOR && conta.isAtivo(), USUARIO_SEM_PERFIL_PROFESSOR);
		validarInexistencia(identificador -> repositorio.existePorUsuario(identificador,
				professor.getIdentificador()), usuario,
				"O usuário %s já está vinculado a uma trilha como professor");
	}

	public Professor cadastrar(Usuario usuario, TrilhaDeAprendizagemIdentificador trilha) {
		Objects.requireNonNull(usuario);
		Objects.requireNonNull(trilha);
		Validate.isTrue(usuario.getPerfil() == Autorizacao.PROFESSOR, USUARIO_SEM_PERFIL_PROFESSOR);
		if (!acessoGestorTrilha.responsavel(trilha)) {
			throw new NaoAutorizadoExcecao(VINCULO_DE_OUTRO_GESTOR);
		}
		var conta = usuarioServico.incluir(usuario);
		return incluir(new Professor(Optional.empty(), conta.getIdentificador().orElseThrow(), trilha));
	}
}
