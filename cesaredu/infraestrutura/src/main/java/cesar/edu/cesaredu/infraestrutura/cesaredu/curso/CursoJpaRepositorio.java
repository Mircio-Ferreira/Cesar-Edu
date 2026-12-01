package cesar.edu.cesaredu.infraestrutura.cesaredu.curso;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import cesar.edu.cesaredu.aplicacao.cesaredu.curso.CursoProjecao;
import cesar.edu.cesaredu.dominio.cesaredu.curso.SituacaoCurso;

public interface CursoJpaRepositorio extends JpaRepository<CursoJpa, Long> {
	@Query("""
		select c.identificador as identificador, c.titulo as titulo, c.descricao as descricao,
		  c.situacao as situacao, c.professorResponsavel as professorResponsavel,
		  (select count(m) from ModuloJpa m where m.curso = c.identificador) as quantidadeModulos,
		  (select count(a) from AulaJpa a, ModuloJpa mo
		    where a.modulo = mo.identificador and mo.curso = c.identificador
		      and a.situacao = cesar.edu.cesaredu.dominio.cesaredu.aula.SituacaoAula.ATIVA) as quantidadeAulas,
		  (select coalesce(sum(a2.duracaoMinutos), 0L) from AulaJpa a2, ModuloJpa mo2
		    where a2.modulo = mo2.identificador and mo2.curso = c.identificador
		      and a2.situacao = cesar.edu.cesaredu.dominio.cesaredu.aula.SituacaoAula.ATIVA) as duracaoMinutos,
		  (select count(mt) from MatriculaCursoJpa mt where mt.curso = c.identificador) as quantidadeAlunos
		from CursoJpa c
		where (:identificador is null or c.identificador = :identificador)
		  and (:titulo is null or lower(c.titulo) like :titulo escape '\\')
		  and (:situacao is null or c.situacao = :situacao)
		  and (:professor is null or c.professorResponsavel = :professor)
		  and (:servidor is null or exists (
		    select m from MatriculaCursoJpa m
		    where m.curso = c.identificador and m.servidor = :servidor and m.situacao in ('ATIVA', 'CONCLUIDA')
		  ))
		""")
	Page<CursoProjecao> pesquisar(@Param("identificador") @Nullable Long identificador,
			@Param("titulo") @Nullable String titulo,
			@Param("situacao") @Nullable SituacaoCurso situacao,
			@Param("professor") @Nullable String professor,
			@Param("servidor") @Nullable String servidor, Pageable pageable);

	@Query("select (count(m) > 0) from MatriculaCursoJpa m where m.curso = :curso")
	boolean possuiHistorico(@Param("curso") Long curso);

	@Query("select (count(m) > 0) from MatriculaCursoJpa m where m.curso = :curso and m.servidor = :servidor and m.situacao in ('ATIVA', 'CONCLUIDA')")
	boolean servidorPossuiAcesso(@Param("curso") Long curso, @Param("servidor") String servidor);
}
