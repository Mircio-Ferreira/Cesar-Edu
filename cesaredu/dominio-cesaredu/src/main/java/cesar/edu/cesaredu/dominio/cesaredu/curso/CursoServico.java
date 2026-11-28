package cesar.edu.cesaredu.dominio.cesaredu.curso;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.dominio.cesaredu.curso.spi.ICursoRepositorio;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

public final class CursoServico extends AgregadoServicoAbstrato<CursoIdentificador, Curso, CursoAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe curso com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe curso com o identificador %s";
	public static final String IDENTIFICADOR_INFORMADO = "O identificador do curso é gerado na inclusão";
	public static final String PROFESSOR_DIFERENTE = "O professor responsável deve ser o usuário autenticado";
	public static final String PROFESSOR_IMUTAVEL = "O professor responsável pelo curso não pode ser alterado";

	private final ICursoRepositorio repositorio;

	public CursoServico(ISegurancaServico segurancaServico, ICursoRepositorio repositorio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
	}

	private boolean administrador() {
		return getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name());
	}

	private boolean professor() {
		return getSegurancaServico().possuiAutorizacao(Autorizacao.PROFESSOR.name());
	}

	private boolean responsavel(CursoIdentificador identificador) {
		return repositorio.existePorIdentificador(identificador)
				&& repositorio.buscarPorIdentificador(identificador).getProfessorResponsavel().toString()
						.equals(getSegurancaServico().getUsuario());
	}

	private boolean podeBuscar(CursoIdentificador identificador) {
		if (administrador() || responsavel(identificador)) return true;
		var curso = repositorio.buscarPorIdentificador(identificador);
		return curso.getSituacao() == SituacaoCurso.PUBLICADO
				&& repositorio.servidorPossuiAcesso(identificador, getSegurancaServico().getUsuario());
	}

	@Override
	public CursoAutorizacoes criarAutorizacoes(Optional<CursoIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var gerenciar = identificador.map(id -> administrador() || responsavel(id)).orElse(administrador() || professor());
		var buscar = identificador.map(this::podeBuscar).orElse(true);
		return new CursoAutorizacoes(administrador() || professor(), buscar, gerenciar, false, gerenciar);
	}

	@Override protected void validarInclusao(Curso curso) {
		Validate.isTrue(curso.getIdentificador().isEmpty(), IDENTIFICADOR_INFORMADO);
		Validate.isTrue(administrador() || curso.getProfessorResponsavel().toString().equals(getSegurancaServico().getUsuario()),
				PROFESSOR_DIFERENTE);
		Validate.isTrue(curso.getSituacao() != SituacaoCurso.ARQUIVADO, "Curso não pode ser criado arquivado");
	}

	@Override protected void validarAlteracao(Curso curso) {
		var atual = repositorio.buscarPorIdentificador(curso.getIdentificador().orElseThrow());
		Validate.isTrue(atual.getProfessorResponsavel().equals(curso.getProfessorResponsavel()), PROFESSOR_IMUTAVEL);
	}

	public void validarGerenciamento(CursoIdentificador identificador) {
		validarExistencia(identificador);
		Validate.validState(administrador() || responsavel(identificador), "Curso não pertence ao professor autenticado");
	}

	public boolean podeVisualizar(CursoIdentificador identificador) {
		validarExistencia(identificador);
		return podeBuscar(identificador);
	}

	public void remover(CursoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), CursoAutorizacoes::getRemover);
		validarExistencia(identificador);
		if (repositorio.possuiHistorico(identificador)) {
			repositorio.alterar(repositorio.buscarPorIdentificador(identificador).arquivar());
		} else {
			repositorio.excluir(identificador);
		}
	}
}
