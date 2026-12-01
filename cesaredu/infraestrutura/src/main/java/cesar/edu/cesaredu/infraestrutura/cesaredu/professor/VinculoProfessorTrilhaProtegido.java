package cesar.edu.cesaredu.infraestrutura.cesaredu.professor;

import java.util.Objects;
import java.util.Optional;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import cesar.edu.cesaredu.dominio.cesaredu.professor.Professor;
import cesar.edu.cesaredu.dominio.cesaredu.professor.ProfessorIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.professor.spi.IProfessorRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

@Component
@Primary
public final class VinculoProfessorTrilhaProtegido implements IProfessorRepositorio {
	private static final String VINCULO_IMUTAVEL = "O vínculo do professor com a trilha não pode ser alterado ou excluído";

	private final ProfessorRepositorio repositorioReal;

	public VinculoProfessorTrilhaProtegido(ProfessorRepositorio repositorioReal) {
		this.repositorioReal = Objects.requireNonNull(repositorioReal);
	}

	@Override
	public Professor incluir(Professor professor) {
		return repositorioReal.incluir(professor);
	}

	@Override
	public boolean existePorIdentificador(ProfessorIdentificador identificador) {
		return repositorioReal.existePorIdentificador(identificador);
	}

	@Override
	public Professor buscarPorIdentificador(ProfessorIdentificador identificador) {
		return repositorioReal.buscarPorIdentificador(identificador);
	}

	@Override
	public void alterar(Professor professor) {
		throw new NaoAutorizadoExcecao(VINCULO_IMUTAVEL);
	}

	@Override
	public void excluir(ProfessorIdentificador identificador) {
		throw new NaoAutorizadoExcecao(VINCULO_IMUTAVEL);
	}

	@Override
	public boolean existePorUsuario(UsuarioIdentificador usuario,
			Optional<ProfessorIdentificador> identificadorIgnorado) {
		return repositorioReal.existePorUsuario(usuario, identificadorIgnorado);
	}

	@Override
	public Professor buscarPorUsuario(UsuarioIdentificador usuario) {
		return repositorioReal.buscarPorUsuario(usuario);
	}
}
