package cesar.edu.cesaredu.infraestrutura.cesaredu.tentativaprova;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TentativaProvaJpaRepositorio extends JpaRepository<TentativaProvaJpa, Long> {
	@Query("select count(t) from TentativaProvaJpa t where t.matricula.identificador = :matricula")
	int contarPorMatricula(@Param("matricula") Long matricula);

	@Query("select t from TentativaProvaJpa t where t.matricula.identificador = :matricula order by t.numero")
	List<TentativaProvaJpa> listarPorMatricula(@Param("matricula") Long matricula);
}
