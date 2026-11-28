package cesar.edu.cesaredu.infraestrutura.cesaredu.modulo;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import cesar.edu.cesaredu.aplicacao.cesaredu.modulo.ModuloProjecao;

public interface ModuloJpaRepositorio extends JpaRepository<ModuloJpa, Long> {
	boolean existsByCursoAndPosicao(Long curso, int posicao);
	boolean existsByCursoAndPosicaoAndIdentificadorNot(Long curso, int posicao, Long identificador);
	@Query("select (count(a) > 0) from AulaJpa a where a.modulo = :modulo")
	boolean existeAula(@Param("modulo") Long modulo);
	@Query("""
		select m from ModuloJpa m
		where (:curso is null or m.curso = :curso)
		  and (:titulo is null or lower(m.titulo) like :titulo escape '\\')
		""")
	Page<ModuloProjecao> pesquisar(@Param("curso") @Nullable Long curso,
			@Param("titulo") @Nullable String titulo, Pageable pageable);
}
