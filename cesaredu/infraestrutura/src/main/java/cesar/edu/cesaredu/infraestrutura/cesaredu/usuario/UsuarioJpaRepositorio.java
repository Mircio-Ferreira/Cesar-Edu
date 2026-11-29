package cesar.edu.cesaredu.infraestrutura.cesaredu.usuario;

import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UsuarioJpaRepositorio extends JpaRepository<UsuarioJpa, Long> {
	Optional<UsuarioJpa> findByEmailContato(String emailContato);

	@Query("""
			select count(u) > 0
			  from UsuarioJpa u
			 where u.cpf = :cpf
			   and (:identificadorIgnorado is null or u.identificador <> :identificadorIgnorado)
			""")
	boolean existePorCpf(@Param("cpf") String cpf,
			@Param("identificadorIgnorado") @Nullable Long identificadorIgnorado);

	@Query("""
			select count(u) > 0
			  from UsuarioJpa u
			 where u.emailContato = :email
			   and (:identificadorIgnorado is null or u.identificador <> :identificadorIgnorado)
			""")
	boolean existePorEmail(@Param("email") String email,
			@Param("identificadorIgnorado") @Nullable Long identificadorIgnorado);
}
