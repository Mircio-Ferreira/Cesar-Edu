package cesar.edu.cesaredu.infraestrutura.cesaredu.minhatrilha;

import java.util.List;
import java.util.Objects;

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
		Long identificador;
		try {
			identificador = Long.valueOf(servidor.toString());
		} catch (NumberFormatException excecao) {
			return List.of();
		}
		return repositorioJpa.trilhasAtivasDoServidor(identificador).stream()
				.map(linha -> new MinhaTrilhaProjecao(new TrilhaDeAprendizagemIdentificador(linha.trilha().toString()),
						linha.nome(), linha.gestorNome()))
				.toList();
	}
}
