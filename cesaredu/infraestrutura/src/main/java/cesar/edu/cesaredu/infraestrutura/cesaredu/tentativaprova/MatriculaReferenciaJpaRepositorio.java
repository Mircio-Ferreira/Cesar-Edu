package cesar.edu.cesaredu.infraestrutura.cesaredu.tentativaprova;

import org.springframework.data.jpa.repository.JpaRepository;

import cesar.edu.cesaredu.infraestrutura.cesaredu.integracao.MatriculaCursoJpa;

/** Usado apenas para referenciar a matrícula da tentativa sem carregá-la (getReferenceById). */
public interface MatriculaReferenciaJpaRepositorio extends JpaRepository<MatriculaCursoJpa, Long> {
}
