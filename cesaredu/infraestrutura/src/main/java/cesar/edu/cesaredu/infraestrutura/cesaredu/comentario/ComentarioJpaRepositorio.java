package cesar.edu.cesaredu.infraestrutura.cesaredu.comentario;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ComentarioJpaRepositorio extends JpaRepository<ComentarioJpa, Long> {
	@Query("""
			select c
			  from ComentarioJpa c
			 where c.pai.identificador = :pai
			 order by c.instante, c.identificador
			""")
	List<ComentarioJpa> listarRespostas(@Param("pai") Long pai);
}
