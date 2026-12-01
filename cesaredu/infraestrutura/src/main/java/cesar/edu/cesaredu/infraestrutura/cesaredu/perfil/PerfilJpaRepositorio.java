package cesar.edu.cesaredu.infraestrutura.cesaredu.perfil;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import cesar.edu.cesaredu.infraestrutura.cesaredu.usuario.UsuarioJpa;

/** Consultas de leitura sobre a conta e o vínculo professor–trilha (ERIC-F2). */
public interface PerfilJpaRepositorio extends JpaRepository<UsuarioJpa, Long> {
	@Query("select u.nome from UsuarioJpa u where u.identificador = :usuario")
	List<String> nomeDaConta(@Param("usuario") Long usuario);

	@Query("select p.trilha.nome from ProfessorJpa p where p.usuario.identificador = :usuario")
	List<String> trilhaDoProfessor(@Param("usuario") Long usuario);
}
