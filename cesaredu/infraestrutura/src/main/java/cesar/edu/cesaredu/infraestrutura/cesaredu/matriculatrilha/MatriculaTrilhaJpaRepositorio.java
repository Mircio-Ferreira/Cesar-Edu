package cesar.edu.cesaredu.infraestrutura.cesaredu.matriculatrilha;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MatriculaTrilhaJpaRepositorio extends JpaRepository<MatriculaTrilhaJpa, Long> {
	@Query("""
			select count(m) > 0
			  from MatriculaTrilhaJpa m
			 where m.servidor.identificador = :servidor
			   and m.trilha.identificador = :trilha
			   and m.ativa = true
			""")
	boolean existeAtivaPorServidorETrilha(@Param("servidor") Long servidor, @Param("trilha") Long trilha);
}
