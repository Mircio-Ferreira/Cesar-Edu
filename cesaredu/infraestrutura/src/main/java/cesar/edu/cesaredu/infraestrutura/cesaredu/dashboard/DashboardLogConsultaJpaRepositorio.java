package cesar.edu.cesaredu.infraestrutura.cesaredu.dashboard;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DashboardLogConsultaJpaRepositorio extends JpaRepository<DashboardLogConsultaJpa, Long> {
	List<DashboardLogConsultaJpa> findTop100ByGestorOrderByInstanteDesc(Long gestor);
}
