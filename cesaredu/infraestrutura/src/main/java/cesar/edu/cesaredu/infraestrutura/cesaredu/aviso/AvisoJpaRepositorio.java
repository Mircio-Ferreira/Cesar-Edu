package cesar.edu.cesaredu.infraestrutura.cesaredu.aviso;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import cesar.edu.cesaredu.aplicacao.cesaredu.aviso.AvisoProjecao;

public interface AvisoJpaRepositorio extends JpaRepository<AvisoJpa, Long> {
	@Query("""
			select a
			  from AvisoJpa a
			 where a.trilha.identificador = :trilha
			 order by a.instante desc, a.identificador desc
			""")
	List<AvisoJpa> listarPorTrilha(@Param("trilha") Long trilha);

	/**
	 * Avisos de uma trilha, só para quem pode ler o feed (RN3): o gestor responsável pela trilha ou o aluno com
	 * vínculo ativo nela. {@code gestor} e {@code servidor} informam o papel do usuário autenticado.
	 */
	@Query("""
			select new cesar.edu.cesaredu.aplicacao.cesaredu.aviso.AvisoProjecao(
			       a.identificador, t.identificador, g.identificador, a.conteudo, a.instante, a.atualizadoEm, g.nome)
			  from AvisoJpa a
			  join a.trilha t
			  join a.gestor g
			 where t.identificador = :trilha
			   and ((:gestor = true and t.gestor.identificador = :usuario)
			        or (:servidor = true
			            and exists (select m from MatriculaTrilhaJpa m
			                         where m.trilha = t and m.servidor.identificador = :usuario and m.ativa = true)))
			""")
	Page<AvisoProjecao> pesquisar(@Param("trilha") Long trilha, @Param("usuario") Long usuario,
			@Param("gestor") boolean gestor, @Param("servidor") boolean servidor, Pageable pageable);
}
