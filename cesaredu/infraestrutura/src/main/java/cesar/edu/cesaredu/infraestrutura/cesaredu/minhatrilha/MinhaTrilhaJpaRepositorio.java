package cesar.edu.cesaredu.infraestrutura.cesaredu.minhatrilha;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import cesar.edu.cesaredu.infraestrutura.cesaredu.matriculatrilha.MatriculaTrilhaJpa;

/** Consultas de leitura sobre a matrícula do servidor na trilha e sobre as trilhas do gestor (da ERIC-F2). */
public interface MinhaTrilhaJpaRepositorio extends JpaRepository<MatriculaTrilhaJpa, Long> {
	@Query("""
			select new cesar.edu.cesaredu.infraestrutura.cesaredu.minhatrilha.LinhaDaTrilha(t.identificador, t.nome, g.nome)
			  from MatriculaTrilhaJpa m
			  join m.trilha t
			  join t.gestor g
			 where m.servidor.identificador = :servidor and m.ativa = true
			 order by t.nome
			""")
	List<LinhaDaTrilha> trilhasAtivasDoServidor(@Param("servidor") Long servidor);

	@Query("""
			select new cesar.edu.cesaredu.infraestrutura.cesaredu.minhatrilha.LinhaDaTrilha(t.identificador, t.nome, g.nome)
			  from TrilhaDeAprendizagemJpa t
			  join t.gestor g
			 where g.identificador = :gestor
			 order by t.nome
			""")
	List<LinhaDaTrilha> trilhasDoGestor(@Param("gestor") Long gestor);
}
