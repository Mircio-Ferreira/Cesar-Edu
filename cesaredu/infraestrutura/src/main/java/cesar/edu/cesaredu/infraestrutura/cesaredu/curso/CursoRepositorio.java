package cesar.edu.cesaredu.infraestrutura.cesaredu.curso;

import java.util.Optional;

import cesar.edu.cesaredu.dominio.cesaredu.curso.Curso;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoServico;
import cesar.edu.cesaredu.dominio.cesaredu.curso.spi.ICursoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.professor.ProfessorIdentificador;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public final class CursoRepositorio extends AgregadoRepositorioAbstrato<CursoIdentificador, Curso, Long, CursoJpa>
		implements ICursoRepositorio {
	private final CursoJpaRepositorio repositorio;
	public CursoRepositorio(CursoJpaRepositorio repositorio) {
		super(repositorio, CursoServico.IDENTIFICADOR_INEXISTENTE_MODELO); this.repositorio = repositorio;
	}
	@Override protected CursoJpa paraJpa(Curso curso) {
		return new CursoJpa(curso.getIdentificador().map(this::paraIdentificadorJpa).orElse(null), curso.getTitulo(),
				curso.getDescricao(), curso.getSituacao(), curso.getProfessorResponsavel().toString());
	}
	@Override protected Curso paraAgregado(CursoJpa jpa) {
		return new Curso(Optional.of(new CursoIdentificador(jpa.getIdentificador().toString())), jpa.getTitulo(),
				jpa.getDescricao(), jpa.getSituacao(), new ProfessorIdentificador(jpa.getProfessorResponsavel()));
	}
	@Override protected Long paraIdentificadorJpa(CursoIdentificador id) { return Long.valueOf(id.toString()); }
	@Override public boolean possuiHistorico(CursoIdentificador id) { return repositorio.possuiHistorico(paraIdentificadorJpa(id)); }
	@Override public boolean servidorPossuiAcesso(CursoIdentificador id, String servidor) { return repositorio.servidorPossuiAcesso(paraIdentificadorJpa(id), servidor); }
}
