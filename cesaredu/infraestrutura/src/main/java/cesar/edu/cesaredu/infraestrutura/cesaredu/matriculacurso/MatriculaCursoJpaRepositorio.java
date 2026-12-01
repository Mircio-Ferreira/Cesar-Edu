package cesar.edu.cesaredu.infraestrutura.cesaredu.matriculacurso;

import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso.CursoDisponivelProjecao;
import cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso.MatriculaCursoProjecao;
import cesar.edu.cesaredu.dominio.cesaredu.aula.SituacaoAula;
import cesar.edu.cesaredu.dominio.cesaredu.curso.SituacaoCurso;
import cesar.edu.cesaredu.infraestrutura.cesaredu.integracao.MatriculaCursoJpa;

public interface MatriculaCursoJpaRepositorio extends JpaRepository<MatriculaCursoJpa, Long> {
	boolean existsByCursoAndServidor(Long curso, String servidor);

	Optional<MatriculaCursoJpa> findByCursoAndServidor(Long curso, String servidor);

	@Query("""
			select new cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso.MatriculaCursoProjecao(m.identificador, c.identificador, c.titulo, c.professorResponsavel, m.situacao, m.percentualConclusao,
			       (select count(a) from AulaJpa a join a.moduloRelacionamento mo where mo.curso = c.identificador and a.situacao = :situacaoAula))
			  from MatriculaCursoJpa m
			  join m.cursoRelacionamento c
			 where m.servidor = :servidor
			   and (:cursoTitulo is null or lower(c.titulo) like :cursoTitulo escape '\\')
			""")
	Page<MatriculaCursoProjecao> pesquisar(@Param("servidor") String servidor,
			@Param("cursoTitulo") @Nullable String cursoTitulo, @Param("situacaoAula") SituacaoAula situacaoAula,
			Pageable pageable);

	/**
	 * Cursos na situação informada em que o servidor não tem matrícula, em qualquer situação, e que pertencem a uma
	 * trilha em que ele tem matrícula ativa (AMANDA-F2 RN5): o curso é da trilha do professor responsável.
	 */
	@Query("""
			select new cesar.edu.cesaredu.aplicacao.cesaredu.matriculacurso.CursoDisponivelProjecao(c.identificador, c.titulo, c.descricao, c.professorResponsavel,
			       (select count(a) from AulaJpa a join a.moduloRelacionamento mo where mo.curso = c.identificador and a.situacao = :situacaoAula))
			  from CursoJpa c
			 where c.situacao = :situacaoCurso
			   and (:titulo is null or lower(c.titulo) like :titulo escape '\\')
			   and not exists (select m.identificador from MatriculaCursoJpa m where m.curso = c.identificador and m.servidor = :servidor)
			   and exists (select p.identificador
			                 from ProfessorJpa p, MatriculaTrilhaJpa mt
			                where cast(p.usuario.identificador as string) = c.professorResponsavel
			                  and mt.trilha = p.trilha
			                  and mt.ativa = true
			                  and cast(mt.servidor.identificador as string) = :servidor)
			""")
	Page<CursoDisponivelProjecao> pesquisarDisponiveis(@Param("servidor") String servidor,
			@Param("titulo") @Nullable String titulo, @Param("situacaoCurso") SituacaoCurso situacaoCurso,
			@Param("situacaoAula") SituacaoAula situacaoAula, Pageable pageable);
}
