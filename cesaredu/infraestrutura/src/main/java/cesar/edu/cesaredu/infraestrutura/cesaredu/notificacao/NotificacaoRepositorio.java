package cesar.edu.cesaredu.infraestrutura.cesaredu.notificacao;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import cesar.edu.cesaredu.dominio.cesaredu.notificacao.Notificacao;
import cesar.edu.cesaredu.dominio.cesaredu.notificacao.NotificacaoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.notificacao.spi.INotificacaoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import cesar.edu.cesaredu.infraestrutura.cesaredu.usuario.UsuarioJpaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public final class NotificacaoRepositorio
		extends AgregadoRepositorioAbstrato<NotificacaoIdentificador, Notificacao, Long, NotificacaoJpa>
		implements INotificacaoRepositorio {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe notificação com o identificador %s";

	private final NotificacaoJpaRepositorio repositorioJpa;
	private final UsuarioJpaRepositorio usuarioRepositorioJpa;

	public NotificacaoRepositorio(NotificacaoJpaRepositorio repositorioJpa, UsuarioJpaRepositorio usuarioRepositorioJpa) {
		super(repositorioJpa, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.usuarioRepositorioJpa = Objects.requireNonNull(usuarioRepositorioJpa);
	}

	@Override
	protected NotificacaoJpa paraJpa(Notificacao agregado) {
		Objects.requireNonNull(agregado);
		var destinatario = usuarioRepositorioJpa.getReferenceById(Long.valueOf(agregado.getDestinatario().toString()));
		return new NotificacaoJpa(agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null),
				destinatario, agregado.getMensagem(), agregado.getInstante(), agregado.isLida());
	}

	@Override
	protected Notificacao paraAgregado(NotificacaoJpa jpa) {
		Objects.requireNonNull(jpa);
		return new Notificacao(Optional.of(new NotificacaoIdentificador(jpa.getIdentificador().toString())),
				new UsuarioIdentificador(jpa.getDestinatario().getIdentificador().toString()), jpa.getMensagem(),
				jpa.getInstante(), jpa.isLida());
	}

	@Override
	protected Long paraIdentificadorJpa(NotificacaoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).orElseThrow(
				() -> new AgregadoInexistenteExcecao(IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	private static Optional<Long> converter(String valor) {
		try {
			return Optional.of(Long.valueOf(valor));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	public boolean existePorIdentificador(NotificacaoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).isPresent() && super.existePorIdentificador(identificador);
	}

	@Override
	public List<Notificacao> listarPorDestinatario(UsuarioIdentificador destinatario) {
		Objects.requireNonNull(destinatario);
		return converter(destinatario.toString())
				.map(id -> repositorioJpa.listarPorDestinatario(id).stream().map(this::paraAgregado).toList())
				.orElseGet(List::of);
	}
}
