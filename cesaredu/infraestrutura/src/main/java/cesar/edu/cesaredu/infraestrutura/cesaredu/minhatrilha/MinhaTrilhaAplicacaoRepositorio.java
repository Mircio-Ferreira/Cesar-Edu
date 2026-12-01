package cesar.edu.cesaredu.infraestrutura.cesaredu.minhatrilha;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Component;

import cesar.edu.cesaredu.aplicacao.cesaredu.minhatrilha.MinhaTrilhaProjecao;
import cesar.edu.cesaredu.aplicacao.cesaredu.minhatrilha.spi.IMinhaTrilhaAplicacaoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;

/** Não é um repositório de agregado do D5, então o registro automático dele não o encontra: vira bean por `@Component`. */
@Component
public final class MinhaTrilhaAplicacaoRepositorio implements IMinhaTrilhaAplicacaoRepositorio {
	private final MinhaTrilhaJpaRepositorio repositorioJpa;

	public MinhaTrilhaAplicacaoRepositorio(MinhaTrilhaJpaRepositorio repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	public List<MinhaTrilhaProjecao> listarDoServidor(UsuarioIdentificador servidor) {
		Objects.requireNonNull(servidor);
		return converter(servidor).map(repositorioJpa::trilhasAtivasDoServidor).map(this::projetar).orElseGet(List::of);
	}

	@Override
	public List<MinhaTrilhaProjecao> listarDoGestor(UsuarioIdentificador gestor) {
		Objects.requireNonNull(gestor);
		return converter(gestor).map(repositorioJpa::trilhasDoGestor).map(this::projetar).orElseGet(List::of);
	}

	private static Optional<Long> converter(UsuarioIdentificador usuario) {
		try {
			return Optional.of(Long.valueOf(usuario.toString()));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	private List<MinhaTrilhaProjecao> projetar(List<LinhaDaTrilha> linhas) {
		return linhas.stream().map(linha -> new MinhaTrilhaProjecao(
				new TrilhaDeAprendizagemIdentificador(linha.trilha().toString()), linha.nome(), linha.gestorNome()))
				.toList();
	}
}
