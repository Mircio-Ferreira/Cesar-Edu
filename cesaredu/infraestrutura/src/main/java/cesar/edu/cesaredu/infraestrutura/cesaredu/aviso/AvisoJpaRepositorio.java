package cesar.edu.cesaredu.infraestrutura.cesaredu.aviso;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AvisoJpaRepositorio extends JpaRepository<AvisoJpa, Long> {
	@Query("""
			select a
			  from AvisoJpa a
			 where a.trilha.identificador = :trilha
			 order by a.instante desc, a.identificador desc
			""")
	List<AvisoJpa> listarPorTrilha(@Param("trilha") Long trilha);
}
