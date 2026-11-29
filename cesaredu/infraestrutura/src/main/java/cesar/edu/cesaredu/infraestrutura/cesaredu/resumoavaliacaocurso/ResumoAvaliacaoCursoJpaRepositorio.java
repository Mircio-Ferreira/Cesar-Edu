package cesar.edu.cesaredu.infraestrutura.cesaredu.resumoavaliacaocurso;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import cesar.edu.cesaredu.infraestrutura.cesaredu.integracao.ResumoAvaliacaoCursoJpa;

public interface ResumoAvaliacaoCursoJpaRepositorio extends JpaRepository<ResumoAvaliacaoCursoJpa, Long> {
	boolean existsByCurso(Long curso);

	Optional<ResumoAvaliacaoCursoJpa> findByCurso(Long curso);
}
