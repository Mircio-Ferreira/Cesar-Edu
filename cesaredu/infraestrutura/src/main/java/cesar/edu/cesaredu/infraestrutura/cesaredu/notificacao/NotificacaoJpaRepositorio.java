package cesar.edu.cesaredu.infraestrutura.cesaredu.notificacao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NotificacaoJpaRepositorio extends JpaRepository<NotificacaoJpa, Long> {
	@Query("""
			select n
			  from NotificacaoJpa n
			 where n.destinatario.identificador = :destinatario
			 order by n.instante desc, n.identificador desc
			""")
	List<NotificacaoJpa> listarPorDestinatario(@Param("destinatario") Long destinatario);
}
