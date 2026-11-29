package cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.dominio.cesaredu.evento.PublicadorDeEventos;
import cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha.MatriculaTrilhaServico;
import cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha.spi.IMatriculaTrilhaRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.notificacao.SolicitacaoRegistrada;
import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.spi.ISolicitacaoAcessoTrilhaRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.AcessoGestorTrilha;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.spi.ITrilhaDeAprendizagemRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioServico;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.spi.IUsuarioRepositorio;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

public final class SolicitacaoAcessoTrilhaServico extends AgregadoServicoAbstrato<
		SolicitacaoAcessoTrilhaIdentificador, SolicitacaoAcessoTrilha, AgregadoAutorizacoes<SolicitacaoAcessoTrilha>> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe solicitação de acesso com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe solicitação de acesso com o identificador %s";
	public static final String SOMENTE_SERVIDOR_SOLICITA = "Somente servidor ativo pode solicitar acesso a outra trilha";
	public static final String SOMENTE_GESTOR_ANALISA = "Somente o gestor ativo responsável pode analisar a solicitação";
	public static final String SOLICITACAO_PENDENTE_EXISTENTE = "Já existe solicitação pendente para o servidor %s";
	public static final String MATRICULA_ATIVA_EXISTENTE = "O servidor %s já possui matrícula ativa na trilha solicitada";

	private final ISolicitacaoAcessoTrilhaRepositorio repositorio;
	private final IUsuarioRepositorio usuarioRepositorio;
	private final ITrilhaDeAprendizagemRepositorio trilhaRepositorio;
	private final IMatriculaTrilhaRepositorio matriculaRepositorio;
	private final AcessoGestorTrilha acessoGestorTrilha;
	private final MatriculaTrilhaServico matriculaTrilhaServico;
	private final PublicadorDeEventos publicadorDeEventos;
	private final Clock relogio;

	/**
	 * Construtor sem eventos: nenhum observador é avisado da solicitação. Mantido para quem não precisa do Observer
	 * (os testes da ERIC-F3).
	 */
	public SolicitacaoAcessoTrilhaServico(ISegurancaServico segurancaServico,
			ISolicitacaoAcessoTrilhaRepositorio repositorio, IUsuarioRepositorio usuarioRepositorio,
			ITrilhaDeAprendizagemRepositorio trilhaRepositorio, IMatriculaTrilhaRepositorio matriculaRepositorio,
			AcessoGestorTrilha acessoGestorTrilha, MatriculaTrilhaServico matriculaTrilhaServico) {
		this(segurancaServico, repositorio, usuarioRepositorio, trilhaRepositorio, matriculaRepositorio,
				acessoGestorTrilha, matriculaTrilhaServico, new PublicadorDeEventos(List.of()), Clock.systemDefaultZone());
	}

	public SolicitacaoAcessoTrilhaServico(ISegurancaServico segurancaServico,
			ISolicitacaoAcessoTrilhaRepositorio repositorio, IUsuarioRepositorio usuarioRepositorio,
			ITrilhaDeAprendizagemRepositorio trilhaRepositorio, IMatriculaTrilhaRepositorio matriculaRepositorio,
			AcessoGestorTrilha acessoGestorTrilha, MatriculaTrilhaServico matriculaTrilhaServico,
			PublicadorDeEventos publicadorDeEventos, Clock relogio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.usuarioRepositorio = Objects.requireNonNull(usuarioRepositorio);
		this.trilhaRepositorio = Objects.requireNonNull(trilhaRepositorio);
		this.matriculaRepositorio = Objects.requireNonNull(matriculaRepositorio);
		this.acessoGestorTrilha = Objects.requireNonNull(acessoGestorTrilha);
		this.matriculaTrilhaServico = Objects.requireNonNull(matriculaTrilhaServico);
		this.publicadorDeEventos = Objects.requireNonNull(publicadorDeEventos);
		this.relogio = Objects.requireNonNull(relogio);
	}

	private boolean responsavel(SolicitacaoAcessoTrilhaIdentificador identificador) {
		return repositorio.existePorIdentificador(identificador)
				&& acessoGestorTrilha.responsavel(repositorio.buscarPorIdentificador(identificador).getTrilha());
	}

	@Override
	public AgregadoAutorizacoes<SolicitacaoAcessoTrilha> criarAutorizacoes(
			Optional<SolicitacaoAcessoTrilhaIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var incluir = getSegurancaServico().possuiAutorizacao(Autorizacao.SERVIDOR.name());
		var gerenciar = identificador.map(this::responsavel).orElseGet(acessoGestorTrilha::gestorAtivo);
		return new AgregadoAutorizacoes<>(incluir, gerenciar, gerenciar, false);
	}

	@Override
	protected void validarInclusao(SolicitacaoAcessoTrilha solicitacao) {
		Objects.requireNonNull(solicitacao);
		Validate.isTrue(solicitacao.getIdentificador().isEmpty(),
				"O identificador da solicitação de acesso é gerado na inclusão");
		if (!solicitacao.getServidor().toString().equals(getSegurancaServico().getUsuario())
				|| !getSegurancaServico().possuiAutorizacao(Autorizacao.SERVIDOR.name())) {
			throw new NaoAutorizadoExcecao(SOMENTE_SERVIDOR_SOLICITA);
		}
		Validate.isTrue(solicitacao.getSituacao() == SituacaoSolicitacaoAcessoTrilha.PENDENTE,
				"A solicitação deve ser criada pendente");
	}

	@Override
	protected void validarInclusaoAlteracao(SolicitacaoAcessoTrilha solicitacao) {
		Objects.requireNonNull(solicitacao);
		var servidor = solicitacao.getServidor();
		validarExistencia(usuarioRepositorio::existePorIdentificador, servidor,
				UsuarioServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		var conta = usuarioRepositorio.buscarPorIdentificador(servidor);
		Validate.isTrue(conta.getPerfil() == Autorizacao.SERVIDOR && conta.isAtivo(), SOMENTE_SERVIDOR_SOLICITA);
		validarExistencia(trilhaRepositorio::existePorIdentificador, solicitacao.getTrilha(),
				"Não existe trilha com o identificador %s");
		if (solicitacao.getIdentificador().isEmpty()) {
			validarInexistencia(id -> repositorio.existePendentePorServidorETrilha(id, solicitacao.getTrilha()),
					servidor, SOLICITACAO_PENDENTE_EXISTENTE);
			validarInexistencia(id -> matriculaRepositorio.existeAtivaPorServidorETrilha(id, solicitacao.getTrilha()),
					servidor, MATRICULA_ATIVA_EXISTENTE);
		}
	}

	@Override
	protected void validarAlteracao(SolicitacaoAcessoTrilha solicitacao) {
		Objects.requireNonNull(solicitacao);
		var atual = repositorio.buscarPorIdentificador(solicitacao.getIdentificador().orElseThrow());
		Validate.isTrue(atual.getSituacao() == SituacaoSolicitacaoAcessoTrilha.PENDENTE,
				"A solicitação já foi decidida e não pode ser alterada");
		Validate.isTrue(atual.getServidor().equals(solicitacao.getServidor())
				&& atual.getTrilha().equals(solicitacao.getTrilha())
				&& atual.getJustificativa().equals(solicitacao.getJustificativa())
				&& solicitacao.getSituacao() != SituacaoSolicitacaoAcessoTrilha.PENDENTE,
				"A solicitação só pode receber uma decisão definitiva");
	}

	public List<SolicitacaoAcessoTrilha> buscarPendentes() {
		var gestor = acessoGestorTrilha.gestorAutenticado()
				.orElseThrow(() -> new NaoAutorizadoExcecao(SOMENTE_GESTOR_ANALISA));
		return repositorio.pesquisarPendentesPorGestor(gestor);
	}

	public SolicitacaoAcessoTrilha solicitar(TrilhaDeAprendizagemIdentificador trilha, String justificativa) {
		Objects.requireNonNull(trilha);
		Objects.requireNonNull(justificativa);
		var texto = new Justificativa(justificativa).toString();
		var servidor = new UsuarioIdentificador(getSegurancaServico().getUsuario());
		var solicitacao = incluir(new SolicitacaoAcessoTrilha(Optional.empty(), servidor, trilha, texto,
				SituacaoSolicitacaoAcessoTrilha.PENDENTE, Optional.empty()));
		publicadorDeEventos.publicar(new SolicitacaoRegistrada(solicitacao.getIdentificador().orElseThrow(), servidor,
				trilha, Instant.now(relogio)));
		return solicitacao;
	}

	public void aprovar(SolicitacaoAcessoTrilhaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		var solicitacao = buscar(identificador);
		var aprovada = solicitacao.aprovar();
		matriculaTrilhaServico.matricular(solicitacao.getServidor(), solicitacao.getTrilha());
		alterar(aprovada);
	}

	public void rejeitar(SolicitacaoAcessoTrilhaIdentificador identificador, String parecer) {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(parecer);
		alterar(buscar(identificador).rejeitar(parecer));
	}
}
