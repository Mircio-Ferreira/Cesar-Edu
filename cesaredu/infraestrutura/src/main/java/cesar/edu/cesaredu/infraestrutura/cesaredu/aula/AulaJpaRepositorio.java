package cesar.edu.cesaredu.infraestrutura.cesaredu.aula;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import cesar.edu.cesaredu.aplicacao.cesaredu.aula.AulaProjecao;
import cesar.edu.cesaredu.dominio.cesaredu.aula.SituacaoAula;

public interface AulaJpaRepositorio extends JpaRepository<AulaJpa, Long> {
	boolean existsByModuloAndPosicao(Long modulo, int posicao);
	boolean existsByModuloAndPosicaoAndIdentificadorNot(Long modulo, int posicao, Long identificador);
	@Query("select (count(p) > 0) from ProgressoAulaJpa p where p.aula = :aula")
	boolean possuiProgresso(@Param("aula") Long aula);
	@Query("""
		select a from AulaJpa a
		where (:modulo is null or a.modulo = :modulo)
		  and (:titulo is null or lower(a.titulo) like :titulo escape '\\')
		  and (:situacao is null or a.situacao = :situacao)
		""")
	Page<AulaProjecao> pesquisar(@Param("modulo") @Nullable Long modulo,
			@Param("titulo") @Nullable String titulo, @Param("situacao") @Nullable SituacaoAula situacao, Pageable pageable);
}
