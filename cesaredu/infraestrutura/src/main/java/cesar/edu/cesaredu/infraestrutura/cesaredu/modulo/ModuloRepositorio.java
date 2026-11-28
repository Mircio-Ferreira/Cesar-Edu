package cesar.edu.cesaredu.infraestrutura.cesaredu.modulo;

import java.util.Optional;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.modulo.Modulo;
import cesar.edu.cesaredu.dominio.cesaredu.modulo.ModuloIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.modulo.ModuloServico;
import cesar.edu.cesaredu.dominio.cesaredu.modulo.spi.IModuloRepositorio;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public final class ModuloRepositorio extends AgregadoRepositorioAbstrato<ModuloIdentificador, Modulo, Long, ModuloJpa>
		implements IModuloRepositorio {
	private final ModuloJpaRepositorio repositorio;
	public ModuloRepositorio(ModuloJpaRepositorio repositorio) { super(repositorio, ModuloServico.IDENTIFICADOR_INEXISTENTE_MODELO); this.repositorio = repositorio; }
	@Override protected ModuloJpa paraJpa(Modulo modulo) {
		return new ModuloJpa(modulo.getIdentificador().map(this::paraIdentificadorJpa).orElse(null), Long.valueOf(modulo.getCurso().toString()), modulo.getTitulo(), modulo.getDescricao(), modulo.getPosicao());
	}
	@Override protected Modulo paraAgregado(ModuloJpa jpa) {
		return new Modulo(Optional.of(new ModuloIdentificador(jpa.getIdentificador().toString())), new CursoIdentificador(jpa.getCurso().toString()), jpa.getTitulo(), jpa.getDescricao(), jpa.getPosicao());
	}
	@Override protected Long paraIdentificadorJpa(ModuloIdentificador id) { return Long.valueOf(id.toString()); }
	@Override public boolean existeAula(ModuloIdentificador id) { return repositorio.existeAula(paraIdentificadorJpa(id)); }
	@Override public boolean existePosicao(CursoIdentificador curso, int posicao, Optional<ModuloIdentificador> ignorar) {
		var cursoJpa = Long.valueOf(curso.toString());
		return ignorar.map(id -> repositorio.existsByCursoAndPosicaoAndIdentificadorNot(cursoJpa, posicao, paraIdentificadorJpa(id)))
				.orElseGet(() -> repositorio.existsByCursoAndPosicao(cursoJpa, posicao));
	}
}
