package cesar.edu.cesaredu.infraestrutura.cesaredu.outratrilha;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import cesar.edu.cesaredu.infraestrutura.cesaredu.trilha.TrilhaDeAprendizagemJpa;

/** Consultas de leitura sobre as entidades da trilha, do pedido e da matrícula (da ERIC-F2 e da ERIC-F3). */
public interface OutraTrilhaJpaRepositorio extends JpaRepository<TrilhaDeAprendizagemJpa, Long> {
	@Query("""
			select t
			  from TrilhaDeAprendizagemJpa t
			 where not exists (select m.identificador
			                     from MatriculaTrilhaJpa m
			                    where m.trilha = t and m.servidor.identificador = :servidor and m.ativa = true)
			 order by t.nome
			""")
	List<TrilhaDeAprendizagemJpa> trilhasSemMatriculaAtiva(@Param("servidor") Long servidor);

	@Query("""
			select new cesar.edu.cesaredu.infraestrutura.cesaredu.outratrilha.PedidoDaTrilha(s.trilha.identificador, s.situacao)
			  from SolicitacaoAcessoTrilhaJpa s
			 where s.servidor.identificador = :servidor
			""")
	List<PedidoDaTrilha> pedidosDoServidor(@Param("servidor") Long servidor);
}
