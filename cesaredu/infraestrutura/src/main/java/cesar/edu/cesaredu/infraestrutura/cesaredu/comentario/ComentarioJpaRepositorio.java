package cesar.edu.cesaredu.infraestrutura.cesaredu.comentario;

import java.util.List;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import cesar.edu.cesaredu.aplicacao.cesaredu.comentario.ComentarioProjecao;

public interface ComentarioJpaRepositorio extends JpaRepository<ComentarioJpa, Long> {
	@Query("""
			select c
			  from ComentarioJpa c
			 where c.pai.identificador = :pai
			 order by c.instante, c.identificador
			""")
	List<ComentarioJpa> listarRespostas(@Param("pai") Long pai);

	/**
	 * Mensagens de uma aula, apenas para quem tem vínculo com o curso: o professor responsável ou o aluno com
	 * matrícula que não esteja inativa. Sem o comentário pai, devolve os comentários da aula; com ele, as respostas.
	 */
	@Query("""
			select new cesar.edu.cesaredu.aplicacao.cesaredu.comentario.ComentarioProjecao(
			       c.identificador, a.identificador, c.autor, p.identificador, c.conteudo, c.editado, c.instante,
			       case when c.autor = cu.professorResponsavel then true else false end,
			       (select count(r) from ComentarioJpa r where r.pai = c),
			       (select u.nome from UsuarioJpa u where cast(u.identificador as string) = c.autor))
			  from ComentarioJpa c
			  join c.aula a
			  join a.moduloRelacionamento m
			  join m.cursoRelacionamento cu
			  left join c.pai p
			 where a.identificador = :aula
			   and ((:pai is null and c.pai is null) or p.identificador = :pai)
			   and (cu.professorResponsavel = :usuario
			        or exists (select mt from MatriculaCursoJpa mt
			                    where mt.curso = cu.identificador and mt.servidor = :usuario
			                      and mt.situacao <> 'INATIVA'))
			""")
	Page<ComentarioProjecao> pesquisar(@Param("aula") Long aula, @Param("pai") @Nullable Long pai,
			@Param("usuario") String usuario, Pageable pageable);
}
