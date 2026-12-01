package cesar.edu.cesaredu.infraestrutura.cesaredu.progressoaula;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import cesar.edu.cesaredu.aplicacao.cesaredu.progressoaula.ProgressoAulaProjecao;
import cesar.edu.cesaredu.dominio.cesaredu.aula.SituacaoAula;
import cesar.edu.cesaredu.infraestrutura.cesaredu.integracao.ProgressoAulaJpa;

public interface ProgressoAulaJpaRepositorio extends JpaRepository<ProgressoAulaJpa, Long> {
	@Query("select (count(p) > 0) from ProgressoAulaJpa p where p.matricula = :matricula and p.aula = :aula and p.concluida = true")
	boolean existeConcluida(@Param("matricula") Long matricula, @Param("aula") Long aula);

	@Query("select count(p) from ProgressoAulaJpa p where p.matricula = :matricula and p.concluida = true")
	long contarConcluidas(@Param("matricula") Long matricula);

	/** Conta as aulas do curso na situação informada, em todos os seus módulos. */
	@Query("""
		select count(a) from AulaJpa a, ModuloJpa m
		where a.modulo = m.identificador and m.curso = :curso and a.situacao = :situacao
		""")
	long contarAulasDoCurso(@Param("curso") Long curso, @Param("situacao") SituacaoAula situacao);

	@Query("""
		select (count(a) > 0) from AulaJpa a, ModuloJpa m
		where a.identificador = :aula and a.modulo = m.identificador and m.curso = :curso and a.situacao = :situacao
		""")
	boolean aulaPertenceAoCurso(@Param("aula") Long aula, @Param("curso") Long curso,
			@Param("situacao") SituacaoAula situacao);

	/** Aulas do curso na situação informada, com o progresso da matrícula (aula sem progresso aparece como não concluída). */
	@Query("""
			select new cesar.edu.cesaredu.aplicacao.cesaredu.progressoaula.ProgressoAulaProjecao(a.identificador, a.titulo, a.descricao, a.duracaoMinutos, a.conteudo, mo.titulo, mo.posicao, a.posicao, coalesce(p.concluida, false), p.dataConclusao)
			  from AulaJpa a
			  join a.moduloRelacionamento mo
			  left join ProgressoAulaJpa p on p.aula = a.identificador and p.matricula = :matricula
			 where mo.curso = :curso and a.situacao = :situacao
			""")
	Page<ProgressoAulaProjecao> pesquisar(@Param("curso") Long curso, @Param("matricula") Long matricula,
			@Param("situacao") SituacaoAula situacao, Pageable pageable);
}
