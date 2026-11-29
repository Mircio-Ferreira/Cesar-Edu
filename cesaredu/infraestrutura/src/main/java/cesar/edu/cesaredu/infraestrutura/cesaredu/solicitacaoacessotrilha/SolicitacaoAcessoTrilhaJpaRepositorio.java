package cesar.edu.cesaredu.infraestrutura.cesaredu.solicitacaoacessotrilha;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.SituacaoSolicitacaoAcessoTrilha;

public interface SolicitacaoAcessoTrilhaJpaRepositorio
		extends JpaRepository<SolicitacaoAcessoTrilhaJpa, Long> {
	@EntityGraph(attributePaths = { "servidor", "trilha", "trilha.gestor" })
	@Query("""
			select s
			  from SolicitacaoAcessoTrilhaJpa s
			 where s.trilha.gestor.identificador = :gestor
			   and s.situacao = :situacao
			 order by s.identificador
			""")
	List<SolicitacaoAcessoTrilhaJpa> pesquisarPorGestorESituacao(@Param("gestor") Long gestor,
			@Param("situacao") SituacaoSolicitacaoAcessoTrilha situacao);

	@Query("""
			select count(s) > 0
			  from SolicitacaoAcessoTrilhaJpa s
			 where s.servidor.identificador = :servidor
			   and s.trilha.identificador = :trilha
			   and s.situacao = :situacao
			""")
	boolean existePorServidorTrilhaESituacao(@Param("servidor") Long servidor, @Param("trilha") Long trilha,
			@Param("situacao") SituacaoSolicitacaoAcessoTrilha situacao);
}
