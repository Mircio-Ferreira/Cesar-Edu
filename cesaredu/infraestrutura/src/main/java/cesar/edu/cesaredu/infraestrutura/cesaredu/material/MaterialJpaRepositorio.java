package cesar.edu.cesaredu.infraestrutura.cesaredu.material;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import cesar.edu.cesaredu.aplicacao.cesaredu.material.MaterialProjecao;
import cesar.edu.cesaredu.dominio.cesaredu.material.TipoMaterial;

public interface MaterialJpaRepositorio extends JpaRepository<MaterialJpa, Long> {
	@Query("""
		select m.identificador as identificador, m.aula as aula, m.titulo as titulo, m.descricao as descricao,
		  m.tipo as tipo, m.referencia as referencia,
		  (select a.nomeOriginal from ArquivoMaterialJpa a
		    where m.tipo = cesar.edu.cesaredu.dominio.cesaredu.material.TipoMaterial.ARQUIVO and a.identificador = m.referencia) as nomeArquivo,
		  (select cast(sql('octet_length(?)', a2.conteudo) as long) from ArquivoMaterialJpa a2
		    where m.tipo = cesar.edu.cesaredu.dominio.cesaredu.material.TipoMaterial.ARQUIVO and a2.identificador = m.referencia) as tamanhoBytes
		from MaterialJpa m
		where (:aula is null or m.aula = :aula)
		  and (:titulo is null or lower(m.titulo) like :titulo escape '\\')
		  and (:tipo is null or m.tipo = :tipo)
		""")
	Page<MaterialProjecao> pesquisar(@Param("aula") @Nullable Long aula,
			@Param("titulo") @Nullable String titulo, @Param("tipo") @Nullable TipoMaterial tipo, Pageable pageable);
}
