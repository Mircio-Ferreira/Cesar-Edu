package cesar.edu.cesaredu.dominio.cesaredu.modulo;

import java.util.Objects;
import java.util.Optional;
import org.apache.commons.lang3.Validate;
import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoServico;
import cesar.edu.cesaredu.dominio.cesaredu.modulo.spi.IModuloRepositorio;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

public final class ModuloServico extends AgregadoServicoAbstrato<ModuloIdentificador, Modulo, AgregadoAutorizacoes<Modulo>> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe módulo com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe módulo com o identificador %s";
	private final IModuloRepositorio repositorio;
	private final CursoServico cursoServico;

	public ModuloServico(ISegurancaServico seguranca, IModuloRepositorio repositorio, CursoServico cursoServico) {
		super(seguranca, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.cursoServico = Objects.requireNonNull(cursoServico);
	}
	private boolean administrador() { return getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name()); }
	private boolean professor() { return getSegurancaServico().possuiAutorizacao(Autorizacao.PROFESSOR.name()); }
	private boolean gerencia(ModuloIdentificador id) {
		if (!repositorio.existePorIdentificador(id)) return false;
		try { cursoServico.validarGerenciamento(repositorio.buscarPorIdentificador(id).getCurso()); return true; }
		catch (RuntimeException excecao) { return false; }
	}
	@Override public AgregadoAutorizacoes<Modulo> criarAutorizacoes(Optional<ModuloIdentificador> id) {
		Objects.requireNonNull(id);
		var gerir = id.map(this::gerencia).orElse(administrador() || professor());
		var buscar = id.map(i -> cursoServico.podeVisualizar(repositorio.buscarPorIdentificador(i).getCurso())).orElse(true);
		return new AgregadoAutorizacoes<>(administrador() || professor(), buscar, gerir, gerir);
	}
	@Override protected void validarInclusao(Modulo modulo) {
		Validate.isTrue(modulo.getIdentificador().isEmpty(), "O identificador do módulo é gerado na inclusão");
	}
	@Override protected void validarInclusaoAlteracao(Modulo modulo) {
		cursoServico.validarGerenciamento(modulo.getCurso());
		Validate.validState(!repositorio.existePosicao(modulo.getCurso(), modulo.getPosicao(), modulo.getIdentificador()),
				"Já existe módulo na posição %d", modulo.getPosicao());
	}
	@Override protected void validarAlteracao(Modulo modulo) {
		var atual = repositorio.buscarPorIdentificador(modulo.getIdentificador().orElseThrow());
		Validate.isTrue(atual.getCurso().equals(modulo.getCurso()), "O curso do módulo não pode ser alterado");
	}
	@Override protected void validarExclusao(ModuloIdentificador id) {
		Validate.validState(!repositorio.existeAula(id), "Módulo com aulas não pode ser excluído");
	}
}
