package cesar.edu.cesaredu.infraestrutura.cesaredu.prova;

import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import cesar.edu.cesaredu.aplicacao.cesaredu.prova.DesempenhoProvaProjecao;
import cesar.edu.cesaredu.aplicacao.cesaredu.prova.ProvaProjecao;

public interface ProvaJpaRepositorio extends JpaRepository<ProvaJpa, Long> {
	@Query("""
			select count(p) > 0
			  from ProvaJpa p
			 where p.curso.identificador = :curso
			   and (:identificadorIgnorado is null or p.identificador <> :identificadorIgnorado)
			""")
	boolean existePorCurso(@Param("curso") Long curso, @Param("identificadorIgnorado") @Nullable Long identificadorIgnorado);

	@Query("select p from ProvaJpa p where p.curso.identificador = :curso")
	Optional<ProvaJpa> buscarPorCurso(@Param("curso") Long curso);

	@Query("""
			select new cesar.edu.cesaredu.aplicacao.cesaredu.prova.ProvaProjecao(p.identificador, c.identificador, c.titulo, p.notaCorte, size(p.questoes))
			  from ProvaJpa p
			  join p.curso c
			 where c.professorResponsavel = :professor
			   and (:curso is null or c.identificador = :curso)
			   and (:cursoTitulo is null or lower(c.titulo) like :cursoTitulo escape '\\')
			""")
	Page<ProvaProjecao> pesquisar(@Param("professor") String professor, @Param("curso") @Nullable Long curso,
			@Param("cursoTitulo") @Nullable String cursoTitulo,
			Pageable pageable);

	@Query("""
			select new cesar.edu.cesaredu.aplicacao.cesaredu.prova.DesempenhoProvaProjecao(
			       count(distinct t.matricula.identificador),
			       coalesce(sum(case when t.numero = 1 then 1 else 0 end), 0L),
			       coalesce(sum(case when t.numero = 1 and t.nota >= t.notaCorteAplicada then 1 else 0 end), 0L),
			       avg(t.nota))
			  from TentativaProvaJpa t
			 where t.prova.identificador = :prova
			""")
	DesempenhoProvaProjecao desempenho(@Param("prova") Long prova);
}
