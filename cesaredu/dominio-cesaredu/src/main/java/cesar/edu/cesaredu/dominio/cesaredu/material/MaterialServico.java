package cesar.edu.cesaredu.dominio.cesaredu.material;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaServico;
import cesar.edu.cesaredu.dominio.cesaredu.material.spi.IMaterialRepositorio;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

public final class MaterialServico extends AgregadoServicoAbstrato<MaterialIdentificador, Material, AgregadoAutorizacoes<Material>> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe material com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe material com o identificador %s";

	private final IMaterialRepositorio repositorio;
	private final AulaServico aulaServico;

	public MaterialServico(ISegurancaServico seguranca, IMaterialRepositorio repositorio, AulaServico aulaServico) {
		super(seguranca, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.aulaServico = Objects.requireNonNull(aulaServico);
	}

	private boolean administrador() {
		return getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name());
	}

	private boolean professor() {
		return getSegurancaServico().possuiAutorizacao(Autorizacao.PROFESSOR.name());
	}

	private boolean podeGerenciar(MaterialIdentificador identificador) {
		return repositorio.existePorIdentificador(identificador)
				&& aulaServico.criarAutorizacoes(Optional.of(repositorio.buscarPorIdentificador(identificador).getAula())).getAlterar();
	}

	@Override
	public AgregadoAutorizacoes<Material> criarAutorizacoes(Optional<MaterialIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var gerenciar = identificador.map(this::podeGerenciar).orElse(administrador() || professor());
		var buscar = identificador
				.map(id -> aulaServico.criarAutorizacoes(Optional.of(repositorio.buscarPorIdentificador(id).getAula())).getBuscar())
				.orElse(true);
		return new AgregadoAutorizacoes<>(administrador() || professor(), buscar, gerenciar, gerenciar);
	}

	@Override
	protected void validarInclusao(Material material) {
		Validate.isTrue(material.getIdentificador().isEmpty(), "O identificador do material é gerado na inclusão");
	}

	@Override
	protected void validarInclusaoAlteracao(Material material) {
		Validate.validState(aulaServico.criarAutorizacoes(Optional.of(material.getAula())).getAlterar(),
				"Aula não pertence ao professor autenticado");
	}

	@Override
	protected void validarAlteracao(Material material) {
		var atual = repositorio.buscarPorIdentificador(material.getIdentificador().orElseThrow());
		Validate.isTrue(atual.getAula().equals(material.getAula()), "A aula do material não pode ser alterada");
	}
}
