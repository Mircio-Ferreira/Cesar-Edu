package cesar.edu.cesaredu.infraestrutura.cesaredu.prova;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import cesar.edu.cesaredu.aplicacao.cesaredu.prova.ProvaProjecao;

public interface ProvaJpaRepositorio extends JpaRepository<ProvaJpa, Long> {
	@Query("""
			select count(p) > 0
			  from ProvaJpa p
			 where p.curso.identificador = :curso
			   and (:identificadorIgnorado is null or p.identificador <> :identificadorIgnorado)
			""")
	boolean existePorCurso(@Param("curso") Long curso, @Param("identificadorIgnorado") @Nullable Long identificadorIgnorado);

	@Query("""
			select new cesar.edu.cesaredu.aplicacao.cesaredu.prova.ProvaProjecao(p.identificador, c.identificador, c.titulo, p.notaCorte, size(p.questoes))
			  from ProvaJpa p
			  join p.curso c
			 where c.professorResponsavel = :professor
			   and (:cursoTitulo is null or lower(c.titulo) like :cursoTitulo escape '\\')
			""")
	Page<ProvaProjecao> pesquisar(@Param("professor") String professor, @Param("cursoTitulo") @Nullable String cursoTitulo,
			Pageable pageable);
}
