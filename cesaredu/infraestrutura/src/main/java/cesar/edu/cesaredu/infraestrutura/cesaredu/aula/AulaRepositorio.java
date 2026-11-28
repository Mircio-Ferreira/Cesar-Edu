package cesar.edu.cesaredu.infraestrutura.cesaredu.aula;

import java.util.Optional;
import cesar.edu.cesaredu.dominio.cesaredu.aula.Aula;
import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaServico;
import cesar.edu.cesaredu.dominio.cesaredu.aula.spi.IAulaRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.modulo.ModuloIdentificador;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public final class AulaRepositorio extends AgregadoRepositorioAbstrato<AulaIdentificador, Aula, Long, AulaJpa> implements IAulaRepositorio {
	private final AulaJpaRepositorio repositorio;
	public AulaRepositorio(AulaJpaRepositorio repositorio) { super(repositorio, AulaServico.IDENTIFICADOR_INEXISTENTE_MODELO); this.repositorio = repositorio; }
	@Override protected AulaJpa paraJpa(Aula aula) {
		return new AulaJpa(aula.getIdentificador().map(this::paraIdentificadorJpa).orElse(null), Long.valueOf(aula.getModulo().toString()), aula.getTitulo(), aula.getDescricao(), aula.getDuracaoMinutos(), aula.getConteudo(), aula.getPosicao(), aula.getSituacao());
	}
	@Override protected Aula paraAgregado(AulaJpa jpa) {
		return new Aula(Optional.of(new AulaIdentificador(jpa.getIdentificador().toString())), new ModuloIdentificador(jpa.getModulo().toString()), jpa.getTitulo(), jpa.getDescricao(), jpa.getDuracaoMinutos(), jpa.getConteudo(), jpa.getPosicao(), jpa.getSituacao());
	}
	@Override protected Long paraIdentificadorJpa(AulaIdentificador id) { return Long.valueOf(id.toString()); }
	@Override public boolean possuiProgresso(AulaIdentificador id) { return repositorio.possuiProgresso(paraIdentificadorJpa(id)); }
	@Override public boolean existePosicao(ModuloIdentificador modulo, int posicao, Optional<AulaIdentificador> ignorar) {
		var moduloJpa = Long.valueOf(modulo.toString());
		return ignorar.map(id -> repositorio.existsByModuloAndPosicaoAndIdentificadorNot(moduloJpa, posicao, paraIdentificadorJpa(id)))
				.orElseGet(() -> repositorio.existsByModuloAndPosicao(moduloJpa, posicao));
	}
}
