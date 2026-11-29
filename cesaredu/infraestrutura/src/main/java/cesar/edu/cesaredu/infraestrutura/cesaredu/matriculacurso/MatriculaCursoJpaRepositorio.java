package cesar.edu.cesaredu.infraestrutura.cesaredu.matriculacurso;

import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso.MatriculaCursoProjecao;
import cesar.edu.cesaredu.infraestrutura.cesaredu.integracao.MatriculaCursoJpa;

public interface MatriculaCursoJpaRepositorio extends JpaRepository<MatriculaCursoJpa, Long> {
	boolean existsByCursoAndServidor(Long curso, String servidor);

	Optional<MatriculaCursoJpa> findByCursoAndServidor(Long curso, String servidor);

	@Query("""
			select new cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso.MatriculaCursoProjecao(m.identificador, c.identificador, c.titulo, m.situacao, m.percentualConclusao)
			  from MatriculaCursoJpa m
			  join m.cursoRelacionamento c
			 where m.servidor = :servidor
			   and (:cursoTitulo is null or lower(c.titulo) like :cursoTitulo escape '\\')
			""")
	Page<MatriculaCursoProjecao> pesquisar(@Param("servidor") String servidor,
			@Param("cursoTitulo") @Nullable String cursoTitulo, Pageable pageable);
}
