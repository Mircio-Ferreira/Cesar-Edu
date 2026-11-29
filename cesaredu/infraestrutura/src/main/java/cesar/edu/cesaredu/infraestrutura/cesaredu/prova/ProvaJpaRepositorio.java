package cesar.edu.cesaredu.infraestrutura.cesaredu.prova;

import org.jspecify.annotations.Nullable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProvaJpaRepositorio extends JpaRepository<ProvaJpa, Long> {
	@Query("""
			select count(p) > 0
			  from ProvaJpa p
			 where p.curso.identificador = :curso
			   and (:identificadorIgnorado is null or p.identificador <> :identificadorIgnorado)
			""")
	boolean existePorCurso(@Param("curso") Long curso, @Param("identificadorIgnorado") @Nullable Long identificadorIgnorado);
}
