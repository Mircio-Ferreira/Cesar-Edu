package cesar.edu.cesaredu.infraestrutura.cesaredu.logestudo;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LogEstudoJpaRepositorio extends JpaRepository<LogEstudoJpa, Long> {
	boolean existsByServidorAndData(String servidor, LocalDate data);

	@Query("select l.data from LogEstudoJpa l where l.servidor = :servidor order by l.data")
	List<LocalDate> listarDatas(@Param("servidor") String servidor);
}
