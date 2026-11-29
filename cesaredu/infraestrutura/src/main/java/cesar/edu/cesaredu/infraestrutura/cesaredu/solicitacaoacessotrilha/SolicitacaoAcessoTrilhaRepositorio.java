package cesar.edu.cesaredu.infraestrutura.cesaredu.solicitacaoacessotrilha;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Component;

import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.SolicitacaoAcessoTrilha;
import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.SolicitacaoAcessoTrilhaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.SolicitacaoAcessoTrilhaServico;
import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.SituacaoSolicitacaoAcessoTrilha;
import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.spi.ISolicitacaoAcessoTrilhaRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import cesar.edu.cesaredu.infraestrutura.cesaredu.trilha.TrilhaDeAprendizagemJpaRepositorio;
import cesar.edu.cesaredu.infraestrutura.cesaredu.usuario.UsuarioJpaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

@Component
public final class SolicitacaoAcessoTrilhaRepositorio extends
		AgregadoRepositorioAbstrato<SolicitacaoAcessoTrilhaIdentificador, SolicitacaoAcessoTrilha, Long, SolicitacaoAcessoTrilhaJpa>
		implements ISolicitacaoAcessoTrilhaRepositorio {
	private final SolicitacaoAcessoTrilhaJpaRepositorio repositorioJpa;
	private final UsuarioJpaRepositorio usuarioRepositorioJpa;
	private final TrilhaDeAprendizagemJpaRepositorio trilhaRepositorioJpa;

	public SolicitacaoAcessoTrilhaRepositorio(SolicitacaoAcessoTrilhaJpaRepositorio repositorioJpa,
			UsuarioJpaRepositorio usuarioRepositorioJpa, TrilhaDeAprendizagemJpaRepositorio trilhaRepositorioJpa) {
		super(repositorioJpa, SolicitacaoAcessoTrilhaServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.usuarioRepositorioJpa = Objects.requireNonNull(usuarioRepositorioJpa);
		this.trilhaRepositorioJpa = Objects.requireNonNull(trilhaRepositorioJpa);
	}

	@Override
	protected SolicitacaoAcessoTrilhaJpa paraJpa(SolicitacaoAcessoTrilha solicitacao) {
		Objects.requireNonNull(solicitacao);
		var servidor = usuarioRepositorioJpa
				.getReferenceById(Long.valueOf(solicitacao.getServidor().toString()));
		var trilha = trilhaRepositorioJpa
				.getReferenceById(Long.valueOf(solicitacao.getTrilha().toString()));
		return new SolicitacaoAcessoTrilhaJpa(
				solicitacao.getIdentificador().map(this::paraIdentificadorJpa).orElse(null), servidor, trilha,
				solicitacao.getJustificativa(), solicitacao.getSituacao(), solicitacao.getParecer().orElse(null));
	}

	@Override
	protected SolicitacaoAcessoTrilha paraAgregado(SolicitacaoAcessoTrilhaJpa jpa) {
		Objects.requireNonNull(jpa);
		return new SolicitacaoAcessoTrilha(
				Optional.of(new SolicitacaoAcessoTrilhaIdentificador(jpa.getIdentificador().toString())),
				new UsuarioIdentificador(jpa.getServidor().getIdentificador().toString()),
				new TrilhaDeAprendizagemIdentificador(jpa.getTrilha().getIdentificador().toString()),
				jpa.getJustificativa(), jpa.getSituacao(), Optional.ofNullable(jpa.getParecer()));
	}

	@Override
	protected Long paraIdentificadorJpa(SolicitacaoAcessoTrilhaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).orElseThrow(() -> inexistente(identificador));
	}

	@Override
	public boolean existePorIdentificador(SolicitacaoAcessoTrilhaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).isPresent() && super.existePorIdentificador(identificador);
	}

	@Override
	public List<SolicitacaoAcessoTrilha> pesquisarPendentesPorGestor(UsuarioIdentificador gestor) {
		Objects.requireNonNull(gestor);
		return converter(gestor.toString()).map(id -> repositorioJpa
				.pesquisarPorGestorESituacao(id, SituacaoSolicitacaoAcessoTrilha.PENDENTE).stream()
				.map(this::paraAgregado).toList()).orElseGet(List::of);
	}

	@Override
	public boolean existePendentePorServidorETrilha(UsuarioIdentificador servidor,
			TrilhaDeAprendizagemIdentificador trilha) {
		Objects.requireNonNull(servidor);
		Objects.requireNonNull(trilha);
		var servidorJpa = converter(servidor.toString());
		var trilhaJpa = converter(trilha.toString());
		return servidorJpa.isPresent() && trilhaJpa.isPresent()
				&& repositorioJpa.existePorServidorTrilhaESituacao(servidorJpa.get(), trilhaJpa.get(),
						SituacaoSolicitacaoAcessoTrilha.PENDENTE);
	}

	private static Optional<Long> converter(String valor) {
		try {
			return Optional.of(Long.valueOf(valor));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	private static AgregadoInexistenteExcecao inexistente(SolicitacaoAcessoTrilhaIdentificador identificador) {
		return new AgregadoInexistenteExcecao(
				SolicitacaoAcessoTrilhaServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador));
	}
}
