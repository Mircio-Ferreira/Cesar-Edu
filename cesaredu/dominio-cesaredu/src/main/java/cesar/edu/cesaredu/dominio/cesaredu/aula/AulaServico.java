package cesar.edu.cesaredu.dominio.cesaredu.aula;

import java.util.Objects;
import java.util.Optional;
import org.apache.commons.lang3.Validate;
import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.dominio.cesaredu.aula.spi.IAulaRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.modulo.ModuloServico;
import cesar.edu.cesaredu.dominio.cesaredu.modulo.spi.IModuloRepositorio;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

public final class AulaServico extends AgregadoServicoAbstrato<AulaIdentificador, Aula, AulaAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe aula com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe aula com o identificador %s";
	private final IAulaRepositorio repositorio;
	private final IModuloRepositorio moduloRepositorio;
	private final ModuloServico moduloServico;

	public AulaServico(ISegurancaServico seguranca, IAulaRepositorio repositorio, IModuloRepositorio moduloRepositorio, ModuloServico moduloServico) {
		super(seguranca, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio); this.moduloRepositorio = Objects.requireNonNull(moduloRepositorio); this.moduloServico = Objects.requireNonNull(moduloServico);
	}
	private boolean administrador() { return getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name()); }
	private boolean professor() { return getSegurancaServico().possuiAutorizacao(Autorizacao.PROFESSOR.name()); }
	private boolean gerencia(AulaIdentificador id) { if (!repositorio.existePorIdentificador(id)) return false; var modulo = moduloRepositorio.buscarPorIdentificador(repositorio.buscarPorIdentificador(id).getModulo()); return moduloServico.criarAutorizacoes(Optional.of(modulo.getIdentificador().orElseThrow())).getAlterar(); }
	@Override public AulaAutorizacoes criarAutorizacoes(Optional<AulaIdentificador> id) {
		Objects.requireNonNull(id); var gerir = id.map(this::gerencia).orElse(administrador() || professor());
		var buscar = id.map(i -> moduloServico.criarAutorizacoes(Optional.of(repositorio.buscarPorIdentificador(i).getModulo())).getBuscar()).orElse(true);
		return new AulaAutorizacoes(administrador() || professor(), buscar, gerir, false, gerir);
	}
	@Override protected void validarInclusao(Aula aula) { Validate.isTrue(aula.getIdentificador().isEmpty(), "O identificador da aula é gerado na inclusão"); Validate.isTrue(aula.getSituacao() == SituacaoAula.ATIVA, "Aula deve ser criada ativa"); }
	@Override protected void validarInclusaoAlteracao(Aula aula) {
		var modulo = moduloRepositorio.buscarPorIdentificador(aula.getModulo());
		moduloServico.criarAutorizacoes(Optional.of(modulo.getIdentificador().orElseThrow()));
		Validate.validState(moduloServico.criarAutorizacoes(Optional.of(aula.getModulo())).getAlterar(), "Curso não pertence ao professor autenticado");
		Validate.validState(!repositorio.existePosicao(aula.getModulo(), aula.getPosicao(), aula.getIdentificador()), "Já existe aula na posição %d", aula.getPosicao());
	}
	@Override protected void validarAlteracao(Aula aula) { var atual = repositorio.buscarPorIdentificador(aula.getIdentificador().orElseThrow()); Validate.isTrue(atual.getModulo().equals(aula.getModulo()), "O módulo da aula não pode ser alterado"); }
	public void remover(AulaIdentificador id) { Objects.requireNonNull(id); validarAutorizacao(Optional.of(id), AulaAutorizacoes::getRemover); validarExistencia(id); if (repositorio.possuiProgresso(id)) repositorio.alterar(repositorio.buscarPorIdentificador(id).desativar()); else repositorio.excluir(id); }
}
