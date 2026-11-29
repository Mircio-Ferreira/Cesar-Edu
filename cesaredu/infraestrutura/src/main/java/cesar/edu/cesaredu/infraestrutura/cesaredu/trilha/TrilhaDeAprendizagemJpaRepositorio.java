package cesar.edu.cesaredu.infraestrutura.cesaredu.trilha;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TrilhaDeAprendizagemJpaRepositorio extends JpaRepository<TrilhaDeAprendizagemJpa, Long> {
	@Query("""
			select count(t) > 0
			  from TrilhaDeAprendizagemJpa t
			 where t.identificador = :trilha
			   and t.gestor.identificador = :gestor
			""")
	boolean pertenceAoGestor(@Param("trilha") Long trilha, @Param("gestor") Long gestor);
}
