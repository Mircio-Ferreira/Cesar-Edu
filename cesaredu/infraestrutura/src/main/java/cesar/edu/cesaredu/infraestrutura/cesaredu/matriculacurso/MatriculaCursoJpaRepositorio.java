package cesar.edu.cesaredu.infraestrutura.cesaredu.matriculacurso;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import cesar.edu.cesaredu.infraestrutura.cesaredu.integracao.MatriculaCursoJpa;

public interface MatriculaCursoJpaRepositorio extends JpaRepository<MatriculaCursoJpa, Long> {
	boolean existsByCursoAndServidor(Long curso, String servidor);

	Optional<MatriculaCursoJpa> findByCursoAndServidor(Long curso, String servidor);
}
