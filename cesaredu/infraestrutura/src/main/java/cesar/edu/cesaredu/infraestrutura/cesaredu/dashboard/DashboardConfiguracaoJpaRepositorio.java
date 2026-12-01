package cesar.edu.cesaredu.infraestrutura.cesaredu.dashboard;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DashboardConfiguracaoJpaRepositorio extends JpaRepository<DashboardConfiguracaoJpa, Long> {
	List<DashboardConfiguracaoJpa> findAllByGestorOrderByNome(Long gestor);

	Optional<DashboardConfiguracaoJpa> findByGestorAndNome(Long gestor, String nome);

	Optional<DashboardConfiguracaoJpa> findFirstByGestorOrderByAtualizadoEmDesc(Long gestor);
}
