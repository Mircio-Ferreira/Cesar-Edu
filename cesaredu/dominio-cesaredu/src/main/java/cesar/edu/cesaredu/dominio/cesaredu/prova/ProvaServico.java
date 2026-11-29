package cesar.edu.cesaredu.dominio.cesaredu.prova;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoServico;
import cesar.edu.cesaredu.dominio.cesaredu.curso.spi.ICursoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.prova.spi.IProvaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

public final class ProvaServico extends AgregadoServicoAbstrato<ProvaIdentificador, Prova, AgregadoAutorizacoes<Prova>> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe prova com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe prova com o identificador %s";
	public static final String IDENTIFICADOR_INFORMADO = "O identificador da prova é gerado na inclusão";
	public static final String CURSO_COM_PROVA_MODELO = "O curso %s já possui prova";
	public static final String CURSO_IMUTAVEL = "O curso da prova não pode ser alterado";
	public static final String CURSO_DE_OUTRO_PROFESSOR = "Somente o professor responsável pelo curso gerencia a prova";

	private final IProvaRepositorio repositorio;
	private final ICursoRepositorio cursoRepositorio;

	public ProvaServico(ISegurancaServico segurancaServico, IProvaRepositorio repositorio,
			ICursoRepositorio cursoRepositorio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);

		this.repositorio = Objects.requireNonNull(repositorio);
		this.cursoRepositorio = Objects.requireNonNull(cursoRepositorio);
	}

	private boolean professor() {
		return getSegurancaServico().possuiAutorizacao(Autorizacao.PROFESSOR.name());
	}

	private boolean professorResponsavel(CursoIdentificador curso) {
		return cursoRepositorio.existePorIdentificador(curso) && cursoRepositorio.buscarPorIdentificador(curso)
				.getProfessorResponsavel().toString().equals(getSegurancaServico().getUsuario());
	}

	private boolean professorResponsavel(ProvaIdentificador identificador) {
		return repositorio.existePorIdentificador(identificador)
				&& professorResponsavel(repositorio.buscarPorIdentificador(identificador).getCurso());
	}

	@Override
	public AgregadoAutorizacoes<Prova> criarAutorizacoes(Optional<ProvaIdentificador> identificador) {
		Objects.requireNonNull(identificador);

		var professor = professor();
		var gerenciar = identificador.map(id -> professor && professorResponsavel(id)).orElse(professor);
		return new AgregadoAutorizacoes<>(professor, gerenciar, gerenciar, gerenciar);
	}

	@Override
	protected void validarInclusao(Prova prova) {
		Objects.requireNonNull(prova);

		Validate.isTrue(prova.getIdentificador().isEmpty(), IDENTIFICADOR_INFORMADO);
		validarExistencia(cursoRepositorio::existePorIdentificador, prova.getCurso(),
				CursoServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		if (!professorResponsavel(prova.getCurso())) {
			throw new NaoAutorizadoExcecao(CURSO_DE_OUTRO_PROFESSOR);
		}
	}

	@Override
	protected void validarAlteracao(Prova prova) {
		Objects.requireNonNull(prova);

		var atual = repositorio.buscarPorIdentificador(prova.getIdentificador().orElseThrow());
		Validate.isTrue(atual.getCurso().equals(prova.getCurso()), CURSO_IMUTAVEL);
	}

	@Override
	protected void validarInclusaoAlteracao(Prova prova) {
		Objects.requireNonNull(prova);

		var identificador = prova.getIdentificador();
		validarInexistencia(curso -> repositorio.existePorCurso(curso, identificador), prova.getCurso(),
				CURSO_COM_PROVA_MODELO);
	}
}
