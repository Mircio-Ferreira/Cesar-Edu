package cesar.edu.cesaredu.infraestrutura.cesaredu.perfil;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Component;

import cesar.edu.cesaredu.aplicacao.cesaredu.perfil.PerfilProjecao;
import cesar.edu.cesaredu.aplicacao.cesaredu.perfil.spi.IPerfilAplicacaoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;

/** Não é um repositório de agregado do D5, então o registro automático dele não o encontra: vira bean por `@Component`. */
@Component
public final class PerfilAplicacaoRepositorio implements IPerfilAplicacaoRepositorio {
	private final PerfilJpaRepositorio repositorioJpa;

	public PerfilAplicacaoRepositorio(PerfilJpaRepositorio repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	public PerfilProjecao buscar(UsuarioIdentificador usuario) {
		Objects.requireNonNull(usuario);
		// As contas de demonstração (a, professor, servidor, u) têm login textual e nenhum cadastro.
		return converter(usuario.toString())
				.map(id -> new PerfilProjecao(primeiro(repositorioJpa.nomeDaConta(id)),
						primeiro(repositorioJpa.trilhaDoProfessor(id))))
				.orElseGet(PerfilProjecao::anonimo);
	}

	private static Optional<String> primeiro(List<String> valores) {
		return valores.stream().findFirst();
	}

	private static Optional<Long> converter(String texto) {
		try {
			return Optional.of(Long.valueOf(texto));
		} catch (NumberFormatException e) {
			return Optional.empty();
		}
	}
}
