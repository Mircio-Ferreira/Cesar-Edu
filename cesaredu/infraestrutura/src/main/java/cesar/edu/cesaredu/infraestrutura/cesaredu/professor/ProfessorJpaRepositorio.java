package cesar.edu.cesaredu.infraestrutura.cesaredu.professor;

import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProfessorJpaRepositorio extends JpaRepository<ProfessorJpa, Long> {
	@Query("""
			select count(p) > 0
			  from ProfessorJpa p
			 where p.usuario.identificador = :usuario
			   and (:identificadorIgnorado is null or p.identificador <> :identificadorIgnorado)
			""")
	boolean existePorUsuario(@Param("usuario") Long usuario,
			@Param("identificadorIgnorado") @Nullable Long identificadorIgnorado);

	@Query("select p from ProfessorJpa p where p.usuario.identificador = :usuario")
	Optional<ProfessorJpa> buscarPorUsuario(@Param("usuario") Long usuario);
}
