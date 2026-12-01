package cesar.edu.cesaredu.dominio.cesaredu.aviso;

import java.time.Clock;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.dominio.cesaredu.aviso.spi.IAvisoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha.spi.IMatriculaTrilhaRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.AcessoGestorTrilha;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.spi.ITrilhaDeAprendizagemRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

/**
 * Avisos do gestor para os alunos da trilha (MIRCIO-F3). Só o gestor responsável pela trilha publica, edita e exclui
 * (RN1); só ele e os alunos com vínculo ativo na trilha leem o feed (RN3).
 */
public final class AvisoServico extends AgregadoServicoAbstrato<AvisoIdentificador, Aviso, AgregadoAutorizacoes<Aviso>> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe aviso com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe aviso com o identificador %s";
	public static final String IDENTIFICADOR_INFORMADO = "O identificador do aviso é gerado na inclusão";
	public static final String AUTOR_DIFERENTE = "O gestor do aviso deve ser o usuário autenticado";
	public static final String TRILHA_INEXISTENTE_MODELO = "Não existe trilha com o identificador %s";
	public static final String SEM_RESPONSAVEL = "Somente o gestor responsável pela trilha gerencia os avisos dela";
	public static final String SEM_VINCULO_ATIVO = "O usuário não possui vínculo ativo com a trilha";
	public static final String AVISO_IMUTAVEL = "A trilha e o gestor do aviso não podem ser alterados";

	private final IAvisoRepositorio repositorio;
	private final ITrilhaDeAprendizagemRepositorio trilhaRepositorio;
	private final AcessoGestorTrilha acessoGestorTrilha;
	private final IMatriculaTrilhaRepositorio matriculaRepositorio;
	private final Clock relogio;

	public AvisoServico(ISegurancaServico segurancaServico, IAvisoRepositorio repositorio,
			ITrilhaDeAprendizagemRepositorio trilhaRepositorio, AcessoGestorTrilha acessoGestorTrilha,
			IMatriculaTrilhaRepositorio matriculaRepositorio, Clock relogio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);

		this.repositorio = Objects.requireNonNull(repositorio);
		this.trilhaRepositorio = Objects.requireNonNull(trilhaRepositorio);
		this.acessoGestorTrilha = Objects.requireNonNull(acessoGestorTrilha);
		this.matriculaRepositorio = Objects.requireNonNull(matriculaRepositorio);
		this.relogio = Objects.requireNonNull(relogio);
	}

	private boolean servidor() {
		return getSegurancaServico().possuiAutorizacao(Autorizacao.SERVIDOR.name());
	}

	private UsuarioIdentificador usuario() {
		return new UsuarioIdentificador(getSegurancaServico().getUsuario());
	}

	/** RN3: o aluno com vínculo ativo na trilha. */
	private boolean vinculoAtivo(TrilhaDeAprendizagemIdentificador trilha) {
		return servidor() && matriculaRepositorio.existeAtivaPorServidorETrilha(usuario(), trilha);
	}

	/** RN3: leem o gestor responsável pela trilha e os alunos com vínculo ativo nela. */
	private boolean podeLer(TrilhaDeAprendizagemIdentificador trilha) {
		return acessoGestorTrilha.responsavel(trilha) || vinculoAtivo(trilha);
	}

	/** RN3: só o gestor responsável pela trilha e os alunos com vínculo ativo nela leem os avisos dela. */
	public void validarLeitura(TrilhaDeAprendizagemIdentificador trilha) {
		Objects.requireNonNull(trilha);

		if (!podeLer(trilha)) {
			throw new NaoAutorizadoExcecao(SEM_VINCULO_ATIVO);
		}
	}

	/** RN3: o feed da trilha, do aviso mais recente ao mais antigo, só para quem pode ler. */
	public FeedDeAvisos feed(TrilhaDeAprendizagemIdentificador trilha) {
		validarLeitura(trilha);
		return new FeedDeAvisos(trilha, repositorio.listarPorTrilha(trilha));
	}

	/**
	 * Só o gestor publica. Com o identificador do aviso: edita e exclui o gestor responsável pela trilha dele (RN1), e
	 * lê quem pode ler o feed (RN3).
	 */
	@Override
	public AgregadoAutorizacoes<Aviso> criarAutorizacoes(Optional<AvisoIdentificador> identificador) {
		Objects.requireNonNull(identificador);

		var gestor = acessoGestorTrilha.gestorAtivo();
		if (identificador.isEmpty()) {
			return new AgregadoAutorizacoes<>(gestor, gestor || servidor(), false, false);
		}
		var id = identificador.get();
		if (!repositorio.existePorIdentificador(id)) {
			return new AgregadoAutorizacoes<>(gestor, false, false, false);
		}
		var trilha = repositorio.buscarPorIdentificador(id).getTrilha();
		var responsavel = acessoGestorTrilha.responsavel(trilha);
		return new AgregadoAutorizacoes<>(gestor, responsavel || vinculoAtivo(trilha), responsavel, responsavel);
	}

	/** A data de publicação é definida aqui, e não pelo cliente. */
	@Override
	public Aviso incluir(Aviso aviso) {
		Objects.requireNonNull(aviso);

		return super.incluir(aviso.publicadoEm(relogio.instant()));
	}

	@Override
	protected void validarInclusao(Aviso aviso) {
		Objects.requireNonNull(aviso);

		Validate.isTrue(aviso.getIdentificador().isEmpty(), IDENTIFICADOR_INFORMADO);
		Validate.isTrue(aviso.getGestor().equals(usuario()), AUTOR_DIFERENTE);
		validarExistencia(trilhaRepositorio::existePorIdentificador, aviso.getTrilha(), TRILHA_INEXISTENTE_MODELO);
		if (!acessoGestorTrilha.responsavel(aviso.getTrilha())) {
			throw new NaoAutorizadoExcecao(SEM_RESPONSAVEL);
		}
	}

	/** Só o conteúdo muda: o aviso passa a ser "editado", com a data da atualização (RN4). */
	@Override
	public void alterar(Aviso aviso) {
		Objects.requireNonNull(aviso);

		var identificador = aviso.getIdentificador().orElseThrow();
		validarAutorizacao(Optional.of(identificador), AgregadoAutorizacoes::getAlterar);
		validarExistencia(identificador);
		var atual = repositorio.buscarPorIdentificador(identificador);
		Validate.isTrue(atual.getTrilha().equals(aviso.getTrilha()) && atual.getGestor().equals(aviso.getGestor()),
				AVISO_IMUTAVEL);
		super.alterar(atual.editar(aviso.getConteudo(), relogio.instant()));
	}
}
