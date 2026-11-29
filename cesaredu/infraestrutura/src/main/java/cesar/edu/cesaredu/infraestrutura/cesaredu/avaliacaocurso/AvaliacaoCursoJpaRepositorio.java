package cesar.edu.cesaredu.infraestrutura.cesaredu.avaliacaocurso;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import cesar.edu.cesaredu.infraestrutura.cesaredu.integracao.AvaliacaoCursoJpa;

public interface AvaliacaoCursoJpaRepositorio extends JpaRepository<AvaliacaoCursoJpa, Long> {
	boolean existsByMatricula(Long matricula);

	Optional<AvaliacaoCursoJpa> findByMatricula(Long matricula);

	/** Soma das notas das avaliações das matrículas do curso (0 quando não há avaliações). */
	@Query("""
		select coalesce(sum(a.nota), 0) from AvaliacaoCursoJpa a, MatriculaCursoJpa m
		where a.matricula = m.identificador and m.curso = :curso
		""")
	long somarNotasDoCurso(@Param("curso") Long curso);

	@Query("""
		select count(a) from AvaliacaoCursoJpa a, MatriculaCursoJpa m
		where a.matricula = m.identificador and m.curso = :curso
		""")
	long contarDoCurso(@Param("curso") Long curso);
}
